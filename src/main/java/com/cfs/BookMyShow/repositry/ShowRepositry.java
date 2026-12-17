package com.cfs.BookMyShow.repositry;

import com.cfs.BookMyShow.model.Show;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ShowRepositry extends JpaRepository<Show,Long> {
   List<Show> findByMovieId(Long movieId);
   List<Show> findByScreenId(Long screenId);
   List<Show> findByStartTimeBetween(LocalDateTime start,LocalDateTime end);
   List<Show> findByMovie_IdAndScreen_Theater_City(Long movieId, String city);

   @Query("SELECT s FROM Show s WHERE s.screen.id = :screenId AND s.startTime < :endTime AND s.endTime > :startTime")
   List<Show> findOverlappingShows(@Param("screenId") Long screenId,
                                   @Param("startTime") LocalDateTime startTime,
                                   @Param("endTime") LocalDateTime endTime);
}
