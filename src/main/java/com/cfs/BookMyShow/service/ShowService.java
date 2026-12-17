package com.cfs.BookMyShow.service;

import com.cfs.BookMyShow.DTO.*;
import com.cfs.BookMyShow.exception.ResourseNotFound;
import com.cfs.BookMyShow.model.*;
import com.cfs.BookMyShow.repositry.MovieRepo;
import com.cfs.BookMyShow.repositry.ScreenRepo;
import com.cfs.BookMyShow.repositry.ShowRepositry;
import com.cfs.BookMyShow.repositry.ShowSeatRepositry;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ShowService {
    private final MovieRepo movieRepo;
    private final ScreenRepo screenRepo;
    private final ShowRepositry showRepositry;
    private final ShowSeatRepositry showSeatRepositry;

    public ShowService(MovieRepo movieRepo,
                       ScreenRepo screenRepo,
                       ShowRepositry showRepositry,
                       ShowSeatRepositry showSeatRepositry) {
        this.movieRepo = movieRepo;
        this.screenRepo = screenRepo;
        this.showRepositry = showRepositry;
        this.showSeatRepositry = showSeatRepositry;
    }

    @Transactional
    public ShowDto createShow(ShowDto showDto) {
        if (showDto.getStartTime() == null || showDto.getEndTime() == null
                || !showDto.getEndTime().isAfter(showDto.getStartTime())) {
            throw new IllegalArgumentException("Show end time must be after start time");
        }
        if (showDto.getMovie() == null || showDto.getMovie().getId() == null) {
            throw new IllegalArgumentException("Movie ID is required");
        }
        if (showDto.getScreen() == null || showDto.getScreen().getId() == null) {
            throw new IllegalArgumentException("Screen ID is required");
        }

        Movie movie = movieRepo.findById(showDto.getMovie().getId())
                .orElseThrow(() -> new ResourseNotFound("Movie Not Found"));
        Screen screen = screenRepo.findById(showDto.getScreen().getId())
                .orElseThrow(() -> new ResourseNotFound("Screen Not Found"));

        List<Show> overlappingShows = showRepositry.findOverlappingShows(
                screen.getId(), showDto.getStartTime(), showDto.getEndTime());
        if (!overlappingShows.isEmpty()) {
            throw new IllegalStateException("Show time overlaps with an existing show on this screen");
        }

        Show show = new Show();
        show.setMovie(movie);
        show.setScreen(screen);
        show.setStartTime(showDto.getStartTime());
        show.setEndTime(showDto.getEndTime());
        Show savedShow = showRepositry.save(show);

        List<Seat> screenSeats = screen.getSeats() == null ? List.of() : screen.getSeats();
        List<ShowSeat> showSeats = screenSeats.stream()
                .map(seat -> {
                    ShowSeat showSeat = new ShowSeat();
                    showSeat.setShow(savedShow);
                    showSeat.setSeat(seat);
                    showSeat.setStatus("AVAILABLE");
                    showSeat.setPrice(seat.getBaseprice());
                    showSeat.setBooking(null);
                    return showSeat;
                }).collect(Collectors.toList());
        List<ShowSeat> savedShowSeats = showSeatRepositry.saveAll(showSeats);
        return mapToDto(savedShow, savedShowSeats);
    }

    @Transactional(readOnly = true)
    public List<ShowDto> getAllShows() {
        return showRepositry.findAll().stream()
                .map(show -> mapToDto(show, showSeatRepositry.findByShowIdAndStatus(show.getId(), "AVAILABLE")))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ShowDto getShowById(Long id) {
        Show show = showRepositry.findById(id)
                .orElseThrow(() -> new ResourseNotFound("Show Not Found"));
        List<ShowSeat> availabilities = showSeatRepositry.findByShowIdAndStatus(show.getId(), "AVAILABLE");
        return mapToDto(show, availabilities);
    }

    @Transactional(readOnly = true)
    public List<ShowDto> getShowByMovie(Long movieId) {
        return showRepositry.findByMovieId(movieId).stream()
                .map(show -> mapToDto(show, showSeatRepositry.findByShowIdAndStatus(show.getId(), "AVAILABLE")))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ShowDto> getShowByScreen(Long screenId) {
        return showRepositry.findByScreenId(screenId).stream()
                .map(show -> mapToDto(show, showSeatRepositry.findByShowIdAndStatus(show.getId(), "AVAILABLE")))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ShowDto> getShowByMovieAndCity(Long movieId, String city) {
        return showRepositry.findByMovie_IdAndScreen_Theater_City(movieId, city).stream()
                .map(show -> mapToDto(show, showSeatRepositry.findByShowIdAndStatus(show.getId(), "AVAILABLE")))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ShowDto> getShowByDateRange(LocalDateTime sTime, LocalDateTime eTime) {
        return showRepositry.findByStartTimeBetween(sTime, eTime).stream()
                .map(show -> mapToDto(show, showSeatRepositry.findByShowIdAndStatus(show.getId(), "AVAILABLE")))
                .collect(Collectors.toList());
    }

    private ShowDto mapToDto(Show show, List<ShowSeat> availableSeats) {
        ShowDto showDto = new ShowDto();
        showDto.setId(show.getId());
        showDto.setStartTime(show.getStartTime());
        showDto.setEndTime(show.getEndTime());
        showDto.setMovie(new MovieDto(
                show.getMovie().getId(),
                show.getMovie().getTitle(),
                show.getMovie().getDescription(),
                show.getMovie().getLanguage(),
                show.getMovie().getDurationMins(),
                show.getMovie().getReleaseDate(),
                show.getMovie().getPosterUrl()
        ));
        TheaterDto theaterDto = new TheaterDto(
                show.getScreen().getTheater().getId(),
                show.getScreen().getTheater().getName(),
                show.getScreen().getTheater().getAddress(),
                show.getScreen().getTheater().getTotalscreen(),
                show.getScreen().getTheater().getCity()
        );
        showDto.setScreen(new ScreenDto(
                show.getScreen().getId(),
                show.getScreen().getName(),
                show.getScreen().getTotalseats(),
                theaterDto
        ));

        List<ShowSeatsDto> seatsDtos = availableSeats.stream()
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
        showDto.setAvilableSeats(seatsDtos);
        return showDto;
    }
}
