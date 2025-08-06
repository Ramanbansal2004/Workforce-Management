package com.example.workforcemgmt.dto;

import com.example.workforcemgmt.model.Priority;
import com.example.workforcemgmt.model.Status;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class TaskDto {
    private Long id;
    private String title;
    private Long staffId;
    private Status status;
    private Priority priority;
    private LocalDate startDate;
    private LocalDate dueDate;
    private List<CommentDto> comments;
    private List<ActivityDto> activityHistory;
}
