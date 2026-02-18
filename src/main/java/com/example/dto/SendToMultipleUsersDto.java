package com.example.dto;

import java.util.Set;

import lombok.Data;
@Data
public class SendToMultipleUsersDto {
	private Long sender;
	private String message;
	private Set<Long> users;
}
