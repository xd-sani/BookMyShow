package com.cfs.BookMyShow.repositry;

import com.cfs.BookMyShow.model.ShowSeat;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ShowSeatRepositry extends JpaRepository<ShowSeat,Long> {
   List<ShowSeat> findByShowId(Long showId);
   List<ShowSeat> findByShowIdAndStatus(Long showId,String status);
   List<ShowSeat> findByBookingId(Long bookingId);

   @Lock(LockModeType.PESSIMISTIC_WRITE)
   @Query("SELECT ss FROM ShowSeat ss WHERE ss.id IN :seatIds AND ss.show.id = :showId")
   List<ShowSeat> findAllByIdInAndShowIdForUpdate(@Param("seatIds") List<Long> seatIds,
                                                  @Param("showId") Long showId);
}
