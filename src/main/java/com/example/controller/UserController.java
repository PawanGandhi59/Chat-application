package com.example.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.dto.ApiResponse;
import com.example.dto.UserDto;
import com.example.repository.UserRepository;
import com.example.service.UserService;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserRepository userRepository;
	@Autowired
	private UserService userService;

    UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
	
	@PostMapping("/create")
	public ResponseEntity<UserDto> save(@RequestBody UserDto dto ){
		UserDto save = userService.save(dto);
		return ResponseEntity.status(HttpStatus.CREATED).body(save);
	}
	
	@GetMapping("/number/{number}")
	public ResponseEntity<ApiResponse<UserDto>> findByNumber(@PathVariable String number){
		ApiResponse<UserDto> response = userService.findByNumber(number);
		if(!response.isSuccess()) {return ResponseEntity.badRequest().body(response);}
		return ResponseEntity.ok(response);
	}
	
	@GetMapping("/id/{id}")
	public ResponseEntity<ApiResponse<UserDto>> findById(@PathVariable Long id){
		ApiResponse<UserDto> response = userService.findById(id);
		if(!response.isSuccess()) {return ResponseEntity.badRequest().body(response);}
		return ResponseEntity.ok(response);
		
	}
}
