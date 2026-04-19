package com.example.task.service;

import com.example.task.*;
import jakarta.persistence.EntityNotFoundException;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class TaskService {
    private final TaskRepository taskRepository;
    private static final Logger log = LoggerFactory.getLogger(TaskService.class);

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public Task getTaskById(Long id) {
        TaskEntity task = taskRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Not found task by id = " + id));
        return convertToTask(task);
    }

    public List<Task> getAllTasks() {
        return taskRepository.findAll().stream()
                .map(this::convertToTask)
                .toList();
    }

    public Task createTask(Task task) {
        if (task.status() != null) {
            throw new IllegalArgumentException("Status should be empty");
        }
        TaskEntity taskEntity = new TaskEntity(
                null,
                task.creatorId(),
                task.assignedUserId(),
                TaskStatus.CREATED,
                LocalDateTime.now(),
                task.deadlineDate(),
                task.doneDateTime(),
                task.priority()
        );
        taskRepository.save(taskEntity);
        return convertToTask(taskEntity);
    }

    public Task updateTaskById(Long id, Task task) {
        TaskEntity updateTask = taskRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Not found task by id = " + id));
        if (updateTask.getStatus() == TaskStatus.DONE) {
            throw new IllegalStateException("Cannot modify task: status=" + updateTask.getStatus());
        }
        TaskEntity newTask = new TaskEntity(
                id,
                task.creatorId(),
                task.assignedUserId(),
                task.status(),
                task.createDateTime(),
                task.deadlineDate(),
                task.doneDateTime(),
                task.priority()
        );
        TaskEntity savedTask = taskRepository.save(newTask);
        return convertToTask(savedTask);
    }

    public void deleteTaskById(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new EntityNotFoundException("Not found task by id = " + id);
        }
        taskRepository.deleteById(id);
        log.info("Successfully deleted task: id={}", id);
    }

    public Task progressTaskById(Long id) {
        TaskEntity updateTask = taskRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Not found task by id = " + id));
        if (updateTask.getStatus() != TaskStatus.DONE) {
            throw new IllegalStateException("Cannot modify task: status=" + updateTask.getStatus());
        }
        updateTask.setStatus(TaskStatus.IN_PROGRESS);
        taskRepository.save(updateTask);
        return convertToTask(updateTask);
    }

    public Task startTask(Long id) {
        TaskEntity updateTask = taskRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Not found task by id = " + id));
        if (updateTask.getAssignedUserId() == null) {
            throw new IllegalArgumentException("GetAssignedUserId is null: id=" + id);
        }
        if (updateTask.getStatus() == TaskStatus.DONE) {
            throw new IllegalStateException("Cannot modify task: status=" + updateTask.getStatus());
        }
        log.info("assigned_user_id = {}", updateTask.getAssignedUserId());
        List<TaskEntity> taskEntityList = taskRepository.findAll();
        long count = 0L;
        for (TaskEntity taskEntity : taskEntityList) {
            if (Objects.equals(taskEntity.getId(), updateTask.getId())) {
                continue;
            }
            if (taskEntity.getStatus() != TaskStatus.IN_PROGRESS) {
                continue;
            }
            if (Objects.equals(taskEntity.getAssignedUserId(), updateTask.getAssignedUserId())) {
                count++;
            }
        }
        log.info("count of tasks = {}", count);
        if (count >= 4) {
            throw new IllegalStateException("Cannot start task: task limit has been reached by id = "
                    + updateTask.getAssignedUserId());
        }
        updateTask.setStatus(TaskStatus.IN_PROGRESS);
        taskRepository.save(updateTask);
        return convertToTask(updateTask);
    }

    public Task completeTask(Long id) {
        TaskEntity taskEntity = taskRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Not found task by id = " + id));
        if (taskEntity.getAssignedUserId() == null) {
            throw new IllegalArgumentException("GetAssignedUserId is null: id=" + id);
        }
        taskEntity.setDoneDateTime(LocalDateTime.now());
        taskEntity.setStatus(TaskStatus.DONE);
        taskRepository.save(taskEntity);
        return convertToTask(taskEntity);
    }

    private Task convertToTask(TaskEntity task) {
        return new Task(
                task.getId(),
                task.getCreatorId(),
                task.getAssignedUserId(),
                task.getStatus(),
                task.getCreateDateTime(),
                task.getDeadlineDate(),
                task.getDoneDateTime(),
                task.getPriority()
        );
    }
}
