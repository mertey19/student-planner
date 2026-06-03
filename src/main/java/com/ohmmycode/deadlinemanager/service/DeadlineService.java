package com.ohmmycode.deadlinemanager.service;

import com.ohmmycode.deadlinemanager.exception.ValidationException;
import com.ohmmycode.deadlinemanager.model.Deadline;
import com.ohmmycode.deadlinemanager.model.DeadlineStatus;
import com.ohmmycode.deadlinemanager.repository.DeadlineRepository;
import com.ohmmycode.deadlinemanager.util.I18n;
import com.ohmmycode.deadlinemanager.util.ValidationUtils;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

public class DeadlineService {

    private final DeadlineRepository deadlineRepository;
    private final ActivityLogService activityLogService;
    private final SettingsService settingsService;

    public DeadlineService(DeadlineRepository deadlineRepository,
                           ActivityLogService activityLogService,
                           SettingsService settingsService) {
        this.deadlineRepository = deadlineRepository;
        this.activityLogService = activityLogService;
        this.settingsService = settingsService;
    }

    public Deadline create(Deadline deadline) {
        ValidationUtils.validateDeadline(deadline);
        if (deadline.getReminderDays() <= 0) {
            deadline.setReminderDays(settingsService.getSettings().getDefaultReminderDays());
        }
        Deadline saved = deadlineRepository.save(deadline);
        activityLogService.logCreate("Deadline", saved.getId(), "Created deadline: " + saved.getTitle());
        return saved;
    }

    public Deadline update(Deadline deadline) {
        if (deadline.getId() == null) {
            throw new ValidationException(I18n.t("validation.cannotUpdateNoId"));
        }
        ValidationUtils.validateDeadline(deadline);
        Deadline saved = deadlineRepository.save(deadline);
        activityLogService.logUpdate("Deadline", saved.getId(), "Updated deadline: " + saved.getTitle());
        return saved;
    }

    public void delete(long id) {
        Optional<Deadline> existing = deadlineRepository.findById(id);
        if (existing.isEmpty()) {
            throw new ValidationException(I18n.t("validation.notFound"));
        }
        deadlineRepository.deleteById(id);
        activityLogService.logDelete("Deadline", id, "Deleted deadline: " + existing.get().getTitle());
    }

    public Optional<Deadline> findById(long id) {
        return deadlineRepository.findById(id);
    }

    public List<Deadline> findAll() {
        return deadlineRepository.findAll();
    }

    public List<Deadline> findAll(boolean includeCompleted) {
        return findAll().stream()
                .filter(d -> includeCompleted || d.getStatus() != DeadlineStatus.COMPLETED)
                .collect(Collectors.toList());
    }

    public List<Deadline> search(String query, boolean includeCompleted) {
        String normalized = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        return findAll(includeCompleted).stream()
                .filter(d -> matchesSearch(d, normalized))
                .collect(Collectors.toList());
    }

    public List<Deadline> filterByCategory(String category, boolean includeCompleted) {
        return findAll(includeCompleted).stream()
                .filter(d -> category == null || category.isBlank()
                        || d.getCategory().name().equalsIgnoreCase(category)
                        || d.getCategory().getDisplayName().equalsIgnoreCase(category))
                .collect(Collectors.toList());
    }

    public List<Deadline> filterByStatus(DeadlineStatus status, boolean includeCompleted) {
        return findAll(includeCompleted).stream()
                .filter(d -> status == null || d.getStatus() == status)
                .collect(Collectors.toList());
    }

    public List<Deadline> findByDateRange(LocalDate start, LocalDate end) {
        return deadlineRepository.findByDateRange(start, end);
    }

    public List<Deadline> sortByDueDate(List<Deadline> deadlines, boolean ascending) {
        Comparator<Deadline> comparator = Comparator.comparing(Deadline::getDueDate,
                Comparator.nullsLast(Comparator.naturalOrder()));
        if (!ascending) {
            comparator = comparator.reversed();
        }
        return deadlines.stream().sorted(comparator).collect(Collectors.toList());
    }

    public Deadline markCompleted(long id) {
        Deadline deadline = deadlineRepository.findById(id)
                .orElseThrow(() -> new ValidationException(I18n.t("validation.notFound")));
        deadline.setStatus(DeadlineStatus.COMPLETED);
        return update(deadline);
    }

    private boolean matchesSearch(Deadline deadline, String query) {
        if (query.isEmpty()) {
            return true;
        }
        return contains(deadline.getTitle(), query)
                || contains(deadline.getDescription(), query)
                || contains(deadline.getCourseName(), query)
                || contains(deadline.getTags(), query)
                || contains(deadline.getNotes(), query);
    }

    private boolean contains(String value, String query) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(query);
    }
}
