package danitech.shulebase.dao.teacher;

import danitech.shulebase.config.Database;
import danitech.shulebase.model.teacher.TeacherInfo;
import danitech.shulebase.model.teacher.TeacherLeave;
import danitech.shulebase.util.DateHelper;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for {@link TeacherLeave} ({@code teacher_leave}).
 */
public class TeacherLeaveDao {
    public record TeacherLeaveDetail(TeacherLeave leave, String teacherName) {}

    public List<TeacherLeaveDetail> findBySchool(long schoolId, String teacherRegNo) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT l.id, l.school_id, l.teacher_id, l.leave_type, l.reason, l.start_date, l.end_date, " +
                        "l.duration, l.status, l.applied_on, l.admin_note, l.reviewed_by, l.reviewed_on, " +
                        "t.first_name, t.surname " +
                        "FROM " + TeacherLeave.TABLE_NAME + " l " +
                        "JOIN " + TeacherInfo.TABLE_NAME + " t ON t.registration_no = l.teacher_id " +
                        "WHERE l.school_id = ?"
        );
        if (teacherRegNo != null && !teacherRegNo.isBlank()) sql.append(" AND l.teacher_id = ?");
        sql.append(" ORDER BY l.applied_on DESC, l.id DESC");

        List<TeacherLeaveDetail> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setLong(1, schoolId);
            if (teacherRegNo != null && !teacherRegNo.isBlank()) ps.setString(2, teacherRegNo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TeacherLeave l = new TeacherLeave();
                    l.setId(rs.getLong("id"));
                    l.setSchoolId(rs.getLong("school_id"));
                    l.setTeacherId(rs.getString("teacher_id"));
                    l.setLeaveType(rs.getString("leave_type"));
                    l.setReason(rs.getString("reason"));
                    l.setStartDate(DateHelper.getLocalDate(rs, "start_date"));
                    l.setEndDate(DateHelper.getLocalDate(rs, "end_date"));
                    l.setDuration(rs.getInt("duration"));
                    l.setStatus(rs.getString("status"));
                    l.setAppliedOn(DateHelper.getLocalDate(rs, "applied_on"));
                    l.setAdminNote(rs.getString("admin_note"));
                    l.setReviewedBy(rs.getString("reviewed_by"));
                    l.setReviewedOn(DateHelper.getLocalDate(rs, "reviewed_on"));
                    list.add(new TeacherLeaveDetail(l, rs.getString("first_name") + " " + rs.getString("surname")));
                }
            }
        }
        return list;
    }

    public TeacherLeave save(TeacherLeave l) throws SQLException {
        int duration = 0;
        if (l.getStartDate() != null && l.getEndDate() != null) {
            duration = (int) Math.max(ChronoUnit.DAYS.between(l.getStartDate(), l.getEndDate()) + 1, 0);
        }
        l.setDuration(duration);

        if (l.getId() > 0) {
            String sql = "UPDATE " + TeacherLeave.TABLE_NAME +
                    " SET leave_type = ?, reason = ?, start_date = ?, end_date = ?, duration = ?, " +
                    "status = ?, admin_note = ?, reviewed_by = ?, reviewed_on = ? " +
                    "WHERE id = ? AND school_id = ?";
            try (Connection conn = Database.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, l.getLeaveType());
                ps.setString(2, l.getReason() != null ? l.getReason() : "");
                ps.setDate(3, DateHelper.toSqlDate(l.getStartDate()));
                ps.setDate(4, DateHelper.toSqlDate(l.getEndDate()));
                ps.setInt(5, duration);
                ps.setString(6, l.getStatus());
                ps.setString(7, l.getAdminNote() != null ? l.getAdminNote() : "");
                ps.setString(8, l.getReviewedBy() != null ? l.getReviewedBy() : "");
                ps.setDate(9, DateHelper.toSqlDate(l.getReviewedOn()));
                ps.setLong(10, l.getId());
                ps.setLong(11, l.getSchoolId());
                ps.executeUpdate();
            }
            return l;
        }
        String sql = "INSERT INTO " + TeacherLeave.TABLE_NAME +
                " (school_id, teacher_id, leave_type, reason, start_date, end_date, duration, status, " +
                "applied_on, admin_note, reviewed_by, reviewed_on) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, l.getSchoolId());
            ps.setString(2, l.getTeacherId());
            ps.setString(3, l.getLeaveType());
            ps.setString(4, l.getReason() != null ? l.getReason() : "");
            ps.setDate(5, DateHelper.toSqlDate(l.getStartDate()));
            ps.setDate(6, DateHelper.toSqlDate(l.getEndDate()));
            ps.setInt(7, duration);
            ps.setString(8, l.getStatus() != null ? l.getStatus() : "Pending");
            ps.setDate(9, DateHelper.toSqlDate(l.getAppliedOn() != null ? l.getAppliedOn() : LocalDate.now()));
            ps.setString(10, l.getAdminNote() != null ? l.getAdminNote() : "");
            ps.setString(11, l.getReviewedBy() != null ? l.getReviewedBy() : "");
            ps.setDate(12, DateHelper.toSqlDate(l.getReviewedOn()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) l.setId(keys.getLong(1));
            }
        }
        return l;
    }

    public void updateStatus(long id, long schoolId, String status, String adminNote, String reviewedBy) throws SQLException {
        String sql = "UPDATE " + TeacherLeave.TABLE_NAME +
                " SET status = ?, admin_note = COALESCE(?, admin_note), reviewed_by = ?, reviewed_on = CURRENT_DATE " +
                "WHERE id = ? AND school_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, adminNote);
            ps.setString(3, reviewedBy != null ? reviewedBy : "");
            ps.setLong(4, id);
            ps.setLong(5, schoolId);
            ps.executeUpdate();
        }
    }

    public void delete(long id, long schoolId) throws SQLException {
        String sql = "DELETE FROM " + TeacherLeave.TABLE_NAME + " WHERE id = ? AND school_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.setLong(2, schoolId);
            ps.executeUpdate();
        }
    }
}
