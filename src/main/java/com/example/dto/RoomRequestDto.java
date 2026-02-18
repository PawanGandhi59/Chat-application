package com.example.dto;

import java.util.Set;

import lombok.Data;

@Data
public class RoomRequestDto {
	private Long id;
	private String name;
	private Long created_by;
	private Set<Long> users;
}
