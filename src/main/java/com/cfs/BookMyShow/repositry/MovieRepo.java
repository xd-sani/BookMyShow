package com.cfs.bms.repositry;

import com.cfs.bms.model.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface MovieRepo extends JpaRepository<Movie,Long> {
    List<Movie> findByLanguage(String language);
    List<Movie>findByTitle(String title);
}
