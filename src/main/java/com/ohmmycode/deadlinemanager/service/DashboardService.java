package com.ohmmycode.deadlinemanager.service;

import com.ohmmycode.deadlinemanager.model.DashboardStats;
import com.ohmmycode.deadlinemanager.model.Deadline;
import com.ohmmycode.deadlinemanager.model.DeadlineComputedState;
import com.ohmmycode.deadlinemanager.model.DeadlineStatus;
import com.ohmmycode.deadlinemanager.repository.DeadlineRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class DashboardService {

    private final DeadlineRepository deadlineRepository;
    private final DeadlineStatusService statusService;
    private final SettingsService settingsService;

    public DashboardService(DeadlineRepository deadlineRepository,
                            DeadlineStatusService statusService,
                            SettingsService settingsService) {
        this.deadlineRepository = deadlineRepository;
        this.statusService = statusService;
        this.settingsService = settingsService;
    }

    public DashboardStats computeStats(LocalDate today) {
        List<Deadline> all = deadlineRepository.findAll();
        int dueSoonDays = settingsService.getDueSoonDays();

        DashboardStats stats = new DashboardStats();
        stats.setTotalDeadlines(all.size());

        List<Deadline> overdue = new ArrayList<>();
        List<Deadline> dueToday = new ArrayList<>();
        List<Deadline> dueSoon = new ArrayList<>();
        List<Deadline> upcoming = new ArrayList<>();

        int completed = 0;
        int inProgress = 0;
        int notStarted = 0;

        for (Deadline deadline : all) {
            DeadlineComputedState state = statusService.computeState(deadline, today, dueSoonDays);
            switch (state) {
                case COMPLETED -> completed++;
                case OVERDUE -> overdue.add(deadline);
                case DUE_TODAY -> dueToday.add(deadline);
                case DUE_SOON -> dueSoon.add(deadline);
                case UPCOMING -> upcoming.add(deadline);
            }

            if (deadline.getStatus() == DeadlineStatus.IN_PROGRESS) {
                inProgress++;
            } else if (deadline.getStatus() == DeadlineStatus.NOT_STARTED) {
                notStarted++;
            }
        }

        stats.setCompletedCount(completed);
        stats.setOverdueCount(overdue.size());
        stats.setDueTodayCount(dueToday.size());
        stats.setDueSoonCount(dueSoon.size());
        stats.setUpcomingCount(upcoming.size());
        stats.setInProgressCount(inProgress);
        stats.setNotStartedCount(notStarted);

        stats.setOverdueDeadlines(sortByDueDate(overdue));
        stats.setDueTodayDeadlines(sortByDueDate(dueToday));
        stats.setDueSoonDeadlines(sortByDueDate(dueSoon));
        stats.setUpcomingDeadlines(sortByDueDate(upcoming));

        List<Deadline> recent = new ArrayList<>(all);
        recent.sort(Comparator.comparing(Deadline::getUpdatedAt, Comparator.nullsLast(Comparator.reverseOrder())));
        stats.setRecentDeadlines(recent.stream().limit(5).toList());

        return stats;
    }

    public List<Deadline> getDueSoonDeadlines(LocalDate today) {
        int dueSoonDays = settingsService.getDueSoonDays();
        return deadlineRepository.findAll().stream()
                .filter(d -> statusService.computeState(d, today, dueSoonDays) == DeadlineComputedState.DUE_SOON)
                .sorted(Comparator.comparing(Deadline::getDueDate))
                .toList();
    }

    public List<Deadline> getOverdueDeadlines(LocalDate today) {
        int dueSoonDays = settingsService.getDueSoonDays();
        return deadlineRepository.findAll().stream()
                .filter(d -> statusService.computeState(d, today, dueSoonDays) == DeadlineComputedState.OVERDUE)
                .sorted(Comparator.comparing(Deadline::getDueDate))
                .toList();
    }

    private List<Deadline> sortByDueDate(List<Deadline> deadlines) {
        List<Deadline> sorted = new ArrayList<>(deadlines);
        sorted.sort(Comparator.comparing(Deadline::getDueDate, Comparator.nullsLast(Comparator.naturalOrder())));
        return sorted;
    }
}
