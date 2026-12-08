package com.airline.management.controller;

import com.airline.management.constant.Constant;
import com.airline.management.dto.ReservationDto;
import com.airline.management.pojo.req.BookFlightRequestPojo;
import com.airline.management.pojo.res.ApiResponsePojo;
import com.airline.management.pojo.res.BookingResponsePojo;
import com.airline.management.service.interfaces.BookingService;
import jakarta.validation.Valid;
import java.util.List;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for flight booking, journey details, and boarding pass retrieval.
 */
@RestController
@RequestMapping(Constant.API_BASE + "/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final ModelMapper modelMapper;

    public BookingController(BookingService bookingService, ModelMapper modelMapper) {
        this.bookingService = bookingService;
        this.modelMapper = modelMapper;
    }

    @PostMapping
    public ResponseEntity<ApiResponsePojo<BookingResponsePojo>> bookFlight(
            @Valid @RequestBody BookFlightRequestPojo request) {
        ReservationDto requestDto = modelMapper.map(request, ReservationDto.class);
        ReservationDto bookedDto = bookingService.bookFlight(requestDto);
        BookingResponsePojo response = modelMapper.map(bookedDto, BookingResponsePojo.class);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponsePojo.ok("Ticket booked successfully", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponsePojo<List<BookingResponsePojo>>> getAllBookings() {
        List<BookingResponsePojo> bookings = bookingService.getAllReservations().stream()
                .map(dto -> modelMapper.map(dto, BookingResponsePojo.class))
                .toList();
        return ResponseEntity.ok(ApiResponsePojo.ok("Reservations fetched", bookings));
    }

    @GetMapping("/{pnr}")
    public ResponseEntity<ApiResponsePojo<BookingResponsePojo>> getBookingByPnr(
            @PathVariable String pnr) {
        ReservationDto dto = bookingService.getReservationByPnr(pnr);
        BookingResponsePojo response = modelMapper.map(dto, BookingResponsePojo.class);
        return ResponseEntity.ok(ApiResponsePojo.ok("Reservation found", response));
    }
}
