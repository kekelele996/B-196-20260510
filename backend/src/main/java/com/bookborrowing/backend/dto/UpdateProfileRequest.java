package com.bookborrowing.backend.dto;

import lombok.Data;

@Data
public class UpdateProfileRequest {
    private String nickname;
    private String phone;
    private String email;
    private String role;
}
