package baas.auth.dto;

import jakarta.validation.constraints.*;

public record UserCreateRequest(
        @NotBlank @Size(max = 50) String username,
        @NotBlank @Size(min = 8, max = 100) String password,
        @NotBlank @Email @Size(max = 100) String email,
        @Size(max = 100) String fullName
) {}
