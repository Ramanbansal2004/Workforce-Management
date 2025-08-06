package com.example.workforcemgmt.model;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class Activity {
    private String action;
    private LocalDateTime timestamp;
}
