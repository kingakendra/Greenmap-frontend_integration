package com.example.green_map.security.controller;

import com.example.green_map.mapper.UserMapper;
import com.example.green_map.security.DTO.UserDTO;
import com.example.green_map.security.entity.User;
import com.example.green_map.security.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "User Manager", description = "User listing, creation, update, deletion by ID")
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;

    @GetMapping("/{id}")
    @Operation(
            summary = "Get user by ID",
            description = "Returns a user by their internal ID.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "User found"),
                    @ApiResponse(responseCode = "404", description = "User not found")
            }
    )
    public UserDTO getUserById(@PathVariable("id") Long id) {
        User user = userService.findUserById(id);
        return userMapper.toResponse(user);
    }

    @GetMapping
    @Operation(
            summary = "List all users",
            description = "Returns a list of all registered users.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Users listed successfully")
            }
    )
    public List<UserDTO> getAllUsers() {
        return userService.listAllUsers().stream()
                .map(userMapper::toResponse)
                .collect(Collectors.toList());
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Delete user by ID",
            description = "Deletes a user with the specified ID.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "User deleted successfully"),
                    @ApiResponse(responseCode = "404", description = "User not found")
            }
    )
    public ResponseEntity<String> deleteUser(@PathVariable("id") Long id) {
        userService.deleteUserById(id);
        return ResponseEntity.ok("User with ID '" + id + "' was deleted successfully.");
    }


    @PutMapping
    @Operation(
            summary = "Update user's role",
            description = "Updates the role of a user based on their ID.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "User updated successfully"),
                    @ApiResponse(responseCode = "404", description = "User not found")
            }
    )
    public ResponseEntity<UserDTO> updateUser(@Valid @RequestBody UserDTO newUserDTO) {
        User updated = userService.updateUser(newUserDTO);
        return ResponseEntity.ok(userMapper.toResponse(updated));
    }


}
