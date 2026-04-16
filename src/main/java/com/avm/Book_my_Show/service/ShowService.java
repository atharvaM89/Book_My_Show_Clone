package com.avm.Book_my_Show.service;

import com.avm.Book_my_Show.dto.*;
import com.avm.Book_my_Show.exception.ResourceNotFoundException;
import com.avm.Book_my_Show.model.*;
import com.avm.Book_my_Show.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ShowService {

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private ScreenRepository screenRepository;

    @Autowired
    private ShowRepository showRepository;

    @Autowired
    private ShowSeatRepository showSeatRepository;
    @Transactional
    public void deleteShow(Long showId) {

        Show show = showRepository.findById(showId)
                .orElseThrow(() -> new ResourceNotFoundException("Show not found"));

        showRepository.delete(show);
    }

    // ================= ADMIN CREATE SHOW =================
    @Transactional
    public ShowDto createShow(ShowDto showDto) {

        Movie movie = movieRepository.findById(showDto.getMovie().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Movie Not Found"));

        Screen screen = screenRepository.findById(showDto.getScreen().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Screen Not Found"));

        Show show = new Show();
        show.setMovie(movie);
        show.setScreen(screen);
        show.setStartTime(showDto.getStartTime());
        show.setEndTime(showDto.getEndTime());

        Show savedShow = showRepository.save(show);

        // ✅ AUTO CREATE SHOW SEATS
        List<Seat> seats = savedShow.getScreen().getSeats();
        for (Seat seat : seats) {
            ShowSeat showSeat = new ShowSeat();
            showSeat.setShow(savedShow);
            showSeat.setSeat(seat);
            showSeat.setStatus("AVAILABLE");
            showSeat.setPrice(seat.getBasePrice());
            showSeatRepository.save(showSeat);
        }

        List<ShowSeat> availableSeats =
                showSeatRepository.findByShowIdAndStatus(savedShow.getId(), "AVAILABLE");

        return mapToDto(savedShow, availableSeats);
    }

    // ================= USER APIs =================
    public ShowDto getShowById(Long id) {
        Show show = showRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Show not found with id: " + id));

        List<ShowSeat> availableSeats =
                showSeatRepository.findByShowIdAndStatus(show.getId(), "AVAILABLE");

        return mapToDto(show, availableSeats);
    }

    public List<ShowDto> getAllShows() {
        return showRepository.findAll()
                .stream()
                .map(show -> mapToDto(
                        show,
                        showSeatRepository.findByShowIdAndStatus(show.getId(), "AVAILABLE")
                ))
                .collect(Collectors.toList());
    }

    public List<ShowDto> getShowsByMovie(Long movieId) {
        return showRepository.findByMovieId(movieId)
                .stream()
                .map(show -> mapToDto(
                        show,
                        showSeatRepository.findByShowIdAndStatus(show.getId(), "AVAILABLE")
                ))
                .collect(Collectors.toList());
    }

    public List<ShowDto> getShowsByMovieAndCity(Long movieId, String city) {
        return showRepository.findByMovie_IdAndScreen_Theater_City(movieId, city)
                .stream()
                .map(show -> mapToDto(
                        show,
                        showSeatRepository.findByShowIdAndStatus(show.getId(), "AVAILABLE")
                ))
                .collect(Collectors.toList());
    }

    public List<ShowDto> getShowsByDateRange(LocalDateTime start, LocalDateTime end) {
        return showRepository.findByStartTimeBetween(start, end)
                .stream()
                .map(show -> mapToDto(
                        show,
                        showSeatRepository.findByShowIdAndStatus(show.getId(), "AVAILABLE")
                ))
                .collect(Collectors.toList());
    }

    // ================= MAPPER =================
    private ShowDto mapToDto(Show show, List<ShowSeat> availableSeats) {

        ShowDto showDto = new ShowDto();
        showDto.setId(show.getId());
        showDto.setStartTime(show.getStartTime());
        showDto.setEndTime(show.getEndTime());

        showDto.setMovie(new MovieDto(
                show.getMovie().getId(),
                show.getMovie().getTitle(),
                show.getMovie().getDescription(),
                show.getMovie().getLanguage(),
                show.getMovie().getGenre(),
                show.getMovie().getDurationMins(),
                show.getMovie().getReleaseDate(),
                show.getMovie().getPosterUrl()
        ));

        TheaterDto theaterDto = new TheaterDto(
                show.getScreen().getTheater().getId(),
                show.getScreen().getTheater().getName(),
                show.getScreen().getTheater().getAddress(),
                show.getScreen().getTheater().getCity(),
                show.getScreen().getTheater().getTotalScreens()
        );

        showDto.setScreen(new ScreenDto(
                show.getScreen().getId(),
                show.getScreen().getName(),
                show.getScreen().getTotalSeats(),
                theaterDto
        ));

        List<ShowSeatDto> seatDtos = availableSeats.stream()
                .map(seat -> new ShowSeatDto(
                        seat.getId(),
                        new SeatDto(
                                seat.getSeat().getId(),
                                seat.getSeat().getSeatNumber(),
                                seat.getSeat().getSeatType(),
                                seat.getSeat().getBasePrice()
                        ),
                        seat.getStatus(),
                        seat.getPrice()
                ))
                .collect(Collectors.toList());

        showDto.setAvailableSeats(seatDtos);
        return showDto;
    }
}