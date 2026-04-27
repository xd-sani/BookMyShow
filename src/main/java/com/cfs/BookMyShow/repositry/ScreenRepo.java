package com.cfs.BookMyShow.repositry;

import com.cfs.BookMyShow.model.Screen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ScreenRepo extends JpaRepository<Screen,Long> {
   List<Screen> findByTheaterId(Long theaterId);
}
