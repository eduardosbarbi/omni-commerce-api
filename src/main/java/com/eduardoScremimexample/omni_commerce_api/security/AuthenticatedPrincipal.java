package com.eduardoScremimexample.omni_commerce_api.security;

import java.security.Principal;
import java.util.UUID;

public record AuthenticatedPrincipal(UUID userId, String email) implements Principal {

    @Override
    public String getName() {
        return email;
    }
}
