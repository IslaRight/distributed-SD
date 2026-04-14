package com.example.inventory.dto.seckill;

import lombok.Data;
import jakarta.validation.constraints.NotNull;

@Data
public class SeckillRequest {
    
    @NotNull(message = "User ID cannot be null")
    private Long userId;
    
    @NotNull(message = "Product ID cannot be null")
    private Long productId;
}