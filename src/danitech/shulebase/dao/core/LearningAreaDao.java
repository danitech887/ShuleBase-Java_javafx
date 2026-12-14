package danitech.shulebase.dao.core;

import danitech.shulebase.config.Database;
import danitech.shulebase.model.core.LearningArea;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for {@link LearningArea} ({@code learning_areas}).
 */
public class LearningAreaDao {
    public List<LearningArea> findBySchool(long schoolId) throws SQLException {
        String sql = "SELECT id, name, grade_level, school_id, category FROM " + LearningArea.TABLE_NAME +
                " WHERE school_id = ? ORDER BY grade_level, name";
        List<LearningArea> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, schoolId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public LearningArea save(LearningArea area) throws SQLException {
        if (area.getId() > 0) {
            String sql = "UPDATE " + LearningArea.TABLE_NAME +
                    " SET name = ?, grade_level = ?, category = ? WHERE id = ? AND school_id = ?";
            try (Connection conn = Database.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, area.getName());
                ps.setString(2, area.getGradeLevel());
                ps.setString(3, area.getCategory());
                ps.setLong(4, area.getId());
                ps.setLong(5, area.getSchoolId());
                ps.executeUpdate();
            }
            return area;
        }
        String sql = "INSERT INTO " + LearningArea.TABLE_NAME +
                " (name, grade_level, school_id, category) VALUES (?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, area.getName());
            ps.setString(2, area.getGradeLevel());
            ps.setLong(3, area.getSchoolId());
            ps.setString(4, area.getCategory());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) area.setId(keys.getLong(1));
            }
        }
        return area;
    }

    public void delete(long id, long schoolId) throws SQLException {
        String sql = "DELETE FROM " + LearningArea.TABLE_NAME + " WHERE id = ? AND school_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.setLong(2, schoolId);
            ps.executeUpdate();
        }
    }

    private LearningArea mapRow(ResultSet rs) throws SQLException {
        return new LearningArea(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getString("grade_level"),
                rs.getLong("school_id"),
                rs.getString("category")
        );
    }
}
