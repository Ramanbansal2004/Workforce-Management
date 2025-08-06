package com.example.workforcemgmt.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CommentDto {
    private Long id;
    private Long staffId;
    private String text;
    private LocalDateTime timestamp;
}
