package com.cfs.BookMyShow.service;

import com.cfs.BookMyShow.DTO.MovieDto;
import com.cfs.BookMyShow.exception.ResourseNotFound;
import com.cfs.BookMyShow.model.Movie;
import com.cfs.BookMyShow.repositry.MovieRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MovieService {
    private final MovieRepo movieRepo;

    public MovieService(MovieRepo movieRepo) {
        this.movieRepo = movieRepo;
    }

    @Transactional
    public MovieDto createMovie(MovieDto movieDto) {
        Movie movie = mapToEntity(movieDto);
        Movie savemovie = movieRepo.save(movie);
        return mapToDto(savemovie);
    }

    @Transactional(readOnly = true)
    public MovieDto getMovieById(Long id) {
        Movie movie = movieRepo.findById(id)
                .orElseThrow(() -> new ResourseNotFound("Movie Not Found"));
        return mapToDto(movie);
    }

    @Transactional(readOnly = true)
    public List<MovieDto> getAllMovies() {
        return movieRepo.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<MovieDto> searchMovies(String title) {
        return movieRepo.findByTitle(title).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public MovieDto updateMovie(Long id, MovieDto movieDto) {
        Movie movie = movieRepo.findById(id)
                .orElseThrow(() -> new ResourseNotFound("Movie Not Found"));
        movie.setDescription(movieDto.getDescription());
        movie.setLanguage(movieDto.getLanguage());
        movie.setTitle(movieDto.getTitle());
        movie.setPosterUrl(movieDto.getPosterUrl());
        movie.setReleaseDate(movieDto.getReleaseDate());
        movie.setDurationMins(movieDto.getDurationMins());
        Movie updated = movieRepo.save(movie);
        return mapToDto(updated);
    }

    @Transactional
    public void delete(Long id) {
        Movie movie = movieRepo.findById(id)
                .orElseThrow(() -> new ResourseNotFound("Movie Not Found with id " + id));
        movieRepo.delete(movie);
    }

    @Transactional(readOnly = true)
    public List<MovieDto> getMoviesByLanguage(String language) {
        return movieRepo.findByLanguage(language).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public Movie mapToEntity(MovieDto movieDto) {
        Movie movie = new Movie();
        movie.setDescription(movieDto.getDescription());
        movie.setLanguage(movieDto.getLanguage());
        movie.setTitle(movieDto.getTitle());
        movie.setPosterUrl(movieDto.getPosterUrl());
        movie.setReleaseDate(movieDto.getReleaseDate());
        movie.setDurationMins(movieDto.getDurationMins());
        return movie;
    }

    public MovieDto mapToDto(Movie movie) {
        MovieDto movieDto = new MovieDto();
        movieDto.setId(movie.getId());
        movieDto.setTitle(movie.getTitle());
        movieDto.setDurationMins(movie.getDurationMins());
        movieDto.setLanguage(movie.getLanguage());
        movieDto.setReleaseDate(movie.getReleaseDate());
        movieDto.setPosterUrl(movie.getPosterUrl());
        movieDto.setDescription(movie.getDescription());
        return movieDto;
    }
}
