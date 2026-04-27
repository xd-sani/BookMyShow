package com.cfs.BookMyShow.service;

import com.cfs.BookMyShow.DTO.*;
import com.cfs.BookMyShow.exception.SeatUnavailableException;
import com.cfs.BookMyShow.model.*;
import com.cfs.BookMyShow.repositry.Bookingrepo;
import com.cfs.BookMyShow.repositry.ShowRepositry;
import com.cfs.BookMyShow.repositry.ShowSeatRepositry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.cfs.BookMyShow.model.User;
import com.cfs.BookMyShow.exception.ResourseNotFound;
import com.cfs.BookMyShow.repositry.UserRepo;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class BookingService {
    @Autowired
    private UserRepo userRepo;
    @Autowired
    private ShowRepositry showRepositry;
    @Autowired
    private ShowSeatRepositry showSeatRepositry;
    @Autowired
    private Bookingrepo bookingrepo;
    @Transactional
    public BookingDto createbooking(BookingReqDto bookingRequest){
        User user=userRepo.findById(bookingRequest.getUserId())
                    .orElseThrow(()->new ResourseNotFound("User Not Found"));

        Show show=showRepositry.findById(bookingRequest.getShowId())
                    .orElseThrow(()-> new ResourseNotFound("Show Not Found"));
        List<ShowSeat> selectedseats=showSeatRepositry.findAllById(bookingRequest.getSeatIds());
        for(ShowSeat showSeat : selectedseats) {
            if (!"AVAILABLE".equalsIgnoreCase(showSeat.getStatus())) {
                throw new SeatUnavailableException("SEAT" + showSeat.getSeat().getSeatNumber() + "NOT AVAILABLE");
            }
        }
            selectedseats.forEach(seat -> seat.setStatus("LOCKED"));
            Double totalamount=selectedseats.stream()
                    .mapToDouble(ShowSeat::getPrice).sum();

            Payment payment=new Payment();
            payment.setAmount(totalamount);
            payment.setPaymentTime(LocalDateTime.now());
            payment.setPaymentMethod(bookingRequest.getPaymentMethod());
            payment.setTransactionId(UUID.randomUUID().toString());
            payment.setStatus("SUCCESS");
            Booking booking=new Booking();
            booking.setUser(user);
            booking.setShow(show);
            booking.setBookingTime(LocalDateTime.now());
            booking.setStatus("SUCCESS");
            booking.setTotalamount(totalamount);
            booking.setBookingNumber(UUID.randomUUID().toString());
            booking.setPayment(payment);
            Booking savebooking=bookingrepo.save(booking);
            selectedseats.forEach(seat->{
                seat.setStatus("SUCCESS");
                seat.setBooking(savebooking);
            });
            showSeatRepositry.saveAll(selectedseats);
            return  mapToBookingDto(savebooking,selectedseats);
    }
    public BookingDto getBookingById(Long id){
        Booking booking =bookingrepo.findById(id)
                .orElseThrow(()->new ResourseNotFound("User Not Found"));
        List<ShowSeat> seat=showSeatRepositry.findAll()
                .stream().
                filter(seats-> seats.getBooking()!=null && seats.getBooking().getId().equals(booking.getId()))
                .collect(Collectors.toList());
        return mapToBookingDto(booking,seat);
    }
    public BookingDto getBookingByNumber(String bookingNumber){
        Booking booking =bookingrepo.findByBookingNumber(bookingNumber)
                .orElseThrow(()->new ResourseNotFound("User Not Found"));
        List<ShowSeat> seat=showSeatRepositry.findAll()
                .stream().
                filter(seats-> seats.getBooking()!=null && seats.getBooking().getId().equals(booking.getId()))
                .collect(Collectors.toList());
        return mapToBookingDto(booking,seat);
    }
    public List<BookingDto> getBookingByUserId(Long userId){
        List<Booking> bookings =bookingrepo.findByUserId(userId);
        return bookings.stream()
                .map(booking -> {
                    List<ShowSeat> seat = showSeatRepositry.findAll()
                            .stream()
                            .filter(seats -> seats.getBooking() != null && seats.getBooking().getId().equals(booking.getId()))
                            .collect(Collectors.toList());
                    return mapToBookingDto(booking, seat);
                }).collect(Collectors.toList());
    }
    public BookingDto cancelBooking(Long id){
        Booking booking=bookingrepo.findById(id)
                .orElseThrow(()->new ResourseNotFound("Booking Not Found"));
        booking.setStatus("CANCELLED");
        List<ShowSeat> seats=showSeatRepositry
                .findAll()
                .stream()
                .filter(seat->seat.getBooking()!=null && seat.getBooking().getId().equals(booking.getId()))
                .collect(Collectors.toList());

        seats.forEach(seat->{
            seat.setStatus("CANCELLED");
            seat.setBooking(null);
        });
        if(booking.getPayment()!=null){
            booking.getPayment().setStatus("REFUNDED");
        }
        Booking updatedbooking=bookingrepo.save(booking);
        showSeatRepositry.saveAll(seats);
        return mapToBookingDto(updatedbooking,seats);
    }
    private BookingDto mapToBookingDto(Booking booking, List<ShowSeat> seats) {

        BookingDto bookingDto = new BookingDto();
        bookingDto.setId(booking.getId());
        bookingDto.setBookingNumber(booking.getBookingNumber());
        bookingDto.setBookingTime(booking.getBookingTime());
        bookingDto.setStatus(bookingDto.getStatus());
        bookingDto.setTotalamount(booking.getTotalamount());
        UserDto userDto=new UserDto();
        userDto.setId(booking.getUser().getId());
        userDto.setName(booking.getUser().getName());
        userDto.setEmail(booking.getUser().getEmail());
        userDto.setPhoneNo(booking.getUser().getPhone_no());
        bookingDto.setUser(userDto);
        ShowDto showDto=new ShowDto();
        showDto.setId(booking.getShow().getId());
        showDto.setStartTime(booking.getShow().getStartTime());
        showDto.setEndTime(booking.getShow().getEndTime());
        MovieDto movieDto = mapToMovieDto(booking.getShow().getMovie());
        ScreenDto screenDto=new ScreenDto();
        screenDto.setId(booking.getShow().getScreen().getId());
        screenDto.setName(booking.getShow().getScreen().getName());
        screenDto.setTotalSeats(booking.getShow().getScreen().getTotalseats());
        TheaterDto theaterDto=new TheaterDto();
        theaterDto.setId(bookingDto.getShow().getScreen().getTheater().getId());
        theaterDto.setName(bookingDto.getShow().getScreen().getTheater().getName());
        theaterDto.setAddress(bookingDto.getShow().getScreen().getTheater().getAddress());
        theaterDto.setCity(bookingDto.getShow().getScreen().getTheater().getCity());
        theaterDto.setTotalScreens(bookingDto.getShow().getScreen().getTheater().getTotalScreens());

        screenDto.setTheater(theaterDto);
        showDto.setScreen(screenDto);
        bookingDto.setShow(showDto);

        List<ShowSeatsDto> seatDtos= seats.stream()
                .map (seat-> {
                    ShowSeatsDto seatDto = new ShowSeatsDto();
                    seatDto.setId(seat.getId());
                    seatDto.setStatus(seat.getStatus());
                    seatDto.setPrice(seat.getPrice());

                    SeatDto baseSeatDto = new SeatDto();
                    baseSeatDto.setId(seat.getSeat().getId());
                    baseSeatDto.setSeatNumber(seat.getSeat().getSeatNumber());
                    baseSeatDto.setSeatType(seat.getSeat().getSeatType());
                    baseSeatDto.setBasePrice(seat.getSeat().getBaseprice());
                    seatDto.setSeat(baseSeatDto);
                    return  seatDto;
                }).collect(Collectors.toList());
        bookingDto.setSeats(seatDtos);
        if(booking.getPayment()!=null){
            PaymentDto paymentDto=new PaymentDto();
            paymentDto.setAmount(booking.getPayment().getAmount());
            paymentDto.setPaymentMethod(booking.getPayment().getPaymentMethod());
            paymentDto.setPaymentTime(booking.getPayment().getPaymentTime());
            paymentDto.setStatus(booking.getPayment().getStatus());
            paymentDto.setTransactionId(booking.getPayment().getTransactionId());
            bookingDto.setPayment(paymentDto);
        }
        return  bookingDto;
    }
    private MovieDto mapToMovieDto(Movie movie) {
        MovieDto movieDto = new MovieDto();
        movieDto.setId(movie.getId());
        movieDto.setTitle(movie.getTitle());
        movieDto.setDescription(movie.getDescription());
        movieDto.setLanguage(movie.getLanguage());
        movieDto.setDurationMins(movie.getDurationMins());
        movieDto.setReleaseDate(movie.getReleaseDate());
        movieDto.setPosterUrl(movie.getPosterUrl());
        return movieDto;
    }
}
