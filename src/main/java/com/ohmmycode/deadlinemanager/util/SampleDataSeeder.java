package com.ohmmycode.deadlinemanager.util;

import com.ohmmycode.deadlinemanager.model.Deadline;
import com.ohmmycode.deadlinemanager.model.DeadlineCategory;
import com.ohmmycode.deadlinemanager.model.DeadlinePriority;
import com.ohmmycode.deadlinemanager.model.DeadlineStatus;
import com.ohmmycode.deadlinemanager.repository.DeadlineRepository;
import com.ohmmycode.deadlinemanager.service.ActivityLogService;
import com.ohmmycode.deadlinemanager.service.DeadlineService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Seeds realistic demo deadlines for first-run and manual "Load sample data" in Settings.
 * Uses relative dates so overdue / due-soon / upcoming buckets stay meaningful over time.
 */
public class SampleDataSeeder {

    private static final Logger logger = LoggerFactory.getLogger(SampleDataSeeder.class);

    private final DeadlineRepository deadlineRepository;
    private final DeadlineService deadlineService;
    private final ActivityLogService activityLogService;

    public SampleDataSeeder(DeadlineRepository deadlineRepository,
                            DeadlineService deadlineService,
                            ActivityLogService activityLogService) {
        this.deadlineRepository = deadlineRepository;
        this.deadlineService = deadlineService;
        this.activityLogService = activityLogService;
    }

    /** Seeds only when the database has no deadlines. Returns number of records inserted. */
    public int seedIfEmpty() {
        if (deadlineRepository.countAll() > 0) {
            logger.debug("Skipping sample seed — database already has {} deadline(s)", deadlineRepository.countAll());
            return 0;
        }
        return seedSampleData();
    }

    /** Always inserts sample deadlines. Does not delete existing user data. */
    public int seedSampleData() {
        LocalDate today = LocalDate.now();
        List<Deadline> samples = buildSampleDeadlines(today);

        for (Deadline deadline : samples) {
            deadlineService.create(deadline);
        }

        activityLogService.logSettingsChange("Loaded sample dataset (" + samples.size() + " deadlines)");
        logger.info("Seeded {} sample deadline(s)", samples.size());
        return samples.size();
    }

    public boolean isDatabaseEmpty() {
        return deadlineRepository.countAll() == 0;
    }

