package com.cfs.BookMyShow.DTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MovieDto {
    private Long id;
    @NotBlank(message = "Movie title is required")
    private String title;
    private String description;
    @NotBlank(message = "Language is required")
    private String language;
    @Positive(message = "Duration must be positive")
    private Integer durationMins;
    private String releaseDate;
    private String posterUrl;
}
