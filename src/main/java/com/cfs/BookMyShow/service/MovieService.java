package com.cfs.BookMyShow.service;

import com.cfs.BookMyShow.DTO.MovieDto;
import com.cfs.BookMyShow.exception.ResourseNotFound;
import com.cfs.BookMyShow.model.Movie;
import com.cfs.BookMyShow.repositry.MovieRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MovieService {
    @Autowired
    private MovieRepo movieRepo;
    public MovieDto createMovie(MovieDto movieDto){
        Movie movie=mapToEntity(movieDto);
        Movie savemovie=movieRepo.save(movie);
        return mapToDto(savemovie);
    }
    public MovieDto getMovieById(Long id){
        Movie movie=movieRepo.findById(id)
                .orElseThrow(()-> new ResourseNotFound("Movie Not Found"));
        return  mapToDto(movie);
    }
    public List<MovieDto> getAllMovies(){
        List<Movie> movies=movieRepo.findAll();
        return movies.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
    public List<MovieDto> searchMovies(String title){
        List<Movie> movies=movieRepo.findByTitle(title);
        return  movies.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
    public MovieDto updateMovie(Long id,MovieDto movieDto){
        Movie movie=movieRepo.findById(id)
                .orElseThrow(()-> new ResourseNotFound("Movie Not Found "));
       // movie.setId(movieDto.getId());
        movie.setDescription(movieDto.getDescription());
        movie.setLanguage(movieDto.getLanguage());
        movie.setTitle(movieDto.getTitle());
        movie.setPosterUrl(movieDto.getPosterUrl());
        movie.setReleaseDate(movieDto.getReleaseDate());
        movie.setDurationMins(movieDto.getDurationMins());
        Movie updated=movieRepo.save(movie);
        return mapToDto(updated);
    }
    public void delete(Long id){
        Movie movie=movieRepo.findById(id)
                .orElseThrow(()-> new ResourseNotFound("Movie Not Found with id"+id));
        movieRepo.delete(movie);
        System.out.println(movie.getTitle()+ "deleted ");
    }
    public List<MovieDto> getMoviesByLanguage(String language){
        List<Movie> movies=movieRepo.findByLanguage(language);
        return  movies.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
    public Movie mapToEntity(MovieDto movieDto){
        Movie movie=new Movie();
        movie.setId(movieDto.getId());
        movie.setDescription(movieDto.getDescription());
        movie.setLanguage(movieDto.getLanguage());
        movie.setTitle(movieDto.getTitle());
        movie.setPosterUrl(movieDto.getPosterUrl());
        movie.setReleaseDate(movieDto.getReleaseDate());
        movie.setDurationMins(movieDto.getDurationMins());
        return  movie;
    }
    public MovieDto mapToDto(Movie movie){
        MovieDto movieDto=new MovieDto();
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
