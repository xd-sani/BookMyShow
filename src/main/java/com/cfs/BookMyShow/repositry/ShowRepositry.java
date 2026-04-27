package com.cfs.bms.repositry;

import com.cfs.bms.model.Payment;
import com.cfs.bms.model.Screen;
import com.cfs.bms.model.Show;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ShowRepositry extends JpaRepository<Show,Long> {
   List<Show> findByMovieId(Long movieId);
   List<Screen> findByScreenId(Long screenId);
   List<Show> findByStartTimeBetween(LocalDateTime start,LocalDateTime end);
   List<Show> findByMovie_IdAndScreen_Theater_city(Long movieId,String city);
   List<Show> findByMovie_IdAndScreen_Theater_City(Long moiveId, String city);
}
