package com.example.inventory.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Order {
    private Long id;
    private Long orderNo;           // 雪花算法生成的订单号
    private Long userId;
    private Long productId;
    private Integer quantity;
    private BigDecimal totalPrice;
    private String status;          // PENDING, SUCCESS, FAILED, CANCELLED
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}