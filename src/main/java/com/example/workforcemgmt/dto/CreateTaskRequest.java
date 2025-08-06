package com.example.workforcemgmt.dto;

import com.example.workforcemgmt.model.Priority;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateTaskRequest {
    private String title;
    private Long staffId;
    private Priority priority;
    private LocalDate startDate;
    private LocalDate dueDate;
}
