package com.cfs.BookMyShow.repositry;
import com.cfs.BookMyShow.model.Theater;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TheaterRepositry extends JpaRepository<Theater,Long> {
   List<Theater> findByCity(String city);
}
