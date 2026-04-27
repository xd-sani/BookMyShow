package com.cfs.BookMyShow.service;

import com.cfs.BookMyShow.DTO.TheaterDto;
import com.cfs.BookMyShow.exception.ResourseNotFound;
import com.cfs.BookMyShow.model.Theater;
import com.cfs.BookMyShow.repositry.TheaterRepositry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TheaterService {
    @Autowired
    private TheaterRepositry theaterRepositry;

    public TheaterDto createTheater(TheaterDto theaterDto){
        Theater theater=mapToEntity(theaterDto);
        Theater savedTheater= theaterRepositry.save(theater);
        return mapToDto(savedTheater);
    }

    public TheaterDto mapToDto(Theater theater) {
        TheaterDto theaterDto=new TheaterDto();
        theaterDto.setAddress(theater.getAddress());
        theaterDto.setId(theater.getId());
        theaterDto.setName(theater.getName());
        theaterDto.setCity(theater.getCity());
        theaterDto.setTotalScreens(theater.getTotalscreen());
        return  theaterDto;
    }
    public TheaterDto getTheaterById(Long id){
        Theater theater=theaterRepositry.findById(id)
                .orElseThrow(()-> new ResourseNotFound("Theater Not Found"));
        return  mapToDto(theater);
    }
    public List<TheaterDto> getAllTheaters(){
        List<Theater> theaters=theaterRepositry.findAll();
        return theaters.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
    public TheaterDto updateTheater(Long id,TheaterDto theaterdto){
        Theater theater=theaterRepositry.findById(id)
                .orElseThrow(()->new ResourseNotFound("Theater Not Found"));
        theater.setTotalscreen(theaterdto.getTotalScreens());
        theater.setId(theaterdto.getId());
        theater.setName(theaterdto.getName());
        theater.setCity(theaterdto.getCity());
        theater.setAddress(theaterdto.getAddress());
        return  mapToDto(theater);
    }
    public void delete(Long id){
        Theater theater=theaterRepositry.findById(id)
                .orElseThrow(()->new ResourseNotFound("Theater Not Found"));
        theaterRepositry.delete(theater);
    }
    public List<TheaterDto> getAllTheatersByCity(String city){
        List<Theater> theaters=theaterRepositry.findByCity(city);
        return theaters.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public Theater mapToEntity(TheaterDto theaterDto) {
        Theater theater=new Theater();
        theater.setId(theaterDto.getId());
        theater.setName(theaterDto.getName());
        theater.setAddress(theaterDto.getAddress());
        theater.setCity(theaterDto.getCity());
        theater.setTotalscreen(theaterDto.getTotalScreens());
        return  theater;
    }
}
