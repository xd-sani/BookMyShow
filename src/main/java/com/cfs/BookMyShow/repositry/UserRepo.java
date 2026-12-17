package com.cfs.BookMyShow.repositry;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cfs.BookMyShow.model.User;

public interface UserRepo extends JpaRepository<User,Long>{
    Optional<User> findById(Long id);
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
}
