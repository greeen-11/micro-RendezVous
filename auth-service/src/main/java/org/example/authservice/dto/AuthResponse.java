package org.example.authservice.dto;

import lombok.Data;

@Data
public class AuthResponse {
    private String token;
    private String username;
    private Long userId;
    private String role;
}
