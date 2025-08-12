package com.example.green_map.security.DTO;

import com.example.green_map.security.enums.Role;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO representing a user with ID, username and role information")
public class UserDTO {

    @Schema(description = "User's internal ID", example = "1")
    private Long id;

    @JsonProperty("userName")
    @Schema(
            description = "User's username, used as a unique identifier (can be email)",
            example = "user@example.com"
    )
    private String username;

    @Schema(
            description = "Role assigned to the user (e.g., USER, ADMIN)",
            example = "USER"
    )
    private Role role;
}
