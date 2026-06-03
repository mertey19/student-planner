package com.ohmmycode.deadlinemanager.repository;

import com.ohmmycode.deadlinemanager.exception.RepositoryException;
import com.ohmmycode.deadlinemanager.model.Deadline;
import com.ohmmycode.deadlinemanager.model.DeadlineCategory;
import com.ohmmycode.deadlinemanager.model.DeadlinePriority;
import com.ohmmycode.deadlinemanager.model.DeadlineStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DeadlineRepository {

    private final DatabaseManager databaseManager;

    public DeadlineRepository(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    public Deadline save(Deadline deadline) {
        if (deadline.getId() == null) {
            return insert(deadline);
        }
        return update(deadline);
    }

    private Deadline insert(Deadline deadline) {
        String sql = """
                INSERT INTO deadlines (title, description, due_date, due_time, category, priority, status,
                    course_name, tags, attachment_path, reminder_days, notes, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        LocalDateTime now = LocalDateTime.now();
        deadline.setCreatedAt(now);
        deadline.setUpdatedAt(now);

        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, new String[]{"id"})) {
            bindDeadline(ps, deadline);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    deadline.setId(keys.getLong(1));
                }
            }
            if (deadline.getId() == null) {
                try (PreparedStatement idQuery = conn.prepareStatement("SELECT last_insert_rowid()");
                     ResultSet rs = idQuery.executeQuery()) {
                    if (rs.next()) {
                        deadline.setId(rs.getLong(1));
                    }
                }
            }
            return deadline;
        } catch (SQLException e) {
            throw new RepositoryException("Failed to insert deadline", e);
        }
    }

    private Deadline update(Deadline deadline) {
        String sql = """
                UPDATE deadlines SET title=?, description=?, due_date=?, due_time=?, category=?, priority=?,
                    status=?, course_name=?, tags=?, attachment_path=?, reminder_days=?, notes=?, updated_at=?
                WHERE id=?
                """;
        deadline.setUpdatedAt(LocalDateTime.now());

        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, deadline.getTitle());
            ps.setString(2, deadline.getDescription());
            ps.setString(3, deadline.getDueDate().toString());
            ps.setString(4, deadline.getDueTime() != null ? deadline.getDueTime().toString() : null);
            ps.setString(5, deadline.getCategory().name());
            ps.setString(6, deadline.getPriority().name());
            ps.setString(7, deadline.getStatus().name());
            ps.setString(8, deadline.getCourseName());
            ps.setString(9, deadline.getTags());
            ps.setString(10, deadline.getAttachmentPath());
            ps.setInt(11, deadline.getReminderDays());
            ps.setString(12, deadline.getNotes());
            ps.setString(13, deadline.getUpdatedAt().toString());
            ps.setLong(14, deadline.getId());
            ps.executeUpdate();
            return deadline;
        } catch (SQLException e) {
            throw new RepositoryException("Failed to update deadline", e);
        }
    }

    private void bindDeadline(PreparedStatement ps, Deadline deadline) throws SQLException {
        ps.setString(1, deadline.getTitle());
        ps.setString(2, deadline.getDescription());
        ps.setString(3, deadline.getDueDate().toString());
        ps.setString(4, deadline.getDueTime() != null ? deadline.getDueTime().toString() : null);
        ps.setString(5, deadline.getCategory().name());
        ps.setString(6, deadline.getPriority().name());
        ps.setString(7, deadline.getStatus().name());
        ps.setString(8, deadline.getCourseName());
        ps.setString(9, deadline.getTags());
        ps.setString(10, deadline.getAttachmentPath());
        ps.setInt(11, deadline.getReminderDays());
        ps.setString(12, deadline.getNotes());
        ps.setString(13, deadline.getCreatedAt().toString());
        ps.setString(14, deadline.getUpdatedAt().toString());
    }

    public Optional<Deadline> findById(long id) {
        String sql = "SELECT * FROM deadlines WHERE id = ?";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RepositoryException("Failed to find deadline by id", e);
        }
    }

    public List<Deadline> findAll() {
        String sql = "SELECT * FROM deadlines ORDER BY due_date ASC, title ASC";
        return queryList(sql);
    }

    public List<Deadline> findByDateRange(LocalDate start, LocalDate end) {
        String sql = "SELECT * FROM deadlines WHERE due_date >= ? AND due_date <= ? ORDER BY due_date ASC";
        List<Deadline> results = new ArrayList<>();
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, start.toString());
            ps.setString(2, end.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRow(rs));
                }
            }
            return results;
        } catch (SQLException e) {
            throw new RepositoryException("Failed to find deadlines by date range", e);
        }
    }

    public List<Deadline> findByStatus(DeadlineStatus status) {
        String sql = "SELECT * FROM deadlines WHERE status = ? ORDER BY due_date ASC";
        List<Deadline> results = new ArrayList<>();
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRow(rs));
                }
            }
            return results;
        } catch (SQLException e) {
            throw new RepositoryException("Failed to find deadlines by status", e);
        }
    }

    public void deleteById(long id) {
        String sql = "DELETE FROM deadlines WHERE id = ?";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Failed to delete deadline", e);
        }
    }

    public int countAll() {
        String sql = "SELECT COUNT(*) FROM deadlines";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } catch (SQLException e) {
            throw new RepositoryException("Failed to count deadlines", e);
        }
    }

    private List<Deadline> queryList(String sql) {
        List<Deadline> results = new ArrayList<>();
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                results.add(mapRow(rs));
            }
            return results;
        } catch (SQLException e) {
            throw new RepositoryException("Failed to query deadlines", e);
        }
    }

    private Deadline mapRow(ResultSet rs) throws SQLException {
        Deadline deadline = new Deadline();
        deadline.setId(rs.getLong("id"));
        deadline.setTitle(rs.getString("title"));
        deadline.setDescription(rs.getString("description"));

        String dueDate = rs.getString("due_date");
        if (dueDate != null) {
            deadline.setDueDate(LocalDate.parse(dueDate));
        }

        String dueTime = rs.getString("due_time");
        if (dueTime != null && !dueTime.isBlank()) {
            deadline.setDueTime(LocalTime.parse(dueTime));
        }

        deadline.setCategory(DeadlineCategory.fromString(rs.getString("category")));
        deadline.setPriority(DeadlinePriority.fromString(rs.getString("priority")));
        deadline.setStatus(DeadlineStatus.fromString(rs.getString("status")));
        deadline.setCourseName(rs.getString("course_name"));
        deadline.setTags(rs.getString("tags"));
        deadline.setAttachmentPath(rs.getString("attachment_path"));
        deadline.setReminderDays(rs.getInt("reminder_days"));
        deadline.setNotes(rs.getString("notes"));

        String createdAt = rs.getString("created_at");
        if (createdAt != null) {
            deadline.setCreatedAt(LocalDateTime.parse(createdAt));
        }
        String updatedAt = rs.getString("updated_at");
        if (updatedAt != null) {
            deadline.setUpdatedAt(LocalDateTime.parse(updatedAt));
        }

        return deadline;
    }
}
