package com.example.task.controller;

import com.example.task.Task;
import com.example.task.service.TaskService;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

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
        try {
            return ResponseEntity.status(HttpStatus.OK)
                    .body(taskService.getTaskById(id));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .build();
        }
    }

    @GetMapping()
    public ResponseEntity<List<Task>> getAllTasks() {
        log.info("Called getAllTasks");
        return ResponseEntity.status(HttpStatus.OK)
                .body(taskService.getAllTasks());
    }

    @PostMapping()
    public ResponseEntity<Task> createTask(
            @RequestBody Task task
    ) {
        log.info("Called createTask: task={}", task);
        Task newTask = taskService.createTask(task);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(newTask);
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<Task> startTask(@PathVariable("id") Long id) {
        log.info("Called startTask: id={}", id);
        try {
            return ResponseEntity.status(HttpStatus.OK)
                    .body(taskService.startTask(id));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Task> updateTaskById(
            @PathVariable("id") Long id,
            @RequestBody Task task
    ) {
        log.info("Called updateTaskById: id={}, task={}", id, task);
        try {
            return ResponseEntity.status(HttpStatus.OK)
                    .body(taskService.updateTaskById(id, task));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .build();
        }
    }

    @PutMapping("/{id}/progress")
    public ResponseEntity<Task> progressTaskById(@PathVariable("id") Long id) {
        log.info("Called progressTaskById: id={}", id);
        try {
            return ResponseEntity.status(HttpStatus.OK)
                    .body(taskService.progressTaskById(id));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTaskById(@PathVariable("id") Long id) {
        log.info("Called deleteTaskById: id={}", id);
        try {
            taskService.deleteTaskById(id);
            return ResponseEntity.status(HttpStatus.OK)
                    .build();
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .build();
        }
    }
}
