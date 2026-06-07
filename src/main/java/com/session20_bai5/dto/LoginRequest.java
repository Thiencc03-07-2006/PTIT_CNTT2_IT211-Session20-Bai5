package com.session20_bai5.dto;

import lombok.Data;

@Data
public class LoginRequest {
    private String email;
    private String password;
}
