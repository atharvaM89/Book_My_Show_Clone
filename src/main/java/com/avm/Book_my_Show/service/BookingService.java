package com.avm.Book_my_Show.service;




import com.avm.Book_my_Show.dto.*;
import com.avm.Book_my_Show.exception.ResourceNotFoundException;
import com.avm.Book_my_Show.exception.SeatUnavailableException;
import com.avm.Book_my_Show.model.*;
import com.avm.Book_my_Show.repository.BookingRepository;
import com.avm.Book_my_Show.repository.ShowRepository;
import com.avm.Book_my_Show.repository.ShowSeatRepository;
import com.avm.Book_my_Show.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class BookingService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ShowRepository showRepository;

    @Autowired
    private ShowSeatRepository showSeatRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Transactional
    public BookingDto createBooking(BookingRequestDto bookingRequest)
    {
        User user= userRepository.findById(bookingRequest.getUserId())
                .orElseThrow(()->new ResourceNotFoundException("User Not Found"));

        Show show = showRepository.findById(bookingRequest.getShowId())
                .orElseThrow(()->new ResourceNotFoundException("Show Not Found"));

        List<ShowSeat> selectedSeats=showSeatRepository.findAllById(bookingRequest.getSeatIds());

        for(ShowSeat seat:selectedSeats)
        {
            if(!"AVAILABLE".equals(seat.getStatus()))
            {
                throw  new SeatUnavailableException("Seat "+seat.getSeat().getSeatNumber()+" is not available");
            }
            seat.setStatus("LOCKED");
        }
        showSeatRepository.saveAll(selectedSeats);

        Double totalAmount=selectedSeats.stream()
                .mapToDouble(ShowSeat::getPrice)
                .sum();

        //payment
        Payment payment=new Payment();
        payment.setAmount(totalAmount);
        payment.setPaymentTime(LocalDateTime.now());
        payment.setPaymentMethod(bookingRequest.getPaymentMethod());
        payment.setStatus("SUCCESS");
        payment.setTransactionId(UUID.randomUUID().toString());


        //booking
        Booking booking=new Booking();
        booking.setUser(user);
        booking.setShow(show);
        booking.setBookingTime(LocalDateTime.now());
        booking.setStatus("CONFIRMED");
        booking.setTotalAmount(totalAmount);
        booking.setBookingNumber(UUID.randomUUID().toString());
        booking.setPayment(payment);

        Booking saveBooking=bookingRepository.save(booking);

        selectedSeats.forEach(seat->
        {
            seat.setStatus("BOOKED");
            seat.setBooking(saveBooking);
        });
        showSeatRepository.saveAll(selectedSeats);
        return mapToBookingDto(saveBooking,selectedSeats);
    }


    public BookingDto getBookingById(Long id)
    {
        Booking booking=bookingRepository.findById(id)
                .orElseThrow(()->new ResourceNotFoundException("Booking Not Found"));
        List<ShowSeat> seats=showSeatRepository.findAll()
                .stream().
                filter(seat->seat.getBooking()!=null && seat.getBooking().getId().equals(booking.getId()))
                .collect(Collectors.toList());
        return mapToBookingDto(booking,seats);
    }

    private BookingDto getBookingByNumber(String bookingNumber)
    {
        Booking booking=bookingRepository.findByBookingNumber(bookingNumber)
                .orElseThrow(()->new ResourceNotFoundException("Booking Not Found"));
        List<ShowSeat> seats=showSeatRepository.findAll()
                .stream().
                filter(seat->seat.getBooking()!=null && seat.getBooking().getId().equals(booking.getId()))
                .collect(Collectors.toList());
        return mapToBookingDto(booking,seats);
    }

    private List<BookingDto> getBookingByUserId(Long userId)
    {
        List<Booking> bookings = bookingRepository.findByUserId(userId);
        return bookings.stream()
                .map(booking -> {
                    List<ShowSeat> seats=showSeatRepository.findAll()
                            .stream().
                            filter(seat->seat.getBooking()!=null && seat.getBooking().getId().equals(booking.getId()))
                            .collect(Collectors.toList());
                    return mapToBookingDto(booking,seats);
                })
                .collect(Collectors.toList());

    }

    @Transactional
    public BookingDto cancelBooking(Long id)
    {
        Booking booking=bookingRepository.findById(id)
                .orElseThrow(()->new ResourceNotFoundException("Booking Not found"));

        booking.setStatus("CANCELLED");

        List<ShowSeat> seats=showSeatRepository.findAll()
                .stream()
                .filter(seat->seat.getBooking()!=null && seat.getBooking().getId().equals(booking.getId()))
                .collect(Collectors.toList());

        seats.forEach(seat->{
            seat.setStatus("AVAILABLE");
            seat.setBooking(null);
        });

        if (booking.getPayment()!=null)
        {
            booking.getPayment().setStatus("REFUNDED");
        }

        Booking updateBooking=bookingRepository.save(booking);
        showSeatRepository.saveAll(seats);
        return mapToBookingDto(updateBooking,seats);

    }


    private BookingDto mapToBookingDto(Booking booking, List<ShowSeat> seats) {

        BookingDto bookingDto = new BookingDto();
        bookingDto.setId(booking.getId());
        bookingDto.setBookingNumber(booking.getBookingNumber());
        bookingDto.setBookingTime(booking.getBookingTime());
        bookingDto.setStatus(booking.getStatus());          // ✅ FIX
        bookingDto.setTotalAmount(booking.getTotalAmount());

        // ---------- USER ----------
        UserDto userDto = new UserDto();
        userDto.setId(booking.getUser().getId());
        userDto.setName(booking.getUser().getName());
        userDto.setEmail(booking.getUser().getEmail());
        userDto.setPhoneNumber(booking.getUser().getPhoneNumber());
        bookingDto.setUser(userDto);

        // ---------- MOVIE ----------
        MovieDto movieDto = new MovieDto(
                booking.getShow().getMovie().getId(),
                booking.getShow().getMovie().getTitle(),
                booking.getShow().getMovie().getDescription(),
                booking.getShow().getMovie().getLanguage(),
                booking.getShow().getMovie().getGenre(),
                booking.getShow().getMovie().getDurationMins(),
                booking.getShow().getMovie().getReleaseDate(),
                booking.getShow().getMovie().getPosterUrl()
        );

        // ---------- THEATER ----------
        TheaterDto theaterDto = new TheaterDto(
                booking.getShow().getScreen().getTheater().getId(),
                booking.getShow().getScreen().getTheater().getName(),
                booking.getShow().getScreen().getTheater().getAddress(),
                booking.getShow().getScreen().getTheater().getCity(),
                booking.getShow().getScreen().getTheater().getTotalScreens()
        );

        // ---------- SCREEN ----------
        ScreenDto screenDto = new ScreenDto(
                booking.getShow().getScreen().getId(),
                booking.getShow().getScreen().getName(),
                booking.getShow().getScreen().getTotalSeats(),
                theaterDto
        );

        // ---------- SHOW ----------
        ShowDto showDto = new ShowDto();
        showDto.setId(booking.getShow().getId());
        showDto.setStartTime(booking.getShow().getStartTime());
        showDto.setEndTime(booking.getShow().getEndTime());
        showDto.setMovie(movieDto);
        showDto.setScreen(screenDto);
        bookingDto.setShow(showDto);   // ✅ SET BEFORE USE

        // ---------- SEATS ----------
        List<ShowSeatDto> seatDtos = seats.stream().map(seat -> {
            SeatDto seatDto = new SeatDto(
                    seat.getSeat().getId(),
                    seat.getSeat().getSeatNumber(),
                    seat.getSeat().getSeatType(),
                    seat.getSeat().getBasePrice()
            );

            return new ShowSeatDto(
                    seat.getId(),
                    seatDto,
                    seat.getStatus(),
                    seat.getPrice()
            );
        }).toList();

        bookingDto.setSeats(seatDtos);

        // ---------- PAYMENT ----------
        if (booking.getPayment() != null) {
            PaymentDto paymentDto = new PaymentDto(
                    booking.getPayment().getId(),
                    booking.getPayment().getTransactionId(),
                    booking.getPayment().getAmount(),
                    booking.getPayment().getPaymentTime(),
                    booking.getPayment().getPaymentMethod(),
                    booking.getPayment().getStatus()
            );
            bookingDto.setPayment(paymentDto);
        }

        return bookingDto;
    }
}

