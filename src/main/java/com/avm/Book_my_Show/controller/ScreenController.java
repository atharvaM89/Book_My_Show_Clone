package com.avm.Book_my_Show.controller;

import com.avm.Book_my_Show.model.Screen;
import com.avm.Book_my_Show.model.Theater;
import com.avm.Book_my_Show.repository.ScreenRepository;
import com.avm.Book_my_Show.repository.TheaterRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/screens")
public class ScreenController {

    private final ScreenRepository screenRepository;
    private final TheaterRepository theaterRepository;

    public ScreenController(ScreenRepository screenRepository, TheaterRepository theaterRepository) {
        this.screenRepository = screenRepository;
        this.theaterRepository = theaterRepository;
    }

    @PostMapping
    public ResponseEntity<Screen> createScreen(
            @RequestParam Long theaterId,
            @RequestParam String name,
            @RequestParam Integer totalSeats
    ) {
        Theater theater = theaterRepository.findById(theaterId)
                .orElseThrow(() -> new RuntimeException("Theater not found"));

        Screen screen = new Screen();
        screen.setName(name);
        screen.setTotalSeats(totalSeats);
        screen.setTheater(theater);

        return ResponseEntity.ok(screenRepository.save(screen));
    }
}