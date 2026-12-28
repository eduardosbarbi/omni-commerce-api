package com.eduardoScremimexample.omni_commerce_api.dto;

import com.eduardoScremimexample.omni_commerce_api.entity.Role;

import java.util.UUID;

public record AuthResponse(
        String token,
        UUID userId,
        String email,
        Role role
) {
}