    static List<Deadline> buildSampleDeadlines(LocalDate today) {
        List<Deadline> deadlines = new ArrayList<>();

        deadlines.add(sample(
                "CS301 Final Exam",
                "Comprehensive final covering algorithms, trees, graphs, and dynamic programming.",
                today.minusDays(14), LocalTime.of(10, 0),
                DeadlineCategory.EXAM, DeadlinePriority.CRITICAL, DeadlineStatus.MISSED,
                "CS301 Data Structures", "exam,final", 7,
                "Estimated workload: 25 hours. Review lectures 8–12 and past midterms.",
                "Missed — resit scheduled with department advisor."
        ));

        deadlines.add(sample(
                "Linear Algebra Problem Set 6",
                "Eigenvalues, eigenvectors, and diagonalization exercises.",
                today.minusDays(10), LocalTime.of(23, 59),
                DeadlineCategory.ASSIGNMENT, DeadlinePriority.HIGH, DeadlineStatus.MISSED,
                "MATH220 Linear Algebra", "homework", 3,
                "Estimated workload: 4 hours.",
                "Submitted late; waiting for partial credit decision."
        ));

        deadlines.add(sample(
                "Organic Chemistry Lab Report",
                "Write-up for esterification experiment including NMR analysis.",
                today.minusDays(7), null,
                DeadlineCategory.LAB, DeadlinePriority.HIGH, DeadlineStatus.MISSED,
                "CHEM210 Organic Chemistry", "lab,report", 2,
                "Estimated workload: 5 hours.",
                null
        ));

        deadlines.add(sample(
                "Capstone Milestone 1 — Proposal",
                "Submit project proposal with timeline, risk analysis, and team roles.",
                today.minusDays(3), LocalTime.of(17, 0),
                DeadlineCategory.PROJECT, DeadlinePriority.CRITICAL, DeadlineStatus.IN_PROGRESS,
                "CS499 Capstone", "capstone,milestone", 5,
                "Estimated workload: 8 hours. Draft 80% complete.",
                "Advisor feedback: expand literature review section."
        ));

        deadlines.add(sample(
                "Physics II Midterm Retake",
                "Electromagnetism and optics — departmental retake session.",
                today, LocalTime.of(14, 30),
                DeadlineCategory.EXAM, DeadlinePriority.HIGH, DeadlineStatus.IN_PROGRESS,
                "PHYS202 Physics II", "exam,retake", 3,
                "Estimated workload: 12 hours prep.",
                "Bring student ID and calculator."
        ));

        deadlines.add(sample(
                "English Essay — First Draft",
                "1200-word argumentative essay on climate policy.",
                today, LocalTime.of(23, 59),
                DeadlineCategory.ASSIGNMENT, DeadlinePriority.MEDIUM, DeadlineStatus.NOT_STARTED,
                "ENG105 Academic Writing", "essay,draft", 2,
                "Estimated workload: 6 hours.",
                "Outline approved; start writing body paragraphs."
        ));

        deadlines.add(sample(
                "Web Dev Sprint Review",
                "Demo React frontend and REST API integration to the team.",
                today.plusDays(1), LocalTime.of(11, 0),
                DeadlineCategory.PROJECT, DeadlinePriority.HIGH, DeadlineStatus.IN_PROGRESS,
                "CS350 Web Development", "sprint,agile", 1,
                "Estimated workload: 3 hours polish + demo prep.",
                "Fix login redirect bug before review."
        ));

        deadlines.add(sample(
                "Operating Systems Shell Lab",
                "Implement basic shell with piping and background jobs.",
                today.plusDays(2), LocalTime.of(23, 59),
                DeadlineCategory.LAB, DeadlinePriority.MEDIUM, DeadlineStatus.NOT_STARTED,
                "CS310 Operating Systems", "lab,shell", 2,
                "Estimated workload: 10 hours.",
                "Starter code cloned; read fork/exec chapter first."
        ));

        deadlines.add(sample(
                "Summer Internship Application",
                "Apply to software engineering intern program at TechCorp.",
                today.plusDays(3), LocalTime.of(17, 0),
                DeadlineCategory.INTERNSHIP, DeadlinePriority.CRITICAL, DeadlineStatus.IN_PROGRESS,
                "Career Services", "internship,career", 5,
                "Estimated workload: 4 hours (CV + cover letter + portfolio).",
                "Referral from alumni network — mention Prof. Yilmaz."
        ));

        deadlines.add(sample(
                "Merit Scholarship Essay",
                "500-word essay on academic goals and community involvement.",
                today.plusDays(5), null,
                DeadlineCategory.SCHOLARSHIP, DeadlinePriority.HIGH, DeadlineStatus.NOT_STARTED,
                "Financial Aid Office", "scholarship", 7,
                "Estimated workload: 3 hours.",
                "Include volunteer tutoring hours at local library."
        ));

        deadlines.add(sample(
                "Database Systems Quiz",
                "Online quiz on normalization, SQL joins, and indexing.",
                today.plusDays(7), LocalTime.of(20, 0),
                DeadlineCategory.EXAM, DeadlinePriority.MEDIUM, DeadlineStatus.NOT_STARTED,
                "CS340 Database Systems", "quiz,online", 2,
                "Estimated workload: 4 hours review.",
                null
        ));

        deadlines.add(sample(
                "Statistics Homework 9",
                "Hypothesis testing and confidence intervals.",
                today.plusDays(10), LocalTime.of(23, 59),
                DeadlineCategory.ASSIGNMENT, DeadlinePriority.LOW, DeadlineStatus.COMPLETED,
                "STAT201 Statistics", "homework", 3,
                "Estimated workload: 3 hours.",
                "Submitted via LMS — score 92/100."
        ));

        deadlines.add(sample(
                "Mobile App Beta Release",
                "Ship beta build to TestFlight / internal testers.",
                today.plusDays(14), LocalTime.of(18, 0),
                DeadlineCategory.PROJECT, DeadlinePriority.HIGH, DeadlineStatus.IN_PROGRESS,
                "CS350 Web Development", "mobile,beta", 4,
                "Estimated workload: 15 hours.",
                "Crash on offline mode — priority fix."
        ));

        deadlines.add(sample(
                "Club Hackathon Registration",
                "Register team of 4 for campus hackathon weekend.",
                today.plusDays(12), null,
                DeadlineCategory.PERSONAL, DeadlinePriority.LOW, DeadlineStatus.NOT_STARTED,
                "Computer Science Club", "hackathon,club", 5,
                "Estimated workload: 1 hour.",
                "Need one more backend developer."
        ));

        deadlines.add(sample(
                "Library Book Return",
                "Return reserved textbooks before fine accrual.",
                today.plusDays(18), LocalTime.of(20, 0),
                DeadlineCategory.OTHER, DeadlinePriority.LOW, DeadlineStatus.NOT_STARTED,
                "University Library", "library", 1,
                "Estimated workload: 0.5 hours.",
                null
        ));

        deadlines.add(sample(
                "Digital Logic Circuit Design",
                "Design and simulate 4-bit ALU in Logisim.",
                today.plusDays(21), LocalTime.of(23, 59),
                DeadlineCategory.LAB, DeadlinePriority.MEDIUM, DeadlineStatus.NOT_STARTED,
                "EE210 Digital Logic", "lab,circuit", 3,
                "Estimated workload: 8 hours.",
                "Partner: Ayşe — split simulation and report."
        ));

        deadlines.add(sample(
                "Internship Interview — DataFlow Inc.",
                "Technical interview (system design + coding).",
                today.plusDays(25), LocalTime.of(10, 0),
                DeadlineCategory.INTERNSHIP, DeadlinePriority.CRITICAL, DeadlineStatus.NOT_STARTED,
                "Career Services", "interview,internship", 7,
                "Estimated workload: 6 hours prep.",
                "Review past system design notes; mock interview with roommate."
        ));

        deadlines.add(sample(
                "National Scholarship Renewal",
                "Submit renewal form and transcript for continuing award.",
                today.plusDays(28), LocalTime.of(17, 0),
                DeadlineCategory.SCHOLARSHIP, DeadlinePriority.HIGH, DeadlineStatus.NOT_STARTED,
                "Financial Aid Office", "scholarship,renewal", 14,
                "Estimated workload: 2 hours.",
                "GPA threshold: 3.20 — currently 3.45."
        ));

        deadlines.add(sample(
                "History Reading Summary",
                "Summarize chapters 4–6 of assigned textbook.",
                today.minusDays(5), null,
                DeadlineCategory.ASSIGNMENT, DeadlinePriority.MEDIUM, DeadlineStatus.COMPLETED,
                "HIST150 Modern History", "reading", 2,
                "Estimated workload: 2 hours.",
                "Completed ahead of schedule."
        ));

        deadlines.add(sample(
                "Personal Budget Review",
                "Monthly review of student expenses and savings goals.",
                today.plusDays(2), LocalTime.of(21, 0),
                DeadlineCategory.PERSONAL, DeadlinePriority.LOW, DeadlineStatus.IN_PROGRESS,
                "Personal", "finance,planning", 1,
                "Estimated workload: 1 hour.",
                "Track internship stipend allocation."
        ));

        return deadlines;
    }

    private static Deadline sample(String title, String description, LocalDate dueDate, LocalTime dueTime,
                                   DeadlineCategory category, DeadlinePriority priority, DeadlineStatus status,
                                   String course, String tags, int reminderDays, String notes, String extraNotes) {
        Deadline deadline = new Deadline();
        deadline.setTitle(title);
        deadline.setDescription(description);
        deadline.setDueDate(dueDate);
        deadline.setDueTime(dueTime);
        deadline.setCategory(category);
        deadline.setPriority(priority);
        deadline.setStatus(status);
        deadline.setCourseName(course);
        deadline.setTags(tags);
        deadline.setReminderDays(reminderDays);
        String combinedNotes = notes;
        if (extraNotes != null && !extraNotes.isBlank()) {
            combinedNotes = notes == null || notes.isBlank() ? extraNotes : notes + " " + extraNotes;
        }
        deadline.setNotes(combinedNotes);
        return deadline;
    }
}
