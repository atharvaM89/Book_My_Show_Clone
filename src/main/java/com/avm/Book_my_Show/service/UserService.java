package com.avm.Book_my_Show.service;

import com.avm.Book_my_Show.dto.UserDto;
import com.avm.Book_my_Show.exception.ResourceNotFoundException;
import com.avm.Book_my_Show.model.User;
import com.avm.Book_my_Show.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class    UserService {

    @Autowired
    private UserRepository userRepository;

    public UserDto createUser(UserDto userDto)
    {
        User user=mapToEntity(userDto);
        User savedUser=userRepository.save(user);
        return mapToDto(savedUser);
    }

    public UserDto getUserById(Long id)
    {
        User user=userRepository.findById(id)
                .orElseThrow(()->new ResourceNotFoundException("Use not found with id: "+id));
        return mapToDto(user);
    }

    public List<UserDto> getAllUsers()
    {
        List<User> users=userRepository.findAll();
        return users.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    //update user
    //delete user

    private User mapToEntity(UserDto userDto) {
        User user = new User();
        user.setName(userDto.getName());
        user.setEmail(userDto.getEmail());
        user.setPassword(userDto.getPassword());
        user.setPhoneNumber(userDto.getPhoneNumber());

        // DEFAULT ROLE
        user.setRole(
                userDto.getRole() == null ? "USER" : userDto.getRole()
        );

        return user;
    }

    private UserDto mapToDto(User user) {
        UserDto userDto = new UserDto();
        userDto.setId(user.getId());
        userDto.setName(user.getName());
        userDto.setEmail(user.getEmail());
        userDto.setRole(user.getRole());   // 🔥 DO NOT MISS THIS
        userDto.setPhoneNumber(user.getPhoneNumber());
        return userDto;
    }
    public UserDto login(String email, String password) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Invalid email"));

        if (!user.getPassword().equals(password)) {
            throw new RuntimeException("Invalid password");
        }

        // 🔥 FORCE ROLE (VERY IMPORTANT)
        if (user.getRole() == null) {
            user.setRole("USER");
            userRepository.save(user);
        }

        user.setRole(user.getRole().toUpperCase()); // normalize

        return mapToDto(user);
    }
}

