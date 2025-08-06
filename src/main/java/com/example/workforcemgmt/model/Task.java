package com.example.workforcemgmt.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Task {
    private Long id;
    private String title;
    private Long staffId;
    private Status status;
    private Priority priority;
    private LocalDate startDate;
    private LocalDate dueDate;

    private List<Comment> comments = new ArrayList<>();
    private List<Activity> activityHistory = new ArrayList<>();
}
