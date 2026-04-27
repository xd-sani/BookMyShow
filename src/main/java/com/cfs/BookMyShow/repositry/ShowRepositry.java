package com.cfs.BookMyShow.repositry;

import com.cfs.BookMyShow.model.Screen;
import com.cfs.BookMyShow.model.Show;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ShowRepositry extends JpaRepository<Show,Long> {
   List<Show> findByMovieId(Long movieId);
   List<Screen> findByScreenId(Long screenId);
   List<Show> findByStartTimeBetween(LocalDateTime start,LocalDateTime end);
   List<Show> findByMovie_IdAndScreen_Theater_city(Long movieId,String city);
   List<Show> findByMovie_IdAndScreen_Theater_City(Long moiveId, String city);
}
