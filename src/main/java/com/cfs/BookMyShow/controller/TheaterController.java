package com.cfs.bms.controller;

import com.cfs.bms.DTO.MovieDto;
import com.cfs.bms.DTO.TheaterDto;
import com.cfs.bms.Deleting.Reset;
import com.cfs.bms.service.TheaterService;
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
        reset.resetIds("theaters");
        return ResponseEntity.ok("Delete SucessFully");
    }
}
