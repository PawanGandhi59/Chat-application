package com.example.service;

import java.util.Optional;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.dto.ApiResponse;
import com.example.dto.UserDto;
import com.example.entity.UsersEntity;
import com.example.repository.UserRepository;

@Service
public class UserService {
	@Autowired
	private UserRepository userRepository;
	@Autowired
	private ModelMapper modelMapper;
	
	public UserDto save(UserDto dto) {
		UsersEntity map = modelMapper.map(dto,UsersEntity.class);
		UsersEntity save = userRepository.save(map);
		return modelMapper.map(save,UserDto.class);
		
	}
	
	public ApiResponse<UserDto> findByNumber(String number) {
		Optional<UsersEntity> byNumber = userRepository.findByNumber(number);
		if(byNumber.isEmpty()) {return new ApiResponse<UserDto>(false, "User not found", null);}
		return new ApiResponse<UserDto>(true,"Found",modelMapper.map(byNumber.get(),UserDto.class));
	}
	
	public ApiResponse<UserDto> findById(Long id){
		Optional<UsersEntity> byId = userRepository.findById(id);
		if(byId.isEmpty()) {return new ApiResponse<UserDto>(false,"User not found",null);}
		return new ApiResponse<UserDto>(true,"Found",modelMapper.map(byId.get(),UserDto.class));
		
	}
}
