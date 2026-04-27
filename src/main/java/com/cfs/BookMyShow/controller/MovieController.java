package com.cfs.bms.controller;


import com.cfs.bms.DTO.MovieDto;
import com.cfs.bms.service.MovieService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/movies")
public class MovieController {
    @Autowired
    private MovieService movieService;
    @PostMapping
    public ResponseEntity<MovieDto> createBooking(@Valid @RequestBody MovieDto movieDto) {
        return new ResponseEntity<>(movieService.createMovie(movieDto), HttpStatus.CREATED);
    }
    @GetMapping("/{id}")
    public ResponseEntity<MovieDto> getMovieById(@PathVariable Long id){
        return ResponseEntity.ok(movieService.getMovieById(id));
    }
    @GetMapping("/all")
    public ResponseEntity<List<MovieDto>> getAllMovies(){
        return ResponseEntity.ok (movieService.getAllMovies());
    }
    @PostMapping("/{id}")
    public ResponseEntity<MovieDto> updateMovie(@PathVariable Long id,@RequestBody MovieDto movieDto){
        return new ResponseEntity<>(movieService.updateMovie(id,movieDto),HttpStatus.CREATED);
    }
}
