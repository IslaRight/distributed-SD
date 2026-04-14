package com.example.inventory.controller;

import com.example.inventory.dto.seckill.SeckillRequest;
import com.example.inventory.dto.seckill.SeckillResultVO;
import com.example.inventory.entity.Order;
import com.example.inventory.mapper.OrderMapper;
import com.example.inventory.service.SeckillService;
import com.example.inventory.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/seckill")
public class SeckillController {

    @Autowired
    private SeckillService seckillService;

    @Autowired
    private OrderMapper orderMapper;

    @PostMapping("/order")
    public Result<SeckillResultVO> seckill(@Valid @RequestBody SeckillRequest request) {
        SeckillResultVO result = seckillService.seckill(request);
        return Result.success(result);
    }

    @GetMapping("/order/no/{orderNo}")
    public Result<Order> getOrderByNo(@PathVariable Long orderNo) {
        Order order = orderMapper.selectByOrderNo(orderNo);
        if (order == null) {
            return Result.fail(404, "Order not found");
        }
        return Result.success(order);
    }

    @GetMapping("/order/user/{userId}")
    public Result<List<Order>> getOrdersByUser(@PathVariable Long userId) {
        List<Order> orders = orderMapper.selectByUserId(userId);
        return Result.success(orders);
    }
}