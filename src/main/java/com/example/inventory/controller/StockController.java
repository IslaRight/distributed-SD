package com.example.inventory.controller;

import com.example.inventory.entity.Product;
import com.example.inventory.mapper.ProductMapper;
import com.example.inventory.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stock")
public class StockController {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private ProductMapper productMapper;

    private static final String SECKILL_STOCK_KEY = "seckill:stock:";

    @PostMapping("/preheat/{productId}")
    public Result<String> preheat(@PathVariable Long productId) {
        Product product = productMapper.selectById(productId);
        if (product == null) {
            return Result.fail(404, "Product not found");
        }
        String key = SECKILL_STOCK_KEY + productId;
        redisTemplate.opsForValue().set(key, product.getStock());
        return Result.success("Stock preheated, productId: " + productId + ", stock: " + product.getStock());
    }

    @PostMapping("/preheat/all")
    public Result<String> preheatAll() {
        List<Product> products = productMapper.selectAll();
        if (products == null || products.isEmpty()) {
            return Result.fail(404, "No products found");
        }
        for (Product product : products) {
            String key = SECKILL_STOCK_KEY + product.getId();
            redisTemplate.opsForValue().set(key, product.getStock());
        }
        return Result.success("All products preheated, total: " + products.size());
    }

    @GetMapping("/redis/{productId}")
    public Result<Long> getRedisStock(@PathVariable Long productId) {
        String key = SECKILL_STOCK_KEY + productId;
        Object stockObj = redisTemplate.opsForValue().get(key);
        Long stock = -1L;
        if (stockObj != null) {
            if (stockObj instanceof Integer) {
                stock = ((Integer) stockObj).longValue();
            } else if (stockObj instanceof Long) {
                stock = (Long) stockObj;
            }
        }
        return Result.success(stock);
    }
}