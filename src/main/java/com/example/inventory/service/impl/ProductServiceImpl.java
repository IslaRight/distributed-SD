package com.example.inventory.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.example.inventory.dto.ProductVO;
import com.example.inventory.entity.Product;
import com.example.inventory.mapper.ProductMapper;
import com.example.inventory.service.ProductService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private ProductMapper productMapper;

    private static final String PRODUCT_CACHE_KEY = "product:detail:";
    private static final long CACHE_EXPIRE_TIME = 3600; // 1小时

    @Override
    @DS("slave")  // 读操作使用从库
    public ProductVO getProductDetail(Long productId) {
        String cacheKey = PRODUCT_CACHE_KEY + productId;

        // 1. 从 Redis 查询
        ProductVO product = (ProductVO) redisTemplate.opsForValue().get(cacheKey);

        if (product != null) {
            System.out.println("✅ 缓存命中，商品ID: " + productId);
            return product;
        }

        // 2. 缓存未命中，查数据库
        System.out.println("📀 缓存未命中，查询数据库，商品ID: " + productId);
        Product dbProduct = productMapper.selectById(productId);

        if (dbProduct == null) {
            // 处理缓存穿透：缓存空值（30秒过期）
            System.out.println("⚠️ 商品不存在，缓存空值，商品ID: " + productId);
            redisTemplate.opsForValue().set(cacheKey, null, 30, TimeUnit.SECONDS);
            return null;
        }

        // 3. 转换为 VO
        ProductVO vo = new ProductVO();
        BeanUtils.copyProperties(dbProduct, vo);

        // 4. 写入缓存（随机过期时间，防止雪崩）
        long randomExpire = CACHE_EXPIRE_TIME + (long)(Math.random() * 300);
        redisTemplate.opsForValue().set(cacheKey, vo, randomExpire, TimeUnit.SECONDS);

        System.out.println("💾 写入缓存，商品ID: " + productId + "，过期时间: " + randomExpire + "秒");

        return vo;
    }
}