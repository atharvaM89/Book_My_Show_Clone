package com.avm.Book_my_Show.controller;

import com.avm.Book_my_Show.dto.LoginRequestDto;
import com.avm.Book_my_Show.dto.UserDto;
import com.avm.Book_my_Show.service.UserService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/login")
    public UserDto login(@RequestBody LoginRequestDto request) {
        return userService.login(request.getEmail(), request.getPassword());
    }
}