package danitech.shulebase.dao.core;

import danitech.shulebase.config.Database;
import danitech.shulebase.model.core.RegConfig;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for {@link RegConfig} ({@code reg_config}).
 */
public class RegConfigDao {
    public RegConfig findBySchoolAndTarget(long schoolId, String targetType) throws SQLException {
        String sql = "SELECT id, school_id, target_type, reg_format FROM " + RegConfig.TABLE_NAME +
                " WHERE school_id = ? AND target_type = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, schoolId);
            ps.setString(2, targetType);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return new RegConfig(
                        rs.getLong("id"),
                        rs.getLong("school_id"),
                        rs.getString("target_type"),
                        rs.getString("reg_format")
                );
            }
        }
    }

    public List<RegConfig> findBySchool(long schoolId) throws SQLException {
        String sql = "SELECT id, school_id, target_type, reg_format FROM " + RegConfig.TABLE_NAME +
                " WHERE school_id = ? ORDER BY target_type";
        List<RegConfig> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, schoolId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new RegConfig(
                            rs.getLong("id"),
                            rs.getLong("school_id"),
                            rs.getString("target_type"),
                            rs.getString("reg_format")
                    ));
                }
            }
        }
        return list;
    }

    public void upsert(long schoolId, String targetType, String regFormat) throws SQLException {
        String sql = "INSERT INTO " + RegConfig.TABLE_NAME + " (school_id, target_type, reg_format) " +
                "VALUES (?, ?, ?) " +
                "ON CONFLICT (school_id, target_type) DO UPDATE SET reg_format = EXCLUDED.reg_format";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, schoolId);
            ps.setString(2, targetType);
            ps.setString(3, regFormat);
            ps.executeUpdate();
        }
    }

    /**
     * Generates the next registration number matching Django's NextRegistrationNumberView logic.
     */
    public String generateNextRegistrationNo(long schoolId, String targetType) throws SQLException {
        RegConfig cfg = findBySchoolAndTarget(schoolId, targetType);
        String prefix = cfg != null && cfg.getRegFormat() != null && !cfg.getRegFormat().isBlank()
                ? cfg.getRegFormat()
                : ("teacher".equalsIgnoreCase(targetType) ? "TCH-" : "SCH" + schoolId + "REG");

        String table = "teacher".equalsIgnoreCase(targetType) ? "teacher_info" : "student_info";
        String sql = "SELECT registration_no FROM " + table +
                " WHERE school_id = ? ORDER BY registration_no DESC LIMIT 1";

        int nextNum = 1;
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, schoolId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String lastReg = rs.getString("registration_no");
                    if (lastReg != null && lastReg.contains(prefix)) {
                        String tail = lastReg.substring(lastReg.lastIndexOf(prefix) + prefix.length());
                        try {
                            nextNum = Integer.parseInt(tail.replaceAll("[^0-9]", "")) + 1;
                        } catch (NumberFormatException ignored) {
                            nextNum = countRows(conn, table, schoolId) + 1;
                        }
                    } else {
                        nextNum = countRows(conn, table, schoolId) + 1;
                    }
                }
            }
        }
        return String.format("%s%02d", prefix, nextNum);
    }

    private int countRows(Connection conn, String table, long schoolId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM " + table + " WHERE school_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, schoolId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }
}
