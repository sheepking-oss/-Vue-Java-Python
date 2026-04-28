package com.school.portfolio.controller;

import com.school.portfolio.common.Result;
import com.school.portfolio.entity.User;
import com.school.portfolio.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/login")
    public Result<?> login(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");
        
        try {
            String token = userService.login(username, password);
            User user = userService.getUserByUsername(username);
            
            Map<String, Object> result = new HashMap<>();
            result.put("token", token);
            result.put("user", user);
            
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/register")
    public Result<?> register(@RequestBody User user) {
        try {
            User created = userService.createUser(user);
            return Result.success(created);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/me")
    public Result<?> getCurrentUser(@RequestHeader(value = "Authorization", required = false) String token) {
        return Result.success("User info endpoint");
    }

    @PostMapping("/logout")
    public Result<?> logout() {
        return Result.success("Logged out successfully");
    }
}
