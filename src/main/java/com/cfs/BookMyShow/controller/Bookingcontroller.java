package com.cfs.bms.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cfs.bms.DTO.BookingDto;
import com.cfs.bms.DTO.BookingReqDto;
import com.cfs.bms.service.BookingService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/bookings")
public class Bookingcontroller {
    BookingService bookingService;
    @PostMapping
    public ResponseEntity<BookingDto> createBooking(@Valid @RequestBody BookingReqDto bookingReq) {
        return new ResponseEntity<>(bookingService.createbooking(bookingReq),HttpStatus.CREATED);
    }
    @GetMapping("/{id}")
    public ResponseEntity<BookingDto> getBookingById(@PathVariable Long id){
        return ResponseEntity.ok(bookingService.getBookingById(id));
    }
}
