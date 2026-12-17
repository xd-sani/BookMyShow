package com.cfs.BookMyShow.controller;

import com.cfs.BookMyShow.DTO.ShowDto;
import com.cfs.BookMyShow.service.ShowService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/shows")
public class ShowController {
    private final ShowService showService;

    public ShowController(ShowService showService) {
        this.showService = showService;
    }

    @PostMapping("/create")
    public ResponseEntity<ShowDto> createShow(@Valid @RequestBody ShowDto showDto) {
        return new ResponseEntity<>(showService.createShow(showDto), HttpStatus.CREATED);
    }

    @GetMapping("/all")
    public ResponseEntity<List<ShowDto>> getAllShows() {
        return ResponseEntity.ok(showService.getAllShows());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ShowDto> getShowById(@PathVariable Long id) {
        return ResponseEntity.ok(showService.getShowById(id));
    }

    @GetMapping("/movie/{movieId}")
    public ResponseEntity<List<ShowDto>> getShowsByMovie(@PathVariable Long movieId) {
        return ResponseEntity.ok(showService.getShowByMovie(movieId));
    }

    @GetMapping("/screen/{screenId}")
    public ResponseEntity<List<ShowDto>> getShowsByScreen(@PathVariable Long screenId) {
        return ResponseEntity.ok(showService.getShowByScreen(screenId));
    }

    @GetMapping("/search")
    public ResponseEntity<List<ShowDto>> getShowsByMovieAndCity(@RequestParam Long movieId,
                                                                @RequestParam String city) {
        return ResponseEntity.ok(showService.getShowByMovieAndCity(movieId, city));
    }

    @GetMapping("/date-range")
    public ResponseEntity<List<ShowDto>> getShowsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        return ResponseEntity.ok(showService.getShowByDateRange(start, end));
    }
}
