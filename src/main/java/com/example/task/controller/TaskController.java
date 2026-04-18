package com.example.task.controller;

import com.example.task.Task;
import com.example.task.service.TaskService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class TaskController {
    private static final Logger log = LoggerFactory.getLogger(TaskController.class);
    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/tasks/{id}")
    public Task getTaskById(@PathVariable("id") Long id) {
        log.info("Called getTaskById: id={}", id);
        return taskService.getTaskById(id);
    }

    @GetMapping("/tasks")
    public List<Task> getAllTasks() {
        log.info("Called getAllTasks");
        return taskService.getAllTasks();
    }
}
