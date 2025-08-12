package com.example.green_map.security.record;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Response returned after successful user registration")
public record RegisterResponse(


        @Schema(description = "Username of the newly registered user", example = "johndoe")
        String username,

        @Schema(description = "Assigned role of the user", example = "USER")
        String role,

        @JsonProperty("access_token")
        @Schema(description = "JWT access token", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
        String token
) {
}
