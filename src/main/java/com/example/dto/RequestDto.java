package com.example.dto;

import com.example.entity.RequestStatus;

import lombok.Data;
@Data
public class RequestDto {
	private Long id;
	private Long sender;
	private Long receiver;
	private RequestStatus status;
}
