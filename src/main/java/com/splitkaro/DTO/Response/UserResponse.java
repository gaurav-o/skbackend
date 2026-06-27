package com.splitkaro.DTO.Response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UserResponse {
    private Long id;
    private String name;
    private String phone;
    private String profilePicUrl;
    private boolean isActive;
}