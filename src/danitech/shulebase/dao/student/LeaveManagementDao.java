package danitech.shulebase.dao.student;

import danitech.shulebase.config.Database;
import danitech.shulebase.model.student.LeaveManagement;
import danitech.shulebase.model.student.StudentInfo;
import danitech.shulebase.util.DateHelper;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Types;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for {@link LeaveManagement} ({@code student_leave}).
 */
public class LeaveManagementDao {
    public record LeaveDetail(LeaveManagement leave, String studentName, String grade, String stream) {}

    public List<LeaveDetail> findBySchool(long schoolId, String studentRegNo) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT l.id, l.student_id, l.school_id, l.target, l.reason, l.other_reason, l.term, " +
                        "l.status, l.phone, l.date_of_leave, l.return_date, l.year, l.time, " +
                        "s.first_name, s.surname, s.grade, s.stream " +
                        "FROM " + LeaveManagement.TABLE_NAME + " l " +
                        "JOIN " + StudentInfo.TABLE_NAME + " s ON s.registration_no = l.student_id " +
                        "WHERE l.school_id = ?"
        );
        if (studentRegNo != null && !studentRegNo.isBlank()) sql.append(" AND l.student_id = ?");
        sql.append(" ORDER BY l.date_of_leave DESC NULLS LAST, l.id DESC");

        List<LeaveDetail> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setLong(1, schoolId);
            if (studentRegNo != null && !studentRegNo.isBlank()) ps.setString(2, studentRegNo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LeaveManagement l = new LeaveManagement();
                    l.setId(rs.getLong("id"));
                    l.setStudentId(rs.getString("student_id"));
                    l.setSchoolId(rs.getLong("school_id"));
                    l.setTarget(rs.getString("target"));
                    l.setReason(rs.getString("reason"));
                    l.setOtherReason(rs.getString("other_reason"));
                    l.setTerm(rs.getString("term"));
                    l.setStatus(rs.getString("status"));
                    l.setPhone(rs.getLong("phone"));
                    l.setDateOfLeave(DateHelper.getLocalDate(rs, "date_of_leave"));
                    l.setReturnDate(DateHelper.getLocalDate(rs, "return_date"));
                    int yr = rs.getInt("year");
                    l.setYear(rs.wasNull() ? null : yr);
                    l.setTime(DateHelper.getLocalTime(rs, "time"));
                    list.add(new LeaveDetail(
                            l,
                            rs.getString("first_name") + " " + rs.getString("surname"),
                            rs.getString("grade"),
                            rs.getString("stream")
                    ));
                }
            }
        }
        return list;
    }

    public LeaveManagement save(LeaveManagement l) throws SQLException {
        if (l.getId() > 0) {
            String sql = "UPDATE " + LeaveManagement.TABLE_NAME +
                    " SET target = ?, reason = ?, other_reason = ?, term = ?, status = ?, phone = ?, " +
                    "date_of_leave = ?, return_date = ?, year = ? WHERE id = ? AND school_id = ?";
            try (Connection conn = Database.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, l.getTarget());
                ps.setString(2, l.getReason());
                ps.setString(3, l.getOtherReason());
                ps.setString(4, l.getTerm());
                ps.setString(5, l.getStatus());
                ps.setLong(6, l.getPhone());
                ps.setDate(7, DateHelper.toSqlDate(l.getDateOfLeave()));
                ps.setDate(8, DateHelper.toSqlDate(l.getReturnDate()));
                if (l.getYear() != null) ps.setInt(9, l.getYear());
                else ps.setNull(9, Types.INTEGER);
                ps.setLong(10, l.getId());
                ps.setLong(11, l.getSchoolId());
                ps.executeUpdate();
            }
            return l;
        }
        String sql = "INSERT INTO " + LeaveManagement.TABLE_NAME +
                " (student_id, school_id, target, reason, other_reason, term, status, phone, " +
                "date_of_leave, return_date, year, time) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, l.getStudentId());
            ps.setLong(2, l.getSchoolId());
            ps.setString(3, l.getTarget());
            ps.setString(4, l.getReason());
            ps.setString(5, l.getOtherReason());
            ps.setString(6, l.getTerm());
            ps.setString(7, l.getStatus() != null ? l.getStatus() : "Pending");
            ps.setLong(8, l.getPhone());
            ps.setDate(9, DateHelper.toSqlDate(l.getDateOfLeave()));
            ps.setDate(10, DateHelper.toSqlDate(l.getReturnDate()));
            if (l.getYear() != null) ps.setInt(11, l.getYear());
            else ps.setNull(11, Types.INTEGER);
            ps.setTime(12, Time.valueOf(l.getTime() != null ? l.getTime() : LocalTime.now()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) l.setId(keys.getLong(1));
            }
        }
        return l;
    }

    public void updateStatus(long id, long schoolId, String status) throws SQLException {
        String sql = "UPDATE " + LeaveManagement.TABLE_NAME + " SET status = ? WHERE id = ? AND school_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setLong(2, id);
            ps.setLong(3, schoolId);
            ps.executeUpdate();
        }
    }

    public void delete(long id, long schoolId) throws SQLException {
        String sql = "DELETE FROM " + LeaveManagement.TABLE_NAME + " WHERE id = ? AND school_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.setLong(2, schoolId);
            ps.executeUpdate();
        }
    }
}
