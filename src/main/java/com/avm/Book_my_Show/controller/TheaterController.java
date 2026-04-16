package com.avm.Book_my_Show.controller;

import com.avm.Book_my_Show.dto.TheaterDto;
import com.avm.Book_my_Show.service.TheaterService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/theaters")
public class TheaterController {

    private final TheaterService theaterService;

    public TheaterController(TheaterService theaterService) {
        this.theaterService = theaterService;
    }

    @PostMapping
    public ResponseEntity<TheaterDto> createTheater(@RequestBody TheaterDto theaterDto) {
        return new ResponseEntity<>(
                theaterService.createTheater(theaterDto),
                HttpStatus.CREATED
        );
    }
}