package com.example.workforcemgmt.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class UpdateTaskRequest {
    private String title;
    private LocalDate startDate;
    private LocalDate dueDate;
}
