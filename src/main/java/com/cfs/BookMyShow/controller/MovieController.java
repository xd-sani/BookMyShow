package com.cfs.BookMyShow.controller;


import com.cfs.BookMyShow.DTO.MovieDto;
import com.cfs.BookMyShow.Deleting.Reset;
import com.cfs.BookMyShow.service.MovieService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/movies")
public class MovieController {
    @Autowired
    private MovieService movieService;
    @Autowired
    private Reset reset;
    @PostMapping("/create")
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
    @PostMapping("/update/{id}")
    public ResponseEntity<MovieDto> updateMovie(@PathVariable Long id,@RequestBody MovieDto movieDto){
        return new ResponseEntity<>(movieService.updateMovie(id,movieDto),HttpStatus.CREATED);
    }
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteMovie(@PathVariable Long id){
        movieService.delete(id);
        reset.resetIds("movies");
        return ResponseEntity.ok("Movie Deleted");
    }
}
