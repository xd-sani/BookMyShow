package com.cfs.BookMyShow.controller;

import com.cfs.BookMyShow.DTO.TheaterDto;
import com.cfs.BookMyShow.Deleting.Reset;
import com.cfs.BookMyShow.service.TheaterService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/theater")
public class TheaterController {
    @Autowired
    private TheaterService theaterService;
    @Autowired
    private Reset reset;
    @PostMapping
    public ResponseEntity<TheaterDto> createTheater(@Valid @RequestBody TheaterDto theaterDto){
        return new ResponseEntity<>(theaterService.createTheater(theaterDto), HttpStatus.CREATED);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleted(@PathVariable Long id){
        theaterService.delete(id);
        reset.resetIds("theater");
        return ResponseEntity.ok("Delete SucessFully");
    }
}
