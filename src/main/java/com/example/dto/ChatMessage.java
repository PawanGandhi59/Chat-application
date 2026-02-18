package com.example.dto;


import lombok.Data;

@Data
public class ChatMessage {
    private Long sender;
    private Long target;
    private String message;
}

