package danitech.shulebase.dao.student;

import danitech.shulebase.config.Database;
import danitech.shulebase.model.student.FeeActivity;
import danitech.shulebase.model.student.GradeFeeConfig;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for {@link GradeFeeConfig} ({@code grade_fee_config}) and {@link FeeActivity} ({@code fee_activities}).
 */
public class GradeFeeConfigDao {
    public List<GradeFeeConfig> findBySchool(long schoolId) throws SQLException {
        String sql = "SELECT id, school_id, grade, expected_fee, term FROM " + GradeFeeConfig.TABLE_NAME +
                " WHERE school_id = ? ORDER BY grade";
        List<GradeFeeConfig> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, schoolId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new GradeFeeConfig(
                            rs.getLong("id"),
                            rs.getLong("school_id"),
                            rs.getString("grade"),
                            rs.getBigDecimal("expected_fee"),
                            rs.getString("term")
                    ));
                }
            }
        }
        return list;
    }

    public BigDecimal getExpectedFeeForGrade(long schoolId, String grade) throws SQLException {
        BigDecimal total = BigDecimal.ZERO;
        String feeSql = "SELECT COALESCE(expected_fee, 0) FROM " + GradeFeeConfig.TABLE_NAME +
                " WHERE school_id = ? AND grade = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(feeSql)) {
            ps.setLong(1, schoolId);
            ps.setString(2, grade);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getBigDecimal(1) != null) {
                    total = total.add(rs.getBigDecimal(1));
                }
            }
        }
        String actSql = "SELECT COALESCE(SUM(amount), 0) FROM " + FeeActivity.TABLE_NAME +
                " WHERE school_id = ? AND grade = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(actSql)) {
            ps.setLong(1, schoolId);
            ps.setString(2, grade);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getBigDecimal(1) != null) {
                    total = total.add(rs.getBigDecimal(1));
                }
            }
        }
        return total;
    }

    public GradeFeeConfig save(GradeFeeConfig cfg) throws SQLException {
        if (cfg.getId() > 0) {
            String sql = "UPDATE " + GradeFeeConfig.TABLE_NAME +
                    " SET grade = ?, expected_fee = ?, term = ? WHERE id = ? AND school_id = ?";
            try (Connection conn = Database.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, cfg.getGrade());
                ps.setBigDecimal(2, cfg.getExpectedFee());
                ps.setString(3, cfg.getTerm());
                ps.setLong(4, cfg.getId());
                ps.setLong(5, cfg.getSchoolId());
                ps.executeUpdate();
            }
            return cfg;
        }
        String sql = "INSERT INTO " + GradeFeeConfig.TABLE_NAME + " (school_id, grade, expected_fee, term) " +
                "VALUES (?, ?, ?, ?) " +
                "ON CONFLICT (school_id, grade) DO UPDATE SET expected_fee = EXCLUDED.expected_fee, term = EXCLUDED.term";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, cfg.getSchoolId());
            ps.setString(2, cfg.getGrade());
            ps.setBigDecimal(3, cfg.getExpectedFee());
            ps.setString(4, cfg.getTerm());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) cfg.setId(keys.getLong(1));
            }
        }
        return cfg;
    }

    public void deleteFeeConfig(long id, long schoolId) throws SQLException {
        String sql = "DELETE FROM " + GradeFeeConfig.TABLE_NAME + " WHERE id = ? AND school_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.setLong(2, schoolId);
            ps.executeUpdate();
        }
    }

    public List<FeeActivity> findActivities(long schoolId, String grade) throws SQLException {
        String sql = "SELECT id, school_id, grade, activity_name, amount FROM " + FeeActivity.TABLE_NAME +
                " WHERE school_id = ?" + (grade != null && !grade.isBlank() ? " AND grade = ?" : "") +
                " ORDER BY grade, activity_name";
        List<FeeActivity> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, schoolId);
            if (grade != null && !grade.isBlank()) ps.setString(2, grade);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new FeeActivity(
                            rs.getLong("id"),
                            rs.getLong("school_id"),
                            rs.getString("grade"),
                            rs.getString("activity_name"),
                            rs.getBigDecimal("amount")
                    ));
                }
            }
        }
        return list;
    }

    public FeeActivity saveActivity(FeeActivity act) throws SQLException {
        if (act.getId() > 0) {
            String sql = "UPDATE " + FeeActivity.TABLE_NAME +
                    " SET grade = ?, activity_name = ?, amount = ? WHERE id = ? AND school_id = ?";
            try (Connection conn = Database.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, act.getGrade());
                ps.setString(2, act.getActivityName());
                ps.setBigDecimal(3, act.getAmount());
                ps.setLong(4, act.getId());
                ps.setLong(5, act.getSchoolId());
                ps.executeUpdate();
            }
            return act;
        }
        String sql = "INSERT INTO " + FeeActivity.TABLE_NAME +
                " (school_id, grade, activity_name, amount) VALUES (?, ?, ?, ?) " +
                "ON CONFLICT (school_id, grade, activity_name) DO UPDATE SET amount = EXCLUDED.amount";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, act.getSchoolId());
            ps.setString(2, act.getGrade());
            ps.setString(3, act.getActivityName());
            ps.setBigDecimal(4, act.getAmount());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) act.setId(keys.getLong(1));
            }
        }
        return act;
    }

    public void deleteActivity(long id, long schoolId) throws SQLException {
        String sql = "DELETE FROM " + FeeActivity.TABLE_NAME + " WHERE id = ? AND school_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.setLong(2, schoolId);
            ps.executeUpdate();
        }
    }
}
