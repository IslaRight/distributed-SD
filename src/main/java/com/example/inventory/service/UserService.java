package com.example.inventory.service;

import com.example.inventory.dto.user.LoginRequest;
import com.example.inventory.dto.user.LoginVO;
import com.example.inventory.dto.user.RegisterRequest;
import com.example.inventory.dto.user.UserVO;

public interface UserService {

    UserVO register(RegisterRequest request);

    LoginVO login(LoginRequest request);

    UserVO getById(Long userId);
}
