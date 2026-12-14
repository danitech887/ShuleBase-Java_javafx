package danitech.shulebase.dao.core;

import danitech.shulebase.config.Database;
import danitech.shulebase.model.core.Announcement;
import danitech.shulebase.util.DateHelper;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for {@link Announcement} ({@code announcements}).
 */
public class AnnouncementDao {
    public List<Announcement> findBySchool(long schoolId) throws SQLException {
        String sql = "SELECT id, school_id, created_by_id, title, content, target_audience, created_at " +
                "FROM " + Announcement.TABLE_NAME + " WHERE school_id = ? ORDER BY created_at DESC";
        List<Announcement> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, schoolId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Announcement a = new Announcement();
                    a.setId(rs.getLong("id"));
                    a.setSchoolId(rs.getLong("school_id"));
                    long createdBy = rs.getLong("created_by_id");
                    a.setCreatedById(rs.wasNull() ? null : createdBy);
                    a.setTitle(rs.getString("title"));
                    a.setContent(rs.getString("content"));
                    a.setTargetAudience(rs.getString("target_audience"));
                    a.setCreatedAt(DateHelper.getLocalDateTime(rs, "created_at"));
                    list.add(a);
                }
            }
        }
        return list;
    }

    public Announcement create(Announcement a) throws SQLException {
        String sql = "INSERT INTO " + Announcement.TABLE_NAME +
                " (school_id, created_by_id, title, content, target_audience, created_at) " +
                "VALUES (?, ?, ?, ?, ?, NOW())";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, a.getSchoolId());
            if (a.getCreatedById() != null) ps.setLong(2, a.getCreatedById());
            else ps.setNull(2, Types.BIGINT);
            ps.setString(3, a.getTitle());
            ps.setString(4, a.getContent());
            ps.setString(5, a.getTargetAudience() != null ? a.getTargetAudience() : "All");
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) a.setId(keys.getLong(1));
            }
        }
        return a;
    }

    public void delete(long id, long schoolId) throws SQLException {
        String sql = "DELETE FROM " + Announcement.TABLE_NAME + " WHERE id = ? AND school_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.setLong(2, schoolId);
            ps.executeUpdate();
        }
    }
}
