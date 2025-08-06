package com.example.workforcemgmt.controller;

import com.example.workforcemgmt.dto.*;
import com.example.workforcemgmt.model.*;
import com.example.workforcemgmt.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import com.example.workforcemgmt.dto.UpdateTaskRequest;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
@RequestMapping("/tasks")
public class TaskController {
    private final TaskService service;

    // Create Staff
    @PostMapping("/staff")
    public Staff createStaff(@RequestParam String name) {
        return service.addStaff(name);
    }

    // Get all Staff
    @GetMapping("/staff")
    public List<Staff> allStaff() {
        return service.allStaff();
    }

    // Create Task
    @PostMapping("")
    public TaskDto createTask(@RequestBody CreateTaskRequest req) {
        Task t = service.createTask(
                req.getTitle(), req.getStaffId(), req.getPriority(), req.getStartDate(), req.getDueDate());
        return mapToDto(t);
    }

    // Reassign Task
    @PostMapping("/{taskId}/reassign")
    public TaskDto reassignTask(@PathVariable Long taskId,
            @RequestParam Long newStaffId,
            @RequestParam(defaultValue = "true") boolean assignByRef) {
        Task t = service.reassignTask(taskId, newStaffId, assignByRef);
        return mapToDto(t);
    }

    // Complete Task
    @PutMapping("/{taskId}/complete")
    public void completeTask(@PathVariable Long taskId) {
        service.completeTask(taskId);
    }

    // Change Task Priority
    @PatchMapping("/{taskId}/priority")
    public void changePriority(@PathVariable Long taskId,
            @RequestBody ChangePriorityRequest req,
            @RequestParam Long actorStaffId) {
        service.changeTaskPriority(taskId, req.getPriority(), actorStaffId);
    }

    // Add Comment
    @PostMapping("/{taskId}/comments")
    public void addComment(@PathVariable Long taskId,
            @RequestBody AddCommentRequest req) {
        service.addComment(taskId, req.getStaffId(), req.getText());
    }

    // Fetch Tasks for Staff with date range and smart view
    @GetMapping("/staff/{staffId}")
    public List<TaskDto> fetchTasksForStaff(
            @PathVariable Long staffId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "false") boolean smart) {
        return service.getTasksOfStaff(staffId, from, to, smart).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    // Fetch Tasks by Priority
    @GetMapping("/priority/{priority}")
    public List<TaskDto> fetchByPriority(@PathVariable Priority priority) {
        return service.getTasksByPriority(priority).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    // Fetch Full Details for Single Task
    @GetMapping("/{taskId}")
    public TaskDto fetchSingleTask(@PathVariable Long taskId) {
        Task task = service.getTask(taskId);
        if (task == null)
            throw new RuntimeException("Task not found");
        return mapToDtoWithDetails(task);
    }

    // Cancel (Delete) a Task
    @DeleteMapping("/{taskId}")
    public void deleteTask(@PathVariable Long taskId) {
        service.cancelTask(taskId);
    }

    // Update a Task
    @PutMapping("/{taskId}")
    public TaskDto updateTask(@PathVariable Long taskId, @RequestBody UpdateTaskRequest req) {
        Task updated = service.updateTask(taskId, req);
        return mapToDto(updated); // your manual mapping method
    }

    // Fetch All Tasks
    @GetMapping("")
    public List<TaskDto> fetchAllTasks() {
        return service.getAllTasks().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    // ** New Feature: Fetch Comments of a Single Task **
    @GetMapping("/{taskId}/comments")
    public List<CommentDto> fetchComments(@PathVariable Long taskId) {
        Task task = service.getTask(taskId);
        if (task == null)
            throw new RuntimeException("Task not found");
        return task.getComments().stream()
                .map(c -> {
                    CommentDto cd = new CommentDto();
                    cd.setId(c.getId());
                    cd.setStaffId(c.getStaffId());
                    cd.setText(c.getText());
                    cd.setTimestamp(c.getTimestamp());
                    return cd;
                }).collect(Collectors.toList());
    }

    // ** New Feature: Fetch Activity History of a Single Task **
    @GetMapping("/{taskId}/activity")
    public List<ActivityDto> fetchActivity(@PathVariable Long taskId) {
        Task task = service.getTask(taskId);
        if (task == null)
            throw new RuntimeException("Task not found");
        return task.getActivityHistory().stream()
                .map(a -> {
                    ActivityDto ad = new ActivityDto();
                    ad.setAction(a.getAction());
                    ad.setTimestamp(a.getTimestamp());
                    return ad;
                }).collect(Collectors.toList());
    }

    // Mapping helper methods

    private TaskDto mapToDto(Task task) {
        TaskDto dto = new TaskDto();
        dto.setId(task.getId());
        dto.setTitle(task.getTitle());
        dto.setStaffId(task.getStaffId());
        dto.setStatus(task.getStatus());
        dto.setPriority(task.getPriority());
        dto.setStartDate(task.getStartDate());
        dto.setDueDate(task.getDueDate());
        dto.setComments(Collections.emptyList());
        dto.setActivityHistory(Collections.emptyList());
        return dto;
    }

    private TaskDto mapToDtoWithDetails(Task task) {
        TaskDto dto = mapToDto(task);

        List<CommentDto> commentDtos = task.getComments().stream()
                .sorted((c1, c2) -> c1.getTimestamp().compareTo(c2.getTimestamp()))
                .map(c -> {
                    CommentDto cd = new CommentDto();
                    cd.setId(c.getId());
                    cd.setStaffId(c.getStaffId());
                    cd.setText(c.getText());
                    cd.setTimestamp(c.getTimestamp());
                    return cd;
                }).collect(Collectors.toList());

        List<ActivityDto> activityDtos = task.getActivityHistory().stream()
                .sorted((a1, a2) -> a1.getTimestamp().compareTo(a2.getTimestamp()))
                .map(a -> {
                    ActivityDto ad = new ActivityDto();
                    ad.setAction(a.getAction());
                    ad.setTimestamp(a.getTimestamp());
                    return ad;
                }).collect(Collectors.toList());

        dto.setComments(commentDtos);
        dto.setActivityHistory(activityDtos);
        return dto;
    }
}
