package com.example.task.service;

import com.example.task.Task;
import com.example.task.TaskPriority;
import com.example.task.TaskStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@Service
public class TaskService {
    private final HashMap<Long, Task> taskHashMap = new HashMap<>(Map.of(
            1L, new Task(
                    1L,
                    12L,
                    50L,
                    TaskStatus.CREATED,
                    LocalDateTime.now(),
                    LocalDate.now().plusDays(5),
                    TaskPriority.LOW
            ),
            2L, new Task(
                    2L,
                    15L,
                    58L,
                    TaskStatus.CREATED,
                    LocalDateTime.now(),
                    LocalDate.now().plusDays(5),
                    TaskPriority.MEDIUM
            ),
            3L, new Task(
                    3L,
                    8L,
                    34L,
                    TaskStatus.CREATED,
                    LocalDateTime.now(),
                    LocalDate.now().plusDays(5),
                    TaskPriority.LOW
            ),
            4L, new Task(
                    4L,
                    31L,
                    52L,
                    TaskStatus.CREATED,
                    LocalDateTime.now(),
                    LocalDate.now().plusDays(5),
                    TaskPriority.HIGH
            )
    ));

    public Task getTaskById(Long id) {
        if (!taskHashMap.containsKey(id)) {
            throw new NoSuchElementException("Not found task by id = " + id);
        }
        return taskHashMap.get(id);
    }

    public List<Task> getAllTasks() {
        return taskHashMap.values().stream().toList();
    }
}
