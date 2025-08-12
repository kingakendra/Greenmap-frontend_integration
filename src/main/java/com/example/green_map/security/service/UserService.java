package com.example.green_map.security.service;


import com.example.green_map.mapper.UserMapper;
import com.example.green_map.security.DTO.UserDTO;
import com.example.green_map.security.entity.User;

import com.example.green_map.security.exceptions.UserNotFoundException;
import com.example.green_map.security.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;


    public User findUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException(username));
    }

    public List<User> listAllUsers() {
        return userRepository.findAll();
    }

    @Transactional
    public void deleteUserByUsername(String username) {
        userRepository.deleteByUsername(username);
    }


    public User updateUser(UserDTO newUserDTO) {
        User user = userRepository.findByUsername(newUserDTO.getUsername())
                .orElseThrow(() -> new UserNotFoundException(newUserDTO.getUsername()));
        userMapper.updateEntityFromDto(user, newUserDTO);

        return userRepository.save(user);
    }

    public User findUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + id));
    }

    public void deleteUserById(Long id) {
        if (!userRepository.existsById(id)) {
            throw new UserNotFoundException("ID: " + id);
        }
        userRepository.deleteById(id);
    }


}



