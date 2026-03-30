package com.example.inventory.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Product {
    private Long id;
    private String name;
    private BigDecimal price;
    private String description;
    private Integer stock;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}