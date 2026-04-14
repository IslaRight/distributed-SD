package com.example.inventory.service;

import com.example.inventory.dto.seckill.SeckillRequest;
import com.example.inventory.dto.seckill.SeckillResultVO;

public interface SeckillService {
    SeckillResultVO seckill(SeckillRequest request);
}