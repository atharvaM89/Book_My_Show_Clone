package com.avm.Book_my_Show.dto;

import lombok.Data;

@Data
public class LoginRequestDto {
    private String email;
    private String password;
}