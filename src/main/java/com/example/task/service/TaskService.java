package com.example.task.service;

import com.example.task.Task;
import com.example.task.TaskPriority;
import com.example.task.TaskStatus;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class TaskService {
    private final Map<Long, Task> taskMap;
    private AtomicLong idCounter;

    public TaskService() {
        this.taskMap = new HashMap<>();
        this.idCounter = new AtomicLong();
    }

    public Task getTaskById(Long id) {
        if (!taskMap.containsKey(id)) {
            throw new NoSuchElementException("Not found task by id = " + id);
        }
        return taskMap.get(id);
    }

    public List<Task> getAllTasks() {
        return taskMap.values().stream().toList();
    }

    public Task createTask(Task task) {
        if (task.id() != null) {
            throw new IllegalArgumentException("Id should be empty");
        }
        if (task.status() != null) {
            throw new IllegalArgumentException("Status should be empty");
        }
        Task newTask = new Task(
                idCounter.incrementAndGet(),
                task.creatorId(),
                task.assignedUserId(),
                TaskStatus.CREATED,
                task.createDateTime(),
                task.deadlineDate(),
                task.priority()
        );
        taskMap.put(newTask.id(), newTask);
        return newTask;
    }

    public Task updateTaskById(Long id, Task task) {
        if (!taskMap.containsKey(id)) {
            throw new NoSuchElementException("Not found task by id = " + id);
        }
        if (taskMap.get(id).status() == TaskStatus.DONE) {
            throw new IllegalStateException("Cannot modify task: status=" + taskMap.get(id).status());
        }
        Task updateTask = new Task(
                id,
                task.creatorId(),
                task.assignedUserId(),
                task.status(),
                task.createDateTime(),
                task.deadlineDate(),
                task.priority()
        );
        taskMap.put(id, updateTask);
        return updateTask;
    }

    public void deleteTaskById(Long id) {
        if (!taskMap.containsKey(id)) {
            throw new NoSuchElementException("Not found task by id = " + id);
        }
        taskMap.remove(id);
    }

    public Task progressTaskById(Long id) {
        if (!taskMap.containsKey(id)) {
            throw new NoSuchElementException("Not found task by id = " + id);
        }
        Task task = taskMap.get(id);
        if (task.status() != TaskStatus.DONE) {
            throw new IllegalStateException("Cannot modify task: status=" + task.status());
        }
        Task updateTask = new Task(
                id,
                task.creatorId(),
                task.assignedUserId(),
                TaskStatus.IN_PROGRESS,
                task.createDateTime(),
                task.deadlineDate(),
                task.priority()
        );
        taskMap.put(id, updateTask);
        return updateTask;
    }
}
