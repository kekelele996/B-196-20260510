package com.bookborrowing.backend.controller;

import com.bookborrowing.backend.common.Result;
import com.bookborrowing.backend.dto.RegisterRequest;
import com.bookborrowing.backend.dto.UpdateProfileRequest;
import com.bookborrowing.backend.dto.UserResponse;
import com.bookborrowing.backend.model.Role;
import com.bookborrowing.backend.model.User;
import com.bookborrowing.backend.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    private void checkAdmin(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || user.getRole() != Role.ADMIN) {
            throw new RuntimeException("无权访问");
        }
    }

    @GetMapping("/users")
    public Result<List<UserResponse>> getAllUsers(HttpSession session) {
        checkAdmin(session);
        List<User> users = userService.getAllUsers();
        List<UserResponse> responses = users.stream()
                .map(UserResponse::fromUser)
                .collect(Collectors.toList());
        return Result.success(responses);
    }

    @PostMapping("/users")
    public Result<UserResponse> addUser(@RequestBody RegisterRequest request, HttpSession session) {
        checkAdmin(session);
        User user = userService.addUser(request.getUsername(), request.getPassword(), request.getNickname());
        return Result.success(UserResponse.fromUser(user));
    }

    @PutMapping("/users/{id}")
    public Result<UserResponse> updateUser(@PathVariable Long id, @RequestBody UpdateProfileRequest request, HttpSession session) {
        checkAdmin(session);
        User user = userService.updateUserByAdmin(id, request);
        return Result.success(UserResponse.fromUser(user));
    }

    @PutMapping("/users/{id}/password-reset")
    public Result<String> resetPassword(@PathVariable Long id, HttpSession session) {
        checkAdmin(session);
        userService.resetPassword(id);
        return Result.success("密码重置成功");
    }

    @PutMapping("/users/{id}/status")
    public Result<String> toggleStatus(@PathVariable Long id, HttpSession session) {
        checkAdmin(session);
        userService.toggleStatus(id);
        return Result.success("状态已更新");
    }
}
