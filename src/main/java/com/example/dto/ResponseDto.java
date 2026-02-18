package com.example.dto;

import com.example.entity.RequestStatus;

import lombok.Data;
@Data
public class ResponseDto {
	private Long id;
	private RequestStatus status;
}
