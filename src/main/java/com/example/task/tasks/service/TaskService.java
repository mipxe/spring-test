package com.example.task.tasks.service;

import com.example.task.tasks.*;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class TaskService {
    private final TaskRepository taskRepository;
    private static final Logger log = LoggerFactory.getLogger(TaskService.class);
    private final TaskMapper mapper;

    public TaskService(TaskRepository taskRepository, TaskMapper mapper) {
        this.taskRepository = taskRepository;
        this.mapper = mapper;
    }

    public Task getTaskById(Long id) {
        TaskEntity task = taskRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Not found task by id = " + id));
        return mapper.toDomain(task);
    }

    public List<Task> searchAllByFilter(TaskSearchFilter filter) {
        int pageSize = filter.pageSize() != null ? filter.pageSize() : 10;
        int pageNum = filter.pageNum() != null ? filter.pageNum() : 0;
        Pageable pageable = Pageable.ofSize(pageSize).withPage(pageNum);
        List<TaskEntity> taskEntityList = taskRepository.searchAllByFilter(
                filter.creatorId(),
                filter.assignedUserId(),
                filter.status(),
                filter.priority(),
                pageable
        );
        return taskEntityList.stream()
                .map(mapper::toDomain)
                .toList();
    }

    public Task createTask(Task task) {
        if (task.status() != null) {
            throw new IllegalArgumentException("Status should be empty");
        }
        TaskEntity taskEntity = mapper.toEntity(task);
        taskEntity.setStatus(TaskStatus.CREATED);
        taskEntity.setCreateDateTime(LocalDateTime.now());
        taskRepository.save(taskEntity);
        return mapper.toDomain(taskEntity);
    }

    public Task updateTaskById(Long id, Task task) {
        TaskEntity updateTask = taskRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Not found task by id = " + id));
        if (updateTask.getStatus() == TaskStatus.DONE) {
            throw new IllegalStateException("Cannot modify task: status=" + updateTask.getStatus());
        }
        TaskEntity newTask = mapper.toEntity(task);
        newTask.setId(id);
        TaskEntity savedTask = taskRepository.save(newTask);
        return mapper.toDomain(savedTask);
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
        return mapper.toDomain(updateTask);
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
        List<Long> listIds = taskRepository.findTasksByAssignedUserId(
                updateTask.getAssignedUserId(),
                TaskStatus.IN_PROGRESS
        );
        log.info("count of tasks = {}", listIds.size());
        if (listIds.size() >= 4) {
            throw new IllegalStateException("Cannot start task: task limit has been reached by id = "
                    + updateTask.getAssignedUserId());
        }
        updateTask.setStatus(TaskStatus.IN_PROGRESS);
        taskRepository.save(updateTask);
        return mapper.toDomain(updateTask);
    }

    public Task completeTask(Long id) {
        TaskEntity taskEntity = taskRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Not found task by id = " + id));
        if (taskEntity.getAssignedUserId() == null) {
            throw new IllegalArgumentException("GetAssignedUserId is null: id=" + id);
        }
        if (taskEntity.getStatus() == TaskStatus.DONE) {
            throw new IllegalStateException("Cannot modify task: status=" + taskEntity.getStatus());
        }
        taskEntity.setDoneDateTime(LocalDateTime.now());
        taskEntity.setStatus(TaskStatus.DONE);
        taskRepository.save(taskEntity);
        return mapper.toDomain(taskEntity);
    }
}
