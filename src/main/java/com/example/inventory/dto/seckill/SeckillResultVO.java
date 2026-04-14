package com.example.inventory.dto.seckill;

import lombok.Data;

@Data
public class SeckillResultVO {
    private Long orderId;
    private String status;   // SUCCESS, FAIL, WAITING
    private String message;
}