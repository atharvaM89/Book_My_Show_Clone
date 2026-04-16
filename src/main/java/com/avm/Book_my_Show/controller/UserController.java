package com.avm.Book_my_Show.controller;

import com.avm.Book_my_Show.dto.UserDto;
import com.avm.Book_my_Show.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // CREATE USER (THIS IS WHAT POSTMAN WILL CALL)
    @PostMapping
    public UserDto createUser(@RequestBody UserDto userDto) {
        return userService.createUser(userDto);
    }

    // OPTIONAL (for checking)
    @GetMapping
    public List<UserDto> getAllUsers() {
        return userService.getAllUsers();
    }
}