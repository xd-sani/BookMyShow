package com.cfs.BookMyShow.repositry;

import com.cfs.BookMyShow.model.ShowSeat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ShowSeatRepositry extends JpaRepository<ShowSeat,Long> {
   List<ShowSeat> findByShowId(Long movieId);
   List<ShowSeat> findByShowIdAndStatus(Long showId,String status);

}
