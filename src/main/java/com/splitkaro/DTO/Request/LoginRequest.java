package com.splitkaro.DTO.Request;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class LoginRequest {
    private String phone;
    private String password;
}