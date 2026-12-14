package danitech.shulebase.dao.student;

import danitech.shulebase.config.Database;
import danitech.shulebase.model.student.GradeStreamConfig;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * DAO for {@link GradeStreamConfig} ({@code grade_stream_config}).
 */
public class GradeStreamConfigDao {
    public List<GradeStreamConfig> findBySchool(long schoolId) throws SQLException {
        String sql = "SELECT id, school_id, grade, stream FROM " + GradeStreamConfig.TABLE_NAME +
                " WHERE school_id = ? ORDER BY grade, stream";
        List<GradeStreamConfig> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, schoolId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new GradeStreamConfig(
                            rs.getLong("id"),
                            rs.getLong("school_id"),
                            rs.getString("grade"),
                            rs.getString("stream")
                    ));
                }
            }
        }
        return list;
    }

    public List<String> findDistinctGrades(long schoolId) throws SQLException {
        Set<String> grades = new LinkedHashSet<>();
        for (GradeStreamConfig cfg : findBySchool(schoolId)) {
            grades.add(cfg.getGrade());
        }
        return new ArrayList<>(grades);
    }

    public List<String> findStreamsForGrade(long schoolId, String grade) throws SQLException {
        String sql = "SELECT DISTINCT stream FROM " + GradeStreamConfig.TABLE_NAME +
                " WHERE school_id = ?" + (grade != null && !grade.isBlank() ? " AND grade = ?" : "") +
                " ORDER BY stream";
        List<String> streams = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, schoolId);
            if (grade != null && !grade.isBlank()) ps.setString(2, grade);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    streams.add(rs.getString("stream"));
                }
            }
        }
        return streams;
    }

    public GradeStreamConfig save(GradeStreamConfig cfg) throws SQLException {
        if (cfg.getId() > 0) {
            String sql = "UPDATE " + GradeStreamConfig.TABLE_NAME +
                    " SET grade = ?, stream = ? WHERE id = ? AND school_id = ?";
            try (Connection conn = Database.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, cfg.getGrade());
                ps.setString(2, cfg.getStream());
                ps.setLong(3, cfg.getId());
                ps.setLong(4, cfg.getSchoolId());
                ps.executeUpdate();
            }
            return cfg;
        }
        String sql = "INSERT INTO " + GradeStreamConfig.TABLE_NAME +
                " (school_id, grade, stream) VALUES (?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, cfg.getSchoolId());
            ps.setString(2, cfg.getGrade());
            ps.setString(3, cfg.getStream());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) cfg.setId(keys.getLong(1));
            }
        }
        return cfg;
    }

    public void delete(long id, long schoolId) throws SQLException {
        String sql = "DELETE FROM " + GradeStreamConfig.TABLE_NAME + " WHERE id = ? AND school_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.setLong(2, schoolId);
            ps.executeUpdate();
        }
    }
}
