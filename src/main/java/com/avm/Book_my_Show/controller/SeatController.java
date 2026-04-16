package com.avm.Book_my_Show.controller;

import com.avm.Book_my_Show.model.Screen;
import com.avm.Book_my_Show.model.Seat;
import com.avm.Book_my_Show.repository.ScreenRepository;
import com.avm.Book_my_Show.repository.SeatRepository;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/seats")
public class SeatController {

        private final SeatRepository seatRepository;
    private final ScreenRepository screenRepository;

    public SeatController(SeatRepository seatRepository, ScreenRepository screenRepository) {
        this.seatRepository = seatRepository;
        this.screenRepository = screenRepository;
    }

    @PostMapping("/generate")
    public String generateSeats(
            @RequestParam Long screenId,
            @RequestParam int rows,
            @RequestParam int cols
    ) {
        Screen screen = screenRepository.findById(screenId)
                .orElseThrow(() -> new RuntimeException("Screen not found"));

        for (int r = 0; r < rows; r++) {
            for (int c = 1; c <= cols; c++) {
                Seat seat = new Seat();
                seat.setSeatNumber((char) ('A' + r) + String.valueOf(c));
                seat.setSeatType("GOLD");
                seat.setBasePrice(200.0);
                seat.setScreen(screen);
                seatRepository.save(seat);
            }
        }
        return "Seats generated successfully";
    }
}