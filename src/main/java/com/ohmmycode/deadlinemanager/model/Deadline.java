package com.ohmmycode.deadlinemanager.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Objects;

public class Deadline {

    private Long id;
    private String title;
    private String description;
    private LocalDate dueDate;
    private LocalTime dueTime;
    private DeadlineCategory category;
    private DeadlinePriority priority;
    private DeadlineStatus status;
    private String courseName;
    private String tags;
    private String attachmentPath;
    private int reminderDays;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Deadline() {
        this.category = DeadlineCategory.OTHER;
        this.priority = DeadlinePriority.MEDIUM;
        this.status = DeadlineStatus.NOT_STARTED;
        this.reminderDays = 3;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public LocalTime getDueTime() {
        return dueTime;
    }

    public void setDueTime(LocalTime dueTime) {
        this.dueTime = dueTime;
    }

    public DeadlineCategory getCategory() {
        return category;
    }

    public void setCategory(DeadlineCategory category) {
        this.category = category;
    }

    public DeadlinePriority getPriority() {
        return priority;
    }

    public void setPriority(DeadlinePriority priority) {
        this.priority = priority;
    }

    public DeadlineStatus getStatus() {
        return status;
    }

    public void setStatus(DeadlineStatus status) {
        this.status = status;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public String getAttachmentPath() {
        return attachmentPath;
    }

    public void setAttachmentPath(String attachmentPath) {
        this.attachmentPath = attachmentPath;
    }

    public int getReminderDays() {
        return reminderDays;
    }

    public void setReminderDays(int reminderDays) {
        this.reminderDays = reminderDays;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Deadline deadline = (Deadline) o;
        return Objects.equals(id, deadline.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Deadline{id=" + id + ", title='" + title + "', dueDate=" + dueDate + "}";
    }
}
