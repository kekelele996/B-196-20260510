package com.bookborrowing.backend.service;

import com.bookborrowing.backend.dto.RegisterRequest;
import com.bookborrowing.backend.dto.UpdatePasswordRequest;
import com.bookborrowing.backend.dto.UpdateProfileRequest;
import com.bookborrowing.backend.model.Role;
import com.bookborrowing.backend.model.User;
import com.bookborrowing.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public User register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("用户名已存在");
        }
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new RuntimeException("两次密码输入不一致");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(encryptPassword(request.getPassword()));
        user.setNickname(request.getNickname());
        user.setRole(Role.USER); // 默认注册为普通用户
        user.setEnabled(true);

        return userRepository.save(user);
    }

    public User login(String username, String password) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty()) {
            throw new RuntimeException("用户不存在");
        }
        User user = userOpt.get();
        if (!user.getPassword().equals(encryptPassword(password))) {
            throw new RuntimeException("密码错误");
        }
        if (!user.isEnabled()) {
            throw new RuntimeException("账号已被禁用");
        }
        return user;
    }

    public User getUser(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new RuntimeException("用户不存在"));
    }

    public User updateProfile(Long userId, UpdateProfileRequest request) {
        User user = getUser(userId);
        if (request.getNickname() != null) user.setNickname(request.getNickname());
        if (request.getPhone() != null) user.setPhone(request.getPhone());
        if (request.getEmail() != null) user.setEmail(request.getEmail());
        return userRepository.save(user);
    }

    public void updatePassword(Long userId, UpdatePasswordRequest request) {
        User user = getUser(userId);
        if (!user.getPassword().equals(encryptPassword(request.getOldPassword()))) {
            throw new RuntimeException("原密码错误");
        }
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new RuntimeException("两次新密码输入不一致");
        }
        user.setPassword(encryptPassword(request.getNewPassword()));
        userRepository.save(user);
    }

    // Admin methods
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User addUser(String username, String password, String nickname) {
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("用户名已存在");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(encryptPassword(password));
        user.setNickname(nickname);
        user.setRole(Role.USER);
        user.setEnabled(true);
        return userRepository.save(user);
    }

    public void resetPassword(Long userId) {
        User user = getUser(userId);
        user.setPassword(encryptPassword("123456")); // 默认密码
        userRepository.save(user);
    }

    public void toggleStatus(Long userId) {
        User user = getUser(userId);
        user.setEnabled(!user.isEnabled());
        userRepository.save(user);
    }
    
    public User updateUserByAdmin(Long id, UpdateProfileRequest request) {
        User user = getUser(id);
        if (request.getNickname() != null) user.setNickname(request.getNickname());
        if (request.getPhone() != null) user.setPhone(request.getPhone());
        if (request.getEmail() != null) user.setEmail(request.getEmail());
        if (request.getRole() != null) {
            try {
                user.setRole(Role.valueOf(request.getRole()));
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("无效的角色");
            }
        }
        return userRepository.save(user);
    }

    private String encryptPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("加密算法不可用", e);
        }
    }
}
