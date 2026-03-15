package com.example.inventory.controller;

import com.example.inventory.common.Result;
import com.example.inventory.dto.user.LoginRequest;
import com.example.inventory.dto.user.LoginVO;
import com.example.inventory.dto.user.RegisterRequest;
import com.example.inventory.dto.user.UserVO;
import com.example.inventory.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public Result<UserVO> register(@Valid @RequestBody RegisterRequest request) {
        UserVO vo = userService.register(request);
        return Result.success(vo.getMessage(), vo);
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginRequest request) {
        LoginVO vo = userService.login(request);
        return Result.success(vo);
    }

    @GetMapping("/{userId}")
    public Result<UserVO> getUser(@PathVariable Long userId) {
        UserVO vo = userService.getById(userId);
        return Result.success(vo);
    }
}
