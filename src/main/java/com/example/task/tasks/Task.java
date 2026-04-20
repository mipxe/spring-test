package com.example.task.tasks;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record Task (
        @Null
        Long id,
        @NotNull
        Long creatorId,
        Long assignedUserId,
        TaskStatus status,
        LocalDateTime createDateTime,
        @NotNull
        @Future
        LocalDate deadlineDate,
        LocalDateTime doneDateTime,
        @NotNull
        TaskPriority priority
) {}