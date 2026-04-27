package com.cfs.BookMyShow.service;

import com.cfs.BookMyShow.DTO.*;
import com.cfs.BookMyShow.exception.ResourseNotFound;
import com.cfs.BookMyShow.model.Movie;
import com.cfs.BookMyShow.model.Screen;
import com.cfs.BookMyShow.model.Show;
import com.cfs.BookMyShow.model.ShowSeat;
import com.cfs.BookMyShow.repositry.MovieRepo;
import com.cfs.BookMyShow.repositry.ScreenRepo;
import com.cfs.BookMyShow.repositry.ShowRepositry;
import com.cfs.BookMyShow.repositry.ShowSeatRepositry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ShowService {
    @Autowired
    private MovieRepo movieRepo;
    @Autowired
    private ScreenRepo screenRepo;
    @Autowired
    private ShowRepositry showRepositry;
    @Autowired
    private ShowSeatRepositry showSeatRepositry;
    public ShowDto createShow(ShowDto showDto) {
        Show show = new Show();
        Movie movie = movieRepo.findById(showDto.getMovie().getId())
                .orElseThrow(() -> new ResourseNotFound("Movie Not Found"));
        Screen screen = screenRepo.findById(showDto.getScreen().getId())
                .orElseThrow(() -> new ResourseNotFound("Screen Not Found"));
        show.setMovie(movie);
        show.setScreen(screen);
        show.setStartTime(showDto.getStartTime());
        show.setEndTime(showDto.getEndTime());
        Show savedshow = showRepositry.save(show);
        List<ShowSeat> availabilities = showSeatRepositry.findByShowIdAndStatus(savedshow.getId(), "AVAILABLE");
        return mapToDto(savedshow, availabilities);
    }
    public List<ShowDto> getAllShows(){
        List<Show> shows=showRepositry.findAll();
        return shows.stream()
                .map(show->{
                    List<ShowSeat> availabilities =showSeatRepositry.findByShowIdAndStatus(show.getId(),"AVAILABLE");
                            return mapToDto(show, availabilities);
                }).collect(Collectors.toList());
    }
    public ShowDto getShowById(Long id){
        Show show=showRepositry.findById(id)
                .orElseThrow(()->new ResourseNotFound("Show Not Found"));
        List<ShowSeat> availabilities =showSeatRepositry.findByShowIdAndStatus(show.getId(),"AVAILABLE");
        return  mapToDto(show, availabilities);
    }
    public ShowDto getShowByMovie(Long movieId){
        Show show=showRepositry.findById(movieId)
                .orElseThrow(()->new ResourseNotFound("Show Not Found"));
        List<ShowSeat> availabilities =showSeatRepositry.findByShowIdAndStatus(show.getId(),"AVAILABLE");
        return  mapToDto(show, availabilities);
    }
    public List<ShowDto> getShowByMovieAndCity(Long movieId,String city){
        List<Show> shows=showRepositry.findByMovie_IdAndScreen_Theater_City(movieId,city);
        return shows.stream()
                .map(show->{
                    List<ShowSeat> availabilities =showSeatRepositry.findByShowIdAndStatus(show.getId(),"AVAILABLE");
                    return mapToDto(show, availabilities);
                }).collect(Collectors.toList());
    }
    public List<ShowDto> getShowByDateRange(LocalDateTime sTime,LocalDateTime eTime){
        List<Show> shows=showRepositry.findByStartTimeBetween(sTime,eTime);
        return shows.stream()
                .map(show->{
                    List<ShowSeat> availabilities =showSeatRepositry.findByShowIdAndStatus(show.getId(),"AVAILABLE");
                    return mapToDto(show, availabilities);
                }).collect(Collectors.toList());
    }
    private ShowDto mapToDto(Show show, List<ShowSeat> availableSeats)
    {
        ShowDto showDto= new ShowDto();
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
        TheaterDto theaterDto=new TheaterDto(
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

        List<ShowSeatsDto>seatsDtos= availableSeats.stream()
                .map(seat-> {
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
        return  showDto;

    }
}
