package com.bookborrowing.backend.controller;

import com.bookborrowing.backend.common.Result;
import com.bookborrowing.backend.dto.LoginRequest;
import com.bookborrowing.backend.dto.RegisterRequest;
import com.bookborrowing.backend.dto.UserResponse;
import com.bookborrowing.backend.model.User;
import com.bookborrowing.backend.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public Result<UserResponse> register(@RequestBody @Valid RegisterRequest request) {
        User user = userService.register(request);
        return Result.success(UserResponse.fromUser(user));
    }

    @PostMapping("/login")
    public Result<UserResponse> login(@RequestBody @Valid LoginRequest request, HttpSession session) {
        User user = userService.login(request.getUsername(), request.getPassword());
        session.setAttribute("user", user);
        return Result.success(UserResponse.fromUser(user));
    }

    @PostMapping("/logout")
    public Result<String> logout(HttpSession session) {
        session.invalidate();
        return Result.success("退出成功");
    }

    @GetMapping("/current")
    public Result<UserResponse> getCurrentUser(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return Result.error(401, "未登录");
        }
        // 重新获取最新信息
        User latestUser = userService.getUser(user.getId());
        return Result.success(UserResponse.fromUser(latestUser));
    }
}
