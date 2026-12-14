package danitech.shulebase.dao.teacher;

import danitech.shulebase.config.Database;
import danitech.shulebase.model.teacher.TeacherInfo;
import danitech.shulebase.model.teacher.TeachersRole;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for {@link TeachersRole} ({@code teacher_role}).
 */
public class TeachersRoleDao {
    public record RoleDetail(TeachersRole role, String teacherName) {}

    public List<RoleDetail> findBySchool(long schoolId) throws SQLException {
        String sql = "SELECT r.id, r.registration_no, r.school_id, r.type_of_teacher, r.grade, r.stream, r.subject, " +
                "t.first_name, t.surname " +
                "FROM " + TeachersRole.TABLE_NAME + " r " +
                "JOIN " + TeacherInfo.TABLE_NAME + " t ON t.registration_no = r.registration_no " +
                "WHERE r.school_id = ? ORDER BY t.first_name, r.grade, r.stream";
        List<RoleDetail> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, schoolId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TeachersRole r = new TeachersRole();
                    r.setId(rs.getLong("id"));
                    r.setRegistrationNo(rs.getString("registration_no"));
                    r.setSchoolId(rs.getLong("school_id"));
                    r.setTypeOfTeacher(rs.getString("type_of_teacher"));
                    r.setGrade(rs.getString("grade"));
                    r.setStream(rs.getString("stream"));
                    r.setSubject(rs.getString("subject"));
                    list.add(new RoleDetail(r, rs.getString("first_name") + " " + rs.getString("surname")));
                }
            }
        }
        return list;
    }

    public boolean hasClassTeacherConflict(long schoolId, String teacherRegNo, Long excludeRoleId) throws SQLException {
        String sql = "SELECT 1 FROM " + TeachersRole.TABLE_NAME +
                " WHERE school_id = ? AND registration_no = ? AND LOWER(type_of_teacher) = 'class teacher'" +
                (excludeRoleId != null && excludeRoleId > 0 ? " AND id <> ?" : "");
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, schoolId);
            ps.setString(2, teacherRegNo);
            if (excludeRoleId != null && excludeRoleId > 0) ps.setLong(3, excludeRoleId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public TeachersRole save(TeachersRole r) throws SQLException {
        if (r.getId() > 0) {
            String sql = "UPDATE " + TeachersRole.TABLE_NAME +
                    " SET registration_no = ?, type_of_teacher = ?, grade = ?, stream = ?, subject = ? " +
                    "WHERE id = ? AND school_id = ?";
            try (Connection conn = Database.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, r.getRegistrationNo());
                ps.setString(2, r.getTypeOfTeacher());
                ps.setString(3, r.getGrade());
                ps.setString(4, r.getStream());
                ps.setString(5, r.getSubject());
                ps.setLong(6, r.getId());
                ps.setLong(7, r.getSchoolId());
                ps.executeUpdate();
            }
            return r;
        }
        String sql = "INSERT INTO " + TeachersRole.TABLE_NAME +
                " (registration_no, school_id, type_of_teacher, grade, stream, subject) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, r.getRegistrationNo());
            ps.setLong(2, r.getSchoolId());
            ps.setString(3, r.getTypeOfTeacher());
            ps.setString(4, r.getGrade());
            ps.setString(5, r.getStream());
            ps.setString(6, r.getSubject());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) r.setId(keys.getLong(1));
            }
        }
        return r;
    }

    public void delete(long id, long schoolId) throws SQLException {
        String sql = "DELETE FROM " + TeachersRole.TABLE_NAME + " WHERE id = ? AND school_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.setLong(2, schoolId);
            ps.executeUpdate();
        }
    }
}
