package com.example.workforcemgmt.service;

import com.example.workforcemgmt.model.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import com.example.workforcemgmt.dto.UpdateTaskRequest;

@Slf4j
@Service
public class TaskService {
    // In-memory "databases"
    private final Map<Long, Task> tasks = new HashMap<>();
    private final Map<Long, Staff> staffById = new HashMap<>();

    private final AtomicLong taskIdGen = new AtomicLong(1);
    private final AtomicLong commentIdGen = new AtomicLong(1);

    // --- Staff management ---
    public Staff addStaff(String name) {
        Long id = (long) (staffById.size() + 1);
        Staff s = new Staff(id, name);
        staffById.put(id, s);
        return s;
    }

    public Staff getStaff(Long id) {
        return staffById.get(id);
    }

    public List<Staff> allStaff() {
        return new ArrayList<>(staffById.values());
    }

    // --- Task management ---
    public Task createTask(String title, Long staffId, Priority priority, LocalDate startDate, LocalDate dueDate) {
        Long id = taskIdGen.getAndIncrement();
        Task t = new Task(id, title, staffId, Status.ACTIVE, priority, startDate, dueDate, new ArrayList<>(),
                new ArrayList<>());
        t.getActivityHistory().add(new Activity("Task created by staffId " + staffId, LocalDateTime.now()));
        tasks.put(id, t);
        return t;
    }

    public Task getTask(Long id) {
        return tasks.get(id);
    }

    public List<Task> getTasksOfStaff(Long staffId, LocalDate from, LocalDate to, boolean smartDailyView) {
        return tasks.values().stream()
                .filter(task -> !task.getStatus().equals(Status.CANCELLED) &&
                        ((!smartDailyView && task.getStaffId().equals(staffId) &&
                                !task.getStartDate().isBefore(from) && !task.getStartDate().isAfter(to))
                                ||
                                // Smart View: show active tasks started in range OR tasks started before that
                                // are still open
                                (smartDailyView && task.getStaffId().equals(staffId)
                                        && ((task.getStatus().equals(Status.ACTIVE)
                                                && !task.getStartDate().isBefore(from)
                                                && !task.getStartDate().isAfter(to)) ||
                                                (task.getStatus().equals(Status.ACTIVE)
                                                        && task.getStartDate().isBefore(from)
                                                        && task.getDueDate().compareTo(to) >= 0)))))
                .collect(Collectors.toList());
    }

    // Cancel (mark as CANCELLED) a task by ID
    public void cancelTask(Long taskId) {
        Task task = tasks.get(taskId);
        if (task != null && task.getStatus() != Status.CANCELLED) {
            task.setStatus(Status.CANCELLED);
            task.getActivityHistory().add(new Activity("Task cancelled", LocalDateTime.now()));
        }
    }

    // Update task details (title, startDate, dueDate)
    public Task updateTask(Long taskId, UpdateTaskRequest req) {
        Task task = tasks.get(taskId);
        if (task == null)
            throw new IllegalArgumentException("Task not found");

        if (req.getTitle() != null)
            task.setTitle(req.getTitle());
        if (req.getStartDate() != null)
            task.setStartDate(req.getStartDate());
        if (req.getDueDate() != null)
            task.setDueDate(req.getDueDate());

        task.getActivityHistory().add(new Activity("Task updated", LocalDateTime.now()));
        return task;
    }

    // Get all tasks
    public List<Task> getAllTasks() {
        return new ArrayList<>(tasks.values());
    }

    public List<Task> getTasksByPriority(Priority p) {
        return tasks.values().stream().filter(
                t -> t.getPriority() == p && t.getStatus() != Status.CANCELLED).collect(Collectors.toList());
    }

    public Task reassignTask(Long taskId, Long newStaffId, boolean assignByRef) {
        Task original = getTask(taskId);
        if (original == null)
            throw new IllegalArgumentException("Task not found");
        Task copy = new Task(
                taskIdGen.getAndIncrement(), // new id
                original.getTitle(),
                newStaffId,
                original.getStatus(),
                original.getPriority(),
                original.getStartDate(),
                original.getDueDate(),
                new ArrayList<>(original.getComments()),
                new ArrayList<>(original.getActivityHistory()));
        copy.getActivityHistory()
                .add(new Activity("Task reassigned to staffId " + newStaffId, LocalDateTime.now()));
        tasks.put(copy.getId(), copy);
        return copy;
        // if (!assignByRef) {
        // // Just copy to new staff, keep both tasks active
        // Task copy = new Task(
        // taskIdGen.getAndIncrement(), // new id
        // original.getTitle(),
        // newStaffId,
        // original.getStatus(),
        // original.getPriority(),
        // original.getStartDate(),
        // original.getDueDate(),
        // new ArrayList<>(original.getComments()),
        // new ArrayList<>(original.getActivityHistory()));
        // copy.getActivityHistory()
        // .add(new Activity("Task reassigned to staffId " + newStaffId,
        // LocalDateTime.now()));
        // tasks.put(copy.getId(), copy);
        // return copy;
        // } else {
        // // Cancel old task, create new active task with same details assigned to
        // // newStaffId
        // original.setStatus(Status.CANCELLED);
        // original.getActivityHistory().add(
        // new Activity("Task cancelled due to reassignment to staffId " + newStaffId,
        // LocalDateTime.now()));
        // Task newTask = new Task(
        // taskIdGen.getAndIncrement(),
        // original.getTitle(),
        // newStaffId,
        // Status.ACTIVE,
        // original.getPriority(),
        // original.getStartDate(),
        // original.getDueDate(),
        // new ArrayList<>(),
        // new ArrayList<>(List.of(new Activity(
        // "Task created (reassigned) from taskId " + taskId + " to staffId " +
        // newStaffId,
        // LocalDateTime.now()))));
        // tasks.put(newTask.getId(), newTask);
        // return newTask;
        // }
    }

    public void completeTask(Long taskId) {
        Task t = getTask(taskId);
        if (t != null && t.getStatus() != Status.CANCELLED) {
            t.setStatus(Status.COMPLETED);
            t.getActivityHistory().add(new Activity("Task marked as COMPLETED", LocalDateTime.now()));
        }
    }

    public void changeTaskPriority(Long taskId, Priority newPriority, Long actorStaffId) {
        Task t = getTask(taskId);
        if (t != null && t.getStatus() != Status.CANCELLED) {
            t.setPriority(newPriority);
            t.getActivityHistory().add(new Activity(
                    "Priority changed to " + newPriority + " by staffId " + actorStaffId, LocalDateTime.now()));
        }
    }

    public void addComment(Long taskId, Long staffId, String text) {
        Task t = getTask(taskId);
        if (t != null && t.getStatus() != Status.CANCELLED) {
            Long commentId = commentIdGen.getAndIncrement();
            Comment c = new Comment(commentId, staffId, text, LocalDateTime.now());
            t.getComments().add(c);
            t.getActivityHistory().add(new Activity("Comment added by staffId " + staffId, LocalDateTime.now()));
        }
    }
}
