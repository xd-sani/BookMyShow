package com.cfs.BookMyShow.service;

import com.cfs.BookMyShow.DTO.TheaterDto;
import com.cfs.BookMyShow.exception.ResourseNotFound;
import com.cfs.BookMyShow.model.Theater;
import com.cfs.BookMyShow.repositry.TheaterRepositry;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TheaterService {
    private final TheaterRepositry theaterRepositry;

    public TheaterService(TheaterRepositry theaterRepositry) {
        this.theaterRepositry = theaterRepositry;
    }

    @Transactional
    public TheaterDto createTheater(TheaterDto theaterDto) {
        Theater theater = mapToEntity(theaterDto);
        Theater savedTheater = theaterRepositry.save(theater);
        return mapToDto(savedTheater);
    }

    public TheaterDto mapToDto(Theater theater) {
        TheaterDto theaterDto = new TheaterDto();
        theaterDto.setAddress(theater.getAddress());
        theaterDto.setId(theater.getId());
        theaterDto.setName(theater.getName());
        theaterDto.setCity(theater.getCity());
        theaterDto.setTotalScreens(theater.getTotalscreen());
        return theaterDto;
    }

    @Transactional(readOnly = true)
    public TheaterDto getTheaterById(Long id) {
        Theater theater = theaterRepositry.findById(id)
                .orElseThrow(() -> new ResourseNotFound("Theater Not Found"));
        return mapToDto(theater);
    }

    @Transactional(readOnly = true)
    public List<TheaterDto> getAllTheaters() {
        return theaterRepositry.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public TheaterDto updateTheater(Long id, TheaterDto theaterdto) {
        Theater theater = theaterRepositry.findById(id)
                .orElseThrow(() -> new ResourseNotFound("Theater Not Found"));
        theater.setTotalscreen(theaterdto.getTotalScreens());
        theater.setName(theaterdto.getName());
        theater.setCity(theaterdto.getCity());
        theater.setAddress(theaterdto.getAddress());
        Theater savedTheater = theaterRepositry.save(theater);
        return mapToDto(savedTheater);
    }

    @Transactional
    public void delete(Long id) {
        Theater theater = theaterRepositry.findById(id)
                .orElseThrow(() -> new ResourseNotFound("Theater Not Found"));
        theaterRepositry.delete(theater);
    }

    @Transactional(readOnly = true)
    public List<TheaterDto> getAllTheatersByCity(String city) {
        return theaterRepositry.findByCity(city).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public Theater mapToEntity(TheaterDto theaterDto) {
        Theater theater = new Theater();
        theater.setName(theaterDto.getName());
        theater.setAddress(theaterDto.getAddress());
        theater.setCity(theaterDto.getCity());
        theater.setTotalscreen(theaterDto.getTotalScreens());
        return theater;
    }
}
