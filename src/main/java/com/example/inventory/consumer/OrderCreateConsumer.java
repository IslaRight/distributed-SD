package com.example.inventory.consumer;

import com.example.inventory.entity.Order;
import com.example.inventory.entity.Product;
import com.example.inventory.mapper.OrderMapper;
import com.example.inventory.mapper.ProductMapper;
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
    
    @KafkaListener(topics = "order-create", groupId = "seckill-group")
    @Transactional
    public void consume(String message) {
        try {
            String[] parts = message.split(",");
            Long userId = Long.parseLong(parts[0]);
            Long productId = Long.parseLong(parts[1]);
            Long orderNo = Long.parseLong(parts[2]);
            
            // 查询商品价格
            Product product = productMapper.selectById(productId);
            if (product == null) {
                System.out.println("商品不存在，订单创建失败: " + orderNo);
                return;
            }
            
            // 创建订单
            Order order = new Order();
            order.setOrderNo(orderNo);
            order.setUserId(userId);
            order.setProductId(productId);
            order.setQuantity(1);
            order.setTotalPrice(product.getPrice());
            order.setStatus("SUCCESS");
            
            orderMapper.insert(order);
            System.out.println("订单创建成功: " + orderNo + "，用户: " + userId);
            
        } catch (Exception e) {
            System.err.println("订单创建失败: " + e.getMessage());
            // 这里可以写死信队列处理
        }
    }
}