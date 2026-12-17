package com.cfs.BookMyShow.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingReqDto {
    @NotNull(message = "User ID is required")
    private Long userId;
    @NotNull(message = "Show ID is required")
    private Long showId;
    @NotEmpty(message = "At least one seat ID is required")
    private List<Long> seatIds;
    @NotBlank(message = "Payment method is required")
    private String paymentMethod;
}
