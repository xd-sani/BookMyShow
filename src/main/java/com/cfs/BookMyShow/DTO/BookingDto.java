package com.cfs.BookMyShow.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingDto {
    private Long id;
    private String bookingNumber;
    private LocalDateTime BookingTime;
    private UserDto user;
    private ScreenDto screen;
    private ShowDto show;
    private String status;
    private double totalamount;
    private List<ShowSeatsDto> seats;
    private PaymentDto payment;
    private TheaterDto theater;
}
