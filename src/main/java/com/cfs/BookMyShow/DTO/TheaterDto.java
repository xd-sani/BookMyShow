package com.cfs.BookMyShow.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TheaterDto {
    private Long id;
    @NotBlank(message = "Theater name is required")
    private String name;
    private String address;
    @PositiveOrZero(message = "Total screens cannot be negative")
    private Integer totalScreens;
    @NotBlank(message = "City is required")
    private String city;
}
