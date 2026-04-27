package com.cfs.BookMyShow.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

import java.util.Date;

@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ResourseNotFound.class)
    public ResponseEntity<?> resourseNotFoundException(ResourseNotFound ex, WebRequest request){
        ErrorResponse error = new ErrorResponse(
                new Date(),
                ex.getMessage(),
                "NOT_FOUND",
                HttpStatus.NOT_FOUND.value(),
                request.getDescription(false)
        );
        return  new ResponseEntity<>(error,HttpStatus.NOT_FOUND);
    }
    @ExceptionHandler(SeatUnavailableException.class)
    public ResponseEntity<?> seatUnavailableException(SeatUnavailableException ex, WebRequest request){
        ErrorResponse error = new ErrorResponse(
                new Date(),
                ex.getMessage(),
                "BAD_REQUEST",
                HttpStatus.BAD_REQUEST.value(),
                request.getDescription(false)
        );
        return  new ResponseEntity<>(error,HttpStatus.BAD_REQUEST);
    }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> globalExceptionhandler(Exception ex, WebRequest request){
        ErrorResponse error = new ErrorResponse(
                new Date(),
                ex.getMessage(),
                "SERVER_ERROR",
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                request.getDescription(false)
        );
        return  new ResponseEntity<>(error,HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
