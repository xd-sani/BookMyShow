package com.cfs.BookMyShow.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShowSeatsDto {
    private Long id;
    private SeatDto seat;
    private String status;
    private double price;
}
