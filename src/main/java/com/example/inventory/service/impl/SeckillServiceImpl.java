package com.example.inventory.service.impl;

import com.example.inventory.dto.seckill.SeckillRequest;
import com.example.inventory.dto.seckill.SeckillResultVO;
import com.example.inventory.mapper.OrderMapper;
import com.example.inventory.mapper.ProductMapper;
import com.example.inventory.service.SeckillService;
import com.example.inventory.util.SnowflakeIdWorker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class SeckillServiceImpl implements SeckillService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private SnowflakeIdWorker snowflakeIdWorker;

    @Autowired
    private ProductMapper productMapper;

    private static final String SECKILL_STOCK_KEY = "seckill:stock:";
    private static final String SECKILL_USER_KEY = "seckill:user:";
    private static final String TOPIC_ORDER_CREATE = "order-create";

    @Override
    public SeckillResultVO seckill(SeckillRequest request) {
        Long userId = request.getUserId();
        Long productId = request.getProductId();

        // 幂等性校验：先检查是否已存在
        String userKey = SECKILL_USER_KEY + productId + ":" + userId;
        Object existing = redisTemplate.opsForValue().get(userKey);
        if (existing != null) {
            SeckillResultVO result = new SeckillResultVO();
            result.setStatus("FAIL");
            result.setMessage("Duplicate order not allowed");
            return result;
        }

        // 原子操作设置标记（1小时过期）
        Boolean isSuccess = redisTemplate.opsForValue().setIfAbsent(userKey, "1", 1, TimeUnit.HOURS);
        if (Boolean.FALSE.equals(isSuccess)) {
            SeckillResultVO result = new SeckillResultVO();
            result.setStatus("FAIL");
            result.setMessage("Duplicate order not allowed");
            return result;
        }

        // Redis 库存扣减
        String stockKey = SECKILL_STOCK_KEY + productId;
        Long stock = redisTemplate.opsForValue().decrement(stockKey);

        if (stock == null || stock < 0) {
            // 库存不足，回滚幂等标记
            redisTemplate.delete(userKey);
            SeckillResultVO result = new SeckillResultVO();
            result.setStatus("FAIL");
            result.setMessage("Insufficient stock");
            return result;
        }

        // 生成订单号
        Long orderNo = snowflakeIdWorker.nextId();

        // 发送消息到 Kafka
        String message = userId + "," + productId + "," + orderNo;
        kafkaTemplate.send(TOPIC_ORDER_CREATE, message);

        SeckillResultVO result = new SeckillResultVO();
        result.setOrderId(orderNo);
        result.setStatus("WAITING");
        result.setMessage("Seckill success, order is being processed");
        return result;
    }
}