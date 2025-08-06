package com.example.workforcemgmt.model;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class Comment {
    private Long id;
    private Long staffId;
    private String text;
    private LocalDateTime timestamp;
}
