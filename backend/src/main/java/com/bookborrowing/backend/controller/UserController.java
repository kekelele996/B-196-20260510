package com.bookborrowing.backend.controller;

import com.bookborrowing.backend.common.Result;
import com.bookborrowing.backend.dto.UpdatePasswordRequest;
import com.bookborrowing.backend.dto.UpdateProfileRequest;
import com.bookborrowing.backend.dto.UserResponse;
import com.bookborrowing.backend.model.User;
import com.bookborrowing.backend.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    private User getSessionUser(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            throw new RuntimeException("未登录");
        }
        return user;
    }

    @GetMapping("/profile")
    public Result<UserResponse> getProfile(HttpSession session) {
        User user = getSessionUser(session);
        return Result.success(UserResponse.fromUser(userService.getUser(user.getId())));
    }

    @PutMapping("/profile")
    public Result<UserResponse> updateProfile(@RequestBody UpdateProfileRequest request, HttpSession session) {
        User user = getSessionUser(session);
        User updatedUser = userService.updateProfile(user.getId(), request);
        session.setAttribute("user", updatedUser); // Update session
        return Result.success(UserResponse.fromUser(updatedUser));
    }

    @PutMapping("/password")
    public Result<String> updatePassword(@RequestBody @Valid UpdatePasswordRequest request, HttpSession session) {
        User user = getSessionUser(session);
        userService.updatePassword(user.getId(), request);
        return Result.success("密码修改成功");
    }
}
