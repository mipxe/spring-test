package com.example.task.controller;

import com.example.task.Task;
import com.example.task.service.TaskService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tasks")
public class TaskController {
    private static final Logger log = LoggerFactory.getLogger(TaskController.class);
    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Task> getTaskById(@PathVariable("id") Long id) {
        log.info("Called getTaskById: id={}", id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(taskService.getTaskById(id));
    }

    @GetMapping()
    public ResponseEntity<List<Task>> getAllTasks() {
        log.info("Called getAllTasks");
        return ResponseEntity.status(HttpStatus.OK)
                .body(taskService.getAllTasks());
    }

    @PostMapping()
    public ResponseEntity<Task> createTask(
            @RequestBody @Valid Task task
    ) {
        log.info("Called createTask: task={}", task);
        Task newTask = taskService.createTask(task);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(newTask);
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<Task> startTask(@PathVariable("id") Long id) {
        log.info("Called startTask: id={}", id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(taskService.startTask(id));
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<Task> completeTask(@PathVariable("id") Long id) {
        log.info("Called completeTask: id={}", id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(taskService.completeTask(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Task> updateTaskById(
            @PathVariable("id") Long id,
            @RequestBody @Valid Task task
    ) {
        log.info("Called updateTaskById: id={}, task={}", id, task);
        return ResponseEntity.status(HttpStatus.OK)
                .body(taskService.updateTaskById(id, task));
    }

    @PutMapping("/{id}/progress")
    public ResponseEntity<Task> progressTaskById(@PathVariable("id") Long id) {
        log.info("Called progressTaskById: id={}", id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(taskService.progressTaskById(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTaskById(@PathVariable("id") Long id) {
        log.info("Called deleteTaskById: id={}", id);
        taskService.deleteTaskById(id);
        return ResponseEntity.status(HttpStatus.OK)
                .build();
    }
}
