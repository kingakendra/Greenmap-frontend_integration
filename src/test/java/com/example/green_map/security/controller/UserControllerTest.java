package com.example.green_map.security.controller;

import com.example.green_map.mapper.UserMapper;
import com.example.green_map.security.DTO.UserDTO;
import com.example.green_map.security.entity.User;
import com.example.green_map.security.enums.Role;
import com.example.green_map.security.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.BDDMockito.*;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserController userController;

    private User testUser;
    private UserDTO testUserDTO;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setUsername("testuser@example.com");
        testUser.setRole(Role.USER);

        testUserDTO = new UserDTO();
        testUserDTO.setUsername("testuser@example.com");
        testUserDTO.setRole(Role.USER);
    }

    @Test
    void getUserById_ShouldReturnUserDTO_WhenUserExists() {
        // Given
        Long userId = 1L;
        given(userService.findUserById(userId)).willReturn(testUser);
        given(userMapper.toResponse(testUser)).willReturn(testUserDTO);

        // When
        UserDTO result = userController.getUserById(userId);

        // Then
        assertNotNull(result);
        assertEquals("testuser@example.com", result.getUsername());
        verify(userService).findUserById(userId);
        verify(userMapper).toResponse(testUser);
    }

    @Test
    void getAllUsers_ShouldReturnListOfUserDTOs() {
        // Given
        List<User> users = List.of(testUser);
        List<UserDTO> userDTOs = List.of(testUserDTO);

        given(userService.listAllUsers()).willReturn(users);
        given(userMapper.toResponse(testUser)).willReturn(testUserDTO);

        // When
        List<UserDTO> result = userController.getAllUsers();

        // Then
        assertEquals(1, result.size());
        assertEquals("testuser@example.com", result.get(0).getUsername());
        verify(userService).listAllUsers();
        verify(userMapper).toResponse(testUser);
    }

    @Test
    void deleteUser_ShouldReturnSuccessMessage() {
        // Given
        Long id = 1L;
        willDoNothing().given(userService).deleteUserById(id);

        // When
        ResponseEntity<String> response = userController.deleteUser(id);

        // Then
        assertEquals(200, response.getStatusCodeValue());
        assertTrue(response.getBody().contains("was deleted successfully"));
        verify(userService).deleteUserById(id);
    }

    @Test
    void updateUser_ShouldReturnUpdatedUserDTO() {
        // Given
        given(userService.updateUser(testUserDTO)).willReturn(testUser);
        given(userMapper.toResponse(testUser)).willReturn(testUserDTO);

        // When
        ResponseEntity<UserDTO> response = userController.updateUser(testUserDTO);

        // Then
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals("testuser@example.com", response.getBody().getUsername());
        verify(userService).updateUser(testUserDTO);
        verify(userMapper).toResponse(testUser);
    }


}
