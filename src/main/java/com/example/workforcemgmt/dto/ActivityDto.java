package com.example.workforcemgmt.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ActivityDto {
    private String action;
    private LocalDateTime timestamp;
}
