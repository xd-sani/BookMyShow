package com.cfs.BookMyShow.service;

import com.cfs.BookMyShow.DTO.*;
import com.cfs.BookMyShow.exception.ResourseNotFound;
import com.cfs.BookMyShow.exception.SeatUnavailableException;
import com.cfs.BookMyShow.model.*;
import com.cfs.BookMyShow.repositry.Bookingrepo;
import com.cfs.BookMyShow.repositry.ShowRepositry;
import com.cfs.BookMyShow.repositry.ShowSeatRepositry;
import com.cfs.BookMyShow.repositry.UserRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class BookingService {
    private final UserRepo userRepo;
    private final ShowRepositry showRepositry;
    private final ShowSeatRepositry showSeatRepositry;
    private final Bookingrepo bookingrepo;

    public BookingService(UserRepo userRepo,
                          ShowRepositry showRepositry,
                          ShowSeatRepositry showSeatRepositry,
                          Bookingrepo bookingrepo) {
        this.userRepo = userRepo;
        this.showRepositry = showRepositry;
        this.showSeatRepositry = showSeatRepositry;
        this.bookingrepo = bookingrepo;
    }

    @Transactional
    public BookingDto createbooking(BookingReqDto bookingRequest) {
        if (bookingRequest.getSeatIds() == null || bookingRequest.getSeatIds().isEmpty()) {
            throw new IllegalArgumentException("At least one seat must be selected");
        }
        List<Long> uniqueSeatIds = bookingRequest.getSeatIds().stream().distinct().collect(Collectors.toList());
        if (uniqueSeatIds.size() != bookingRequest.getSeatIds().size()) {
            throw new IllegalArgumentException("Duplicate seat IDs in booking request");
        }

        User user = userRepo.findById(bookingRequest.getUserId())
                .orElseThrow(() -> new ResourseNotFound("User Not Found"));

        Show show = showRepositry.findById(bookingRequest.getShowId())
                .orElseThrow(() -> new ResourseNotFound("Show Not Found"));

        List<ShowSeat> selectedSeats = showSeatRepositry.findAllByIdInAndShowIdForUpdate(uniqueSeatIds, show.getId());
        if (selectedSeats.size() != uniqueSeatIds.size()) {
            throw new ResourseNotFound("One or more requested seats do not exist for this show");
        }

        for (ShowSeat showSeat : selectedSeats) {
            if (!"AVAILABLE".equalsIgnoreCase(showSeat.getStatus())) {
                throw new SeatUnavailableException("Seat " + showSeat.getSeat().getSeatNumber() + " is not available");
            }
        }

        double totalAmount = selectedSeats.stream()
                .mapToDouble(ShowSeat::getPrice)
                .sum();

        Payment payment = new Payment();
        payment.setAmount(totalAmount);
        payment.setPaymentTime(LocalDateTime.now());
        payment.setPaymentMethod(bookingRequest.getPaymentMethod());
        payment.setTransactionId(UUID.randomUUID().toString());
        payment.setStatus("SUCCESS");

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setShow(show);
        booking.setBookingTime(LocalDateTime.now());
        booking.setStatus("CONFIRMED");
        booking.setTotalamount(totalAmount);
        booking.setBookingNumber(UUID.randomUUID().toString());
        booking.setPayment(payment);

        Booking savedBooking = bookingrepo.save(booking);
        selectedSeats.forEach(seat -> {
            seat.setStatus("BOOKED");
            seat.setBooking(savedBooking);
        });
        showSeatRepositry.saveAll(selectedSeats);
        return mapToBookingDto(savedBooking, selectedSeats);
    }

    @Transactional(readOnly = true)
    public BookingDto getBookingById(Long id) {
        Booking booking = bookingrepo.findById(id)
                .orElseThrow(() -> new ResourseNotFound("Booking Not Found"));
        List<ShowSeat> seats = showSeatRepositry.findByBookingId(booking.getId());
        return mapToBookingDto(booking, seats);
    }

    @Transactional(readOnly = true)
    public BookingDto getBookingByNumber(String bookingNumber) {
        Booking booking = bookingrepo.findByBookingNumber(bookingNumber)
                .orElseThrow(() -> new ResourseNotFound("Booking Not Found"));
        List<ShowSeat> seats = showSeatRepositry.findByBookingId(booking.getId());
        return mapToBookingDto(booking, seats);
    }

    @Transactional(readOnly = true)
    public List<BookingDto> getBookingByUserId(Long userId) {
        List<Booking> bookings = bookingrepo.findByUserId(userId);
        return bookings.stream()
                .map(booking -> {
                    List<ShowSeat> seats = showSeatRepositry.findByBookingId(booking.getId());
                    return mapToBookingDto(booking, seats);
                }).collect(Collectors.toList());
    }

    @Transactional
    public BookingDto cancelBooking(Long id) {
        Booking booking = bookingrepo.findById(id)
                .orElseThrow(() -> new ResourseNotFound("Booking Not Found"));
        if ("CANCELLED".equalsIgnoreCase(booking.getStatus())) {
            throw new IllegalStateException("Booking is already cancelled");
        }
        booking.setStatus("CANCELLED");
        List<ShowSeat> seats = showSeatRepositry.findByBookingId(booking.getId());

        seats.forEach(seat -> {
            seat.setStatus("AVAILABLE");
            seat.setBooking(null);
        });
        if (booking.getPayment() != null) {
            booking.getPayment().setStatus("REFUNDED");
        }
        Booking updatedBooking = bookingrepo.save(booking);
        showSeatRepositry.saveAll(seats);
        return mapToBookingDto(updatedBooking, seats);
    }

    private BookingDto mapToBookingDto(Booking booking, List<ShowSeat> seats) {
        BookingDto bookingDto = new BookingDto();
        bookingDto.setId(booking.getId());
        bookingDto.setBookingNumber(booking.getBookingNumber());
        bookingDto.setBookingTime(booking.getBookingTime());
        bookingDto.setStatus(booking.getStatus());
        bookingDto.setTotalamount(booking.getTotalamount());

        UserDto userDto = new UserDto();
        userDto.setId(booking.getUser().getId());
        userDto.setName(booking.getUser().getName());
        userDto.setEmail(booking.getUser().getEmail());
        userDto.setPhoneNo(booking.getUser().getPhone_no());
        bookingDto.setUser(userDto);

        Show show = booking.getShow();
        ShowDto showDto = new ShowDto();
        showDto.setId(show.getId());
        showDto.setStartTime(show.getStartTime());
        showDto.setEndTime(show.getEndTime());
        showDto.setMovie(mapToMovieDto(show.getMovie()));

        Screen screen = show.getScreen();
        ScreenDto screenDto = new ScreenDto();
        screenDto.setId(screen.getId());
        screenDto.setName(screen.getName());
        screenDto.setTotalSeats(screen.getTotalseats());

        Theater theater = screen.getTheater();
        TheaterDto theaterDto = new TheaterDto();
        theaterDto.setId(theater.getId());
        theaterDto.setName(theater.getName());
        theaterDto.setAddress(theater.getAddress());
        theaterDto.setCity(theater.getCity());
        theaterDto.setTotalScreens(theater.getTotalscreen());

        screenDto.setTheater(theaterDto);
        showDto.setScreen(screenDto);
        bookingDto.setShow(showDto);
        bookingDto.setScreen(screenDto);
        bookingDto.setTheater(theaterDto);

        List<ShowSeatsDto> seatDtos = seats.stream()
                .map(seat -> {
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
                    return seatDto;
                }).collect(Collectors.toList());
        bookingDto.setSeats(seatDtos);

        if (booking.getPayment() != null) {
            PaymentDto paymentDto = new PaymentDto();
            paymentDto.setId(booking.getPayment().getId());
            paymentDto.setAmount(booking.getPayment().getAmount());
            paymentDto.setPaymentMethod(booking.getPayment().getPaymentMethod());
            paymentDto.setPaymentTime(booking.getPayment().getPaymentTime());
            paymentDto.setStatus(booking.getPayment().getStatus());
            paymentDto.setTransactionId(booking.getPayment().getTransactionId());
            bookingDto.setPayment(paymentDto);
        }
        return bookingDto;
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
