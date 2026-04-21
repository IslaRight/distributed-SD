package com.example.inventory.service.impl;

import com.example.inventory.dto.OrderMessageDTO;
import com.example.inventory.dto.seckill.SeckillRequest;
import com.example.inventory.dto.seckill.SeckillResultVO;
import com.example.inventory.entity.LocalMessage;
import com.example.inventory.mapper.LocalMessageMapper;
import com.example.inventory.mapper.OrderMapper;
import com.example.inventory.mapper.ProductMapper;
import com.example.inventory.service.SeckillService;
import com.example.inventory.util.SnowflakeIdWorker;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;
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

    @Autowired
    private LocalMessageMapper localMessageMapper; // 新增

    @Autowired
    private ObjectMapper objectMapper; // 新增

    private static final String SECKILL_STOCK_KEY = "seckill:stock:";
    private static final String SECKILL_USER_KEY = "seckill:user:";
    private static final String TOPIC_ORDER_CREATE = "order-create";

    @Override
    @Transactional // 添加事务注解
    public SeckillResultVO seckill(SeckillRequest request) {
        Long userId = request.getUserId();
        Long productId = request.getProductId();

        // 1. 幂等性校验：先检查是否已存在
        String userKey = SECKILL_USER_KEY + productId + ":" + userId;
        Object existing = redisTemplate.opsForValue().get(userKey);
        if (existing != null) {
            SeckillResultVO result = new SeckillResultVO();
            result.setStatus("FAIL");
            result.setMessage("Duplicate order not allowed");
            return result;
        }

        // 2. 原子操作设置标记（1小时过期）
        Boolean isSuccess = redisTemplate.opsForValue().setIfAbsent(userKey, "1", 1, TimeUnit.HOURS);
        if (Boolean.FALSE.equals(isSuccess)) {
            SeckillResultVO result = new SeckillResultVO();
            result.setStatus("FAIL");
            result.setMessage("Duplicate order not allowed");
            return result;
        }

        // 3. Redis 库存扣减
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

        // 4. 生成订单号
        Long orderNo = snowflakeIdWorker.nextId();
        String messageId = UUID.randomUUID().toString(); // 新增：生成消息ID

        // 5. 保存本地消息表（新增）
        LocalMessage localMessage = new LocalMessage();
        localMessage.setMessageId(messageId);
        localMessage.setOrderNo(orderNo);
        localMessage.setUserId(userId);
        localMessage.setProductId(productId);
        localMessage.setQuantity(1);
        localMessage.setStatus("PENDING");
        localMessage.setRetryCount(0);
        localMessage.setNextRetryTime(LocalDateTime.now().plusSeconds(30));
        localMessageMapper.insert(localMessage);

        // 6. 发送消息到 Kafka（改为发送 JSON 格式）
        try {
            OrderMessageDTO msg = new OrderMessageDTO();
            msg.setMessageId(messageId);
            msg.setOrderNo(orderNo);
            msg.setUserId(userId);
            msg.setProductId(productId);
            msg.setQuantity(1);
            msg.setTimestamp(System.currentTimeMillis());

            String jsonMessage = objectMapper.writeValueAsString(msg);
            kafkaTemplate.send(TOPIC_ORDER_CREATE, jsonMessage);

            // 更新消息状态为处理中
            localMessage.setStatus("PROCESSING");
            localMessageMapper.updateStatus(localMessage);

        } catch (Exception e) {
            e.printStackTrace();
            // Kafka 发送失败，消息保持 PENDING 状态，等待定时任务重试
        }

        // 7. 返回结果
        SeckillResultVO result = new SeckillResultVO();
        result.setOrderId(orderNo);
        result.setStatus("WAITING");
        result.setMessage("Seckill success, order is being processed");
        return result;
    }
}