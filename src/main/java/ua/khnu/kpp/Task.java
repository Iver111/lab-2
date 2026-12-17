package ua.khnu.kpp;

import java.time.LocalDate;

public final class Task {
    private final long id;
    private final String title;
    private final Project project;
    private final LocalDate createdAt;
    private final LocalDate deadline;
    private final CompletionPolicy completionPolicy;

    private Status status = Status.NEW;
    private User assignee;

    public Task(
            long id,
            String title,
            Project project,
            LocalDate createdAt,
            LocalDate deadline,
            CompletionPolicy completionPolicy
    ) {
        if (id <= 0) {
            throw new IllegalArgumentException("id must be positive");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title must not be blank");
        }
        if (project == null || createdAt == null || deadline == null
                || completionPolicy == null) {
            throw new IllegalArgumentException("task fields must not be null");
        }
        if (deadline.isBefore(createdAt)) {
            throw new IllegalArgumentException("deadline before creation");
        }

        this.id = id;
        this.title = title;
        this.project = project;
        this.createdAt = createdAt;
        this.deadline = deadline;
        this.completionPolicy = completionPolicy;
    }

    public long id() {
        return id;
    }

    public String title() {
        return title;
    }

    public Project project() {
        return project;
    }

    public LocalDate createdAt() {
        return createdAt;
    }

    public LocalDate deadline() {
        return deadline;
    }

    public CompletionPolicy completionPolicy() {
        return completionPolicy;
    }

    public Status status() {
        return status;
    }

    public User assignee() {
        return assignee;
    }
    
    public void assign(User user) {
    if (status != Status.NEW) {
        throw new IllegalStateException("task is not NEW");
    }
    if (user == null) {
        throw new IllegalArgumentException("assignee must not be null");
    }
    this.assignee = user;
}

public void start() {
    if (status != Status.NEW || assignee == null) {
        throw new IllegalStateException("task cannot be started");
    }
    status = Status.ACTIVE;
}
public void complete(
        LocalDate date,
        int units,
        int defects,
        boolean approved
) {
    if (status != Status.ACTIVE) {
        throw new IllegalStateException("task is not ACTIVE");
    }
    if (date == null || date.isBefore(createdAt) || units < 0 || defects < 0) {
        throw new IllegalArgumentException("invalid completion data");
    }
    if (!completionPolicy.allows(units, defects, approved)) {
        throw new IllegalStateException("completion policy rejected the task");
    }
    status = Status.DONE;
}
}