package baas.auth.dto;

import java.time.LocalDateTime;
import java.util.Set;

public record UserResponse(
        Long id,
        String username,
        String email,
        String fullName,
        Set<String> roles,
        boolean enabled,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
