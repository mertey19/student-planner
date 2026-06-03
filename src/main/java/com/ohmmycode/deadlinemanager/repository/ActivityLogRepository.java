package com.ohmmycode.deadlinemanager.repository;

import com.ohmmycode.deadlinemanager.exception.RepositoryException;
import com.ohmmycode.deadlinemanager.model.ActivityLog;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ActivityLogRepository {

    private final DatabaseManager databaseManager;

    public ActivityLogRepository(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    public ActivityLog save(ActivityLog log) {
        String sql = """
                INSERT INTO activity_logs (action_type, entity_type, entity_id, description, created_at)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, new String[]{"id"})) {
            LocalDateTime createdAt = log.getCreatedAt() != null ? log.getCreatedAt() : LocalDateTime.now();
            ps.setString(1, log.getActionType());
            ps.setString(2, log.getEntityType());
            if (log.getEntityId() != null) {
                ps.setLong(3, log.getEntityId());
            } else {
                ps.setNull(3, java.sql.Types.INTEGER);
            }
            ps.setString(4, log.getDescription());
            ps.setString(5, createdAt.toString());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    log.setId(keys.getLong(1));
                }
            }
            if (log.getId() == null) {
                try (PreparedStatement idQuery = conn.prepareStatement("SELECT last_insert_rowid()");
                     ResultSet rs = idQuery.executeQuery()) {
                    if (rs.next()) {
                        log.setId(rs.getLong(1));
                    }
                }
            }
            log.setCreatedAt(createdAt);
            return log;
        } catch (SQLException e) {
            throw new RepositoryException("Failed to save activity log", e);
        }
    }

    public List<ActivityLog> findAll() {
        String sql = "SELECT * FROM activity_logs ORDER BY created_at DESC";
        List<ActivityLog> logs = new ArrayList<>();
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                logs.add(mapRow(rs));
            }
            return logs;
        } catch (SQLException e) {
            throw new RepositoryException("Failed to load activity logs", e);
        }
    }

    public List<ActivityLog> findRecent(int limit) {
        String sql = "SELECT * FROM activity_logs ORDER BY created_at DESC LIMIT ?";
        List<ActivityLog> logs = new ArrayList<>();
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    logs.add(mapRow(rs));
                }
            }
            return logs;
        } catch (SQLException e) {
            throw new RepositoryException("Failed to load recent activity logs", e);
        }
    }

    private ActivityLog mapRow(ResultSet rs) throws SQLException {
        ActivityLog log = new ActivityLog();
        log.setId(rs.getLong("id"));
        log.setActionType(rs.getString("action_type"));
        log.setEntityType(rs.getString("entity_type"));
        long entityId = rs.getLong("entity_id");
        if (!rs.wasNull()) {
            log.setEntityId(entityId);
        }
        log.setDescription(rs.getString("description"));
        String createdAt = rs.getString("created_at");
        if (createdAt != null) {
            log.setCreatedAt(LocalDateTime.parse(createdAt));
        }
        return log;
    }
}
