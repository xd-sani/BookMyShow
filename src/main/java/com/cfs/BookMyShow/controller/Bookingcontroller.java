package com.cfs.BookMyShow.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cfs.BookMyShow.DTO.BookingDto;
import com.cfs.BookMyShow.DTO.BookingReqDto;
import com.cfs.BookMyShow.service.BookingService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/bookings")
public class Bookingcontroller {
    BookingService bookingService;
    @PostMapping("/create")
    public ResponseEntity<BookingDto> createBooking(@Valid @RequestBody BookingReqDto bookingReq) {
        return new ResponseEntity<>(bookingService.createbooking(bookingReq),HttpStatus.CREATED);
    }
    @GetMapping("/{id}")
    public ResponseEntity<BookingDto> getBookingById(@PathVariable Long id){
        return ResponseEntity.ok(bookingService.getBookingById(id));
    }
}
