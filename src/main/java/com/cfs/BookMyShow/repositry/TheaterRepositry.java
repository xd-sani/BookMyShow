package com.cfs.bms.repositry;
import com.cfs.bms.model.Theater;
import com.cfs.bms.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TheaterRepositry extends JpaRepository<Theater,Long> {
   List<Theater> findByCity(String city);
}
