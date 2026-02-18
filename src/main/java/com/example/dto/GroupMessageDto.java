package com.example.dto;

import lombok.Data;

@Data
public class GroupMessageDto {
	private Long groupId;
	private String message;
	private Long sender;
}
