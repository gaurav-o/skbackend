package com.splitkaro.DTO.Request;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class RegisterRequest {
    private String phone;
    private String name;
    private String password;
}