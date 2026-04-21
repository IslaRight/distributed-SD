package com.example.inventory.consumer;

import com.example.inventory.dto.OrderMessageDTO;
import com.example.inventory.entity.LocalMessage;
import com.example.inventory.entity.Order;
import com.example.inventory.entity.Product;
import com.example.inventory.mapper.LocalMessageMapper;
import com.example.inventory.mapper.OrderMapper;
import com.example.inventory.mapper.ProductMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OrderCreateConsumer {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private LocalMessageMapper localMessageMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @KafkaListener(topics = "order-create", groupId = "seckill-group")
    @Transactional
    public void consume(String message) {
        try {
            // 1. Parse JSON message
            OrderMessageDTO msg = objectMapper.readValue(message, OrderMessageDTO.class);
            System.out.println("Received message: " + msg.getMessageId() + ", orderNo: " + msg.getOrderNo());

            // 2. Check local message status (idempotency)
            LocalMessage localMsg = localMessageMapper.selectByOrderNo(msg.getOrderNo());
            if (localMsg == null) {
                System.out.println("Message not found: " + msg.getMessageId());
                return;
            }

            // Skip if already processed successfully
            if ("SUCCESS".equals(localMsg.getStatus())) {
                System.out.println("Message already processed: " + msg.getMessageId());
                return;
            }

            // Skip if already being processed (avoid duplicate consumption)
            if ("PROCESSING".equals(localMsg.getStatus())) {
                System.out.println("Message is being processed: " + msg.getMessageId());
                return;
            }

            // 3. Query product price
            Product product = productMapper.selectById(msg.getProductId());
            if (product == null) {
                localMsg.setStatus("FAILED");
                localMsg.setErrorMsg("Product not found");
                localMessageMapper.updateStatus(localMsg);
                System.out.println("Product not found, order failed: " + msg.getOrderNo());
                return;
            }

            // 4. Create order
            Order order = new Order();
            order.setOrderNo(msg.getOrderNo());
            order.setUserId(msg.getUserId());
            order.setProductId(msg.getProductId());
            order.setQuantity(msg.getQuantity());
            order.setTotalPrice(product.getPrice());
            order.setStatus("SUCCESS");

            orderMapper.insert(order);

            // 5. Update local message status to SUCCESS
            localMsg.setStatus("SUCCESS");
            localMessageMapper.updateStatus(localMsg);

            System.out.println("Order created successfully: " + msg.getOrderNo() + ", user: " + msg.getUserId());

        } catch (Exception e) {
            System.err.println("Order creation failed: " + e.getMessage());
            e.printStackTrace();
            // Throw exception to trigger Kafka retry
            throw new RuntimeException(e);
        }
    }
}