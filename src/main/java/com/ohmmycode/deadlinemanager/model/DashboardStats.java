package com.ohmmycode.deadlinemanager.model;

import java.util.ArrayList;
import java.util.List;

public class DashboardStats {

    private int totalDeadlines;
    private int completedCount;
    private int overdueCount;
    private int dueTodayCount;
    private int dueSoonCount;
    private int upcomingCount;
    private int inProgressCount;
    private int notStartedCount;
    private List<Deadline> overdueDeadlines = new ArrayList<>();
    private List<Deadline> dueTodayDeadlines = new ArrayList<>();
    private List<Deadline> dueSoonDeadlines = new ArrayList<>();
    private List<Deadline> upcomingDeadlines = new ArrayList<>();
    private List<Deadline> recentDeadlines = new ArrayList<>();

    public int getTotalDeadlines() {
        return totalDeadlines;
    }

    public void setTotalDeadlines(int totalDeadlines) {
        this.totalDeadlines = totalDeadlines;
    }

    public int getCompletedCount() {
        return completedCount;
    }

    public void setCompletedCount(int completedCount) {
        this.completedCount = completedCount;
    }

    public int getOverdueCount() {
        return overdueCount;
    }

    public void setOverdueCount(int overdueCount) {
        this.overdueCount = overdueCount;
    }

    public int getDueTodayCount() {
        return dueTodayCount;
    }

    public void setDueTodayCount(int dueTodayCount) {
        this.dueTodayCount = dueTodayCount;
    }

    public int getDueSoonCount() {
        return dueSoonCount;
    }

    public void setDueSoonCount(int dueSoonCount) {
        this.dueSoonCount = dueSoonCount;
    }

    public int getUpcomingCount() {
        return upcomingCount;
    }

    public void setUpcomingCount(int upcomingCount) {
        this.upcomingCount = upcomingCount;
    }

    public int getInProgressCount() {
        return inProgressCount;
    }

    public void setInProgressCount(int inProgressCount) {
        this.inProgressCount = inProgressCount;
    }

    public int getNotStartedCount() {
        return notStartedCount;
    }

    public void setNotStartedCount(int notStartedCount) {
        this.notStartedCount = notStartedCount;
    }

    public List<Deadline> getOverdueDeadlines() {
        return overdueDeadlines;
    }

    public void setOverdueDeadlines(List<Deadline> overdueDeadlines) {
        this.overdueDeadlines = overdueDeadlines;
    }

    public List<Deadline> getDueTodayDeadlines() {
        return dueTodayDeadlines;
    }

    public void setDueTodayDeadlines(List<Deadline> dueTodayDeadlines) {
        this.dueTodayDeadlines = dueTodayDeadlines;
    }

    public List<Deadline> getDueSoonDeadlines() {
        return dueSoonDeadlines;
    }

    public void setDueSoonDeadlines(List<Deadline> dueSoonDeadlines) {
        this.dueSoonDeadlines = dueSoonDeadlines;
    }

    public List<Deadline> getUpcomingDeadlines() {
        return upcomingDeadlines;
    }

    public void setUpcomingDeadlines(List<Deadline> upcomingDeadlines) {
        this.upcomingDeadlines = upcomingDeadlines;
    }

    public List<Deadline> getRecentDeadlines() {
        return recentDeadlines;
    }

    public void setRecentDeadlines(List<Deadline> recentDeadlines) {
        this.recentDeadlines = recentDeadlines;
    }
}
