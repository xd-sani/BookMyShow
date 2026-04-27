package com.cfs.BookMyShow.service;

import com.cfs.BookMyShow.DTO.UserDto;
import com.cfs.BookMyShow.exception.ResourseNotFound;
import com.cfs.BookMyShow.model.User;
import com.cfs.BookMyShow.repositry.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {
    @Autowired
    private UserRepo userRepo;
    public UserDto createUser(UserDto userDto){
        User user=mapToEntity(userDto);
        User savedUser=userRepo.save(user);
        return mapToDto(savedUser);
    }
    public UserDto getUserById(Long id){
        User user=userRepo.findById(id)
                .orElseThrow(()-> new ResourseNotFound("User Not Found"));
        return mapToDto(user);
    }
    public List<UserDto> getAllUser(){
        List<User> user=userRepo.findAll();
        return user.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
    public UserDto updateUser(Long id,UserDto userDto){
        User user=userRepo.findById(id)
                        .orElseThrow(()->new ResourseNotFound("User Not Found"));
        user.setId(userDto.getId());
        user.setName(userDto.getName());
        user.setPassword(userDto.getPassword());
        user.setEmail(userDto.getEmail());
        user.setPhone_no(user.getPhone_no());
        return mapToDto(user);
    }
    public void delete(Long id){
        User user=userRepo.findById(id)
                .orElseThrow(()-> new ResourseNotFound("User Not Found"));
        userRepo.delete(user);
    }
    public User mapToEntity(UserDto userDto) {
        User user=new User();
        user.setId(userDto.getId());
        user.setName(userDto.getName());
        user.setEmail(userDto.getEmail());
        user.setPhone_no(userDto.getPhoneNo());
        user.setPassword(userDto.getPassword());
        return user;
    }
    public UserDto mapToDto(User user){
        UserDto userDto=new UserDto();
        userDto.setPhoneNo(user.getPhone_no());
        userDto.setEmail(user.getEmail());
        userDto.setId(user.getId());
        userDto.setName(user.getName());
        userDto.setPassword(user.getPassword());
        return userDto;
    }
}
