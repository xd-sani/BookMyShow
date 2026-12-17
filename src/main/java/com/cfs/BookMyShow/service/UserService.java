package com.cfs.BookMyShow.service;

import com.cfs.BookMyShow.DTO.UserDto;
import com.cfs.BookMyShow.exception.ResourseNotFound;
import com.cfs.BookMyShow.model.User;
import com.cfs.BookMyShow.repositry.UserRepo;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {
    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepo userRepo, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserDto createUser(UserDto userDto) {
        if (userDto.getPassword() == null || userDto.getPassword().isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }
        if (userRepo.existsByEmail(userDto.getEmail())) {
            throw new IllegalStateException("Email is already registered");
        }
        User user = mapToEntity(userDto);
        user.setPassword(passwordEncoder.encode(userDto.getPassword()));
        User savedUser = userRepo.save(user);
        return mapToDto(savedUser);
    }

    @Transactional(readOnly = true)
    public UserDto getUserById(Long id) {
        User user = userRepo.findById(id)
                .orElseThrow(() -> new ResourseNotFound("User Not Found"));
        return mapToDto(user);
    }

    @Transactional(readOnly = true)
    public List<UserDto> getAllUser() {
        return userRepo.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public UserDto updateUser(Long id, UserDto userDto) {
        User user = userRepo.findById(id)
                .orElseThrow(() -> new ResourseNotFound("User Not Found"));
        user.setName(userDto.getName());
        user.setEmail(userDto.getEmail());
        user.setPhone_no(userDto.getPhoneNo());
        if (userDto.getPassword() != null && !userDto.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(userDto.getPassword()));
        }
        User savedUser = userRepo.save(user);
        return mapToDto(savedUser);
    }

    @Transactional
    public void delete(Long id) {
        User user = userRepo.findById(id)
                .orElseThrow(() -> new ResourseNotFound("User Not Found"));
        userRepo.delete(user);
    }

    public User mapToEntity(UserDto userDto) {
        User user = new User();
        user.setName(userDto.getName());
        user.setEmail(userDto.getEmail());
        user.setPhone_no(userDto.getPhoneNo());
        return user;
    }

    public UserDto mapToDto(User user) {
        UserDto userDto = new UserDto();
        userDto.setPhoneNo(user.getPhone_no());
        userDto.setEmail(user.getEmail());
        userDto.setId(user.getId());
        userDto.setName(user.getName());
        return userDto;
    }
}
