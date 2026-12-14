package danitech.shulebase.dao.student;

import danitech.shulebase.config.Database;
import danitech.shulebase.model.student.StudentAttendance;
import danitech.shulebase.model.student.StudentInfo;
import danitech.shulebase.util.DateHelper;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for {@link StudentAttendance} ({@code student_attendance}).
 */
public class StudentAttendanceDao {
    public record AttendanceDetail(StudentAttendance attendance, String studentName, String gender) {}

    public List<AttendanceDetail> findRecords(long schoolId, String registrationNo, LocalDate from, LocalDate to) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT a.id, a.school_id, a.registration_no_id, a.date_of_attendance, a.term, a.time, a.year, a.status, " +
                        "s.first_name, s.surname, s.gender " +
                        "FROM " + StudentAttendance.TABLE_NAME + " a " +
                        "JOIN " + StudentInfo.TABLE_NAME + " s ON s.registration_no = a.registration_no_id " +
                        "WHERE a.school_id = ?"
        );
        if (registrationNo != null && !registrationNo.isBlank()) sql.append(" AND a.registration_no_id = ?");
        if (from != null) sql.append(" AND a.date_of_attendance >= ?");
        if (to != null) sql.append(" AND a.date_of_attendance <= ?");
        sql.append(" ORDER BY a.date_of_attendance DESC NULLS LAST, a.id DESC");

        List<AttendanceDetail> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            ps.setLong(idx++, schoolId);
            if (registrationNo != null && !registrationNo.isBlank()) ps.setString(idx++, registrationNo);
            if (from != null) ps.setDate(idx++, DateHelper.toSqlDate(from));
            if (to != null) ps.setDate(idx++, DateHelper.toSqlDate(to));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    StudentAttendance att = new StudentAttendance();
                    att.setId(rs.getInt("id"));
                    att.setSchoolId(rs.getLong("school_id"));
                    att.setRegistrationNoId(rs.getString("registration_no_id"));
                    att.setDateOfAttendance(DateHelper.getLocalDate(rs, "date_of_attendance"));
                    att.setTerm(rs.getString("term"));
                    att.setTime(DateHelper.getLocalTime(rs, "time"));
                    int yr = rs.getInt("year");
                    att.setYear(rs.wasNull() ? null : yr);
                    att.setStatus(rs.getString("status"));
                    String fullName = rs.getString("first_name") + " " + rs.getString("surname");
                    list.add(new AttendanceDetail(att, fullName, rs.getString("gender")));
                }
            }
        }
        return list;
    }

    public StudentAttendance create(StudentAttendance att) throws SQLException {
        String sql = "INSERT INTO " + StudentAttendance.TABLE_NAME +
                " (school_id, registration_no_id, date_of_attendance, term, time, year, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, att.getSchoolId());
            ps.setString(2, att.getRegistrationNoId());
            ps.setDate(3, DateHelper.toSqlDate(att.getDateOfAttendance()));
            ps.setString(4, att.getTerm());
            ps.setTime(5, Time.valueOf(att.getTime() != null ? att.getTime() : LocalTime.now()));
            if (att.getYear() != null) ps.setInt(6, att.getYear());
            else ps.setNull(6, Types.INTEGER);
            ps.setString(7, att.getStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) att.setId(keys.getInt(1));
            }
        }
        return att;
    }

    public void delete(int id, long schoolId) throws SQLException {
        String sql = "DELETE FROM " + StudentAttendance.TABLE_NAME + " WHERE id = ? AND school_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setLong(2, schoolId);
            ps.executeUpdate();
        }
    }
}
