package com.example.inventory.service;

import com.example.inventory.dto.ProductVO;

public interface ProductService {
    ProductVO getProductDetail(Long productId);
}