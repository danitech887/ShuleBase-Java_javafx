package danitech.shulebase.dao.core;

import danitech.shulebase.config.Database;
import danitech.shulebase.model.core.Users;
import danitech.shulebase.util.DateHelper;
import danitech.shulebase.util.PasswordHelper;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * DAO for {@link Users} ({@code users}).
 */
public class UsersDao {
    public Users authenticate(String username, String rawPassword) throws SQLException {
        Users user = findByUsername(username);
        if (user == null || !user.isActive()) {
            return null;
        }
        if (!PasswordHelper.verify(rawPassword, user.getPassword())) {
            return null;
        }
        updateLastLogin(user.getId());
        return user;
    }

    public Users findByUsername(String username) throws SQLException {
        String sql = "SELECT id, username, password, school_id, school_name, role, registration_no, " +
                "email, created_at, is_active, is_staff, is_superuser, last_login " +
                "FROM " + Users.TABLE_NAME + " WHERE username = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public void createIfNotExists(Connection conn, Users user) throws SQLException {
        String checkSql = "SELECT id FROM " + Users.TABLE_NAME + " WHERE username = ?";
        try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
            ps.setString(1, user.getUsername());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    user.setId(rs.getLong(1));
                    return;
                }
            }
        }

        String insertSql = "INSERT INTO " + Users.TABLE_NAME +
                " (password, is_superuser, username, school_id, school_name, role, registration_no, " +
                "email, created_at, is_active, is_staff, last_login) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, NOW(), ?, ?, NULL)";
        try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getPassword());
            ps.setBoolean(2, user.isSuperuser());
            ps.setString(3, user.getUsername());
            ps.setLong(4, user.getSchoolId());
            ps.setString(5, user.getSchoolName() != null ? user.getSchoolName() : "");
            ps.setString(6, user.getRole());
            ps.setString(7, user.getRegistrationNo() != null ? user.getRegistrationNo() : "");
            ps.setString(8, user.getEmail());
            ps.setBoolean(9, user.isActive());
            ps.setBoolean(10, user.isStaff());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) user.setId(keys.getLong(1));
            }
        }
    }

    public void deleteByRegistrationNo(Connection conn, long schoolId, String regNo, String role) throws SQLException {
        String sql = "DELETE FROM " + Users.TABLE_NAME +
                " WHERE school_id = ? AND registration_no = ? AND role = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, schoolId);
            ps.setString(2, regNo);
            ps.setString(3, role);
            ps.executeUpdate();
        }
    }

    public void updateLastLogin(long userId) throws SQLException {
        String sql = "UPDATE " + Users.TABLE_NAME + " SET last_login = NOW() WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.executeUpdate();
        }
    }

    private Users mapRow(ResultSet rs) throws SQLException {
        Users u = new Users();
        u.setId(rs.getLong("id"));
        u.setUsername(rs.getString("username"));
        u.setPassword(rs.getString("password"));
        u.setSchoolId(rs.getLong("school_id"));
        u.setSchoolName(rs.getString("school_name"));
        u.setRole(rs.getString("role"));
        u.setRegistrationNo(rs.getString("registration_no"));
        u.setEmail(rs.getString("email"));
        u.setCreatedAt(DateHelper.getLocalDateTime(rs, "created_at"));
        u.setActive(rs.getBoolean("is_active"));
        u.setStaff(rs.getBoolean("is_staff"));
        u.setSuperuser(rs.getBoolean("is_superuser"));
        u.setLastLogin(DateHelper.getLocalDateTime(rs, "last_login"));
        return u;
    }
}
