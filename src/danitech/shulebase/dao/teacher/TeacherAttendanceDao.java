package danitech.shulebase.dao.teacher;

import danitech.shulebase.config.Database;
import danitech.shulebase.model.teacher.TeacherAttendance;
import danitech.shulebase.model.teacher.TeacherInfo;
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
 * DAO for {@link TeacherAttendance} ({@code teacher_attendance}).
 */
public class TeacherAttendanceDao {
    public record TeacherAttendanceDetail(TeacherAttendance attendance, String teacherName) {}

    public List<TeacherAttendanceDetail> findRecords(long schoolId, String regNo, LocalDate from, LocalDate to) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT a.id, a.registration_no, a.school_id, a.date_of_attendance, a.term, a.year, a.status, a.time_in, " +
                        "t.first_name, t.surname " +
                        "FROM " + TeacherAttendance.TABLE_NAME + " a " +
                        "JOIN " + TeacherInfo.TABLE_NAME + " t ON t.registration_no = a.registration_no " +
                        "WHERE a.school_id = ?"
        );
        if (regNo != null && !regNo.isBlank()) sql.append(" AND a.registration_no = ?");
        if (from != null) sql.append(" AND a.date_of_attendance >= ?");
        if (to != null) sql.append(" AND a.date_of_attendance <= ?");
        sql.append(" ORDER BY a.date_of_attendance DESC NULLS LAST, a.id DESC");

        List<TeacherAttendanceDetail> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            ps.setLong(idx++, schoolId);
            if (regNo != null && !regNo.isBlank()) ps.setString(idx++, regNo);
            if (from != null) ps.setDate(idx++, DateHelper.toSqlDate(from));
            if (to != null) ps.setDate(idx++, DateHelper.toSqlDate(to));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TeacherAttendance a = new TeacherAttendance();
                    a.setId(rs.getLong("id"));
                    a.setRegistrationNo(rs.getString("registration_no"));
                    a.setSchoolId(rs.getLong("school_id"));
                    a.setDateOfAttendance(DateHelper.getLocalDate(rs, "date_of_attendance"));
                    a.setTerm(rs.getString("term"));
                    int yr = rs.getInt("year");
                    a.setYear(rs.wasNull() ? null : yr);
                    a.setStatus(rs.getString("status"));
                    a.setTimeIn(DateHelper.getLocalTime(rs, "time_in"));
                    list.add(new TeacherAttendanceDetail(a, rs.getString("first_name") + " " + rs.getString("surname")));
                }
            }
        }
        return list;
    }

    public TeacherAttendance create(TeacherAttendance a) throws SQLException {
        String sql = "INSERT INTO " + TeacherAttendance.TABLE_NAME +
                " (registration_no, school_id, date_of_attendance, term, year, status, time_in) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, a.getRegistrationNo());
            ps.setLong(2, a.getSchoolId());
            ps.setDate(3, DateHelper.toSqlDate(a.getDateOfAttendance()));
            ps.setString(4, a.getTerm());
            if (a.getYear() != null) ps.setInt(5, a.getYear());
            else ps.setNull(5, Types.INTEGER);
            ps.setString(6, a.getStatus());
            if (a.getTimeIn() != null) ps.setTime(7, Time.valueOf(a.getTimeIn()));
            else if ("Absent".equalsIgnoreCase(a.getStatus())) ps.setNull(7, Types.TIME);
            else ps.setTime(7, Time.valueOf(LocalTime.now()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) a.setId(keys.getLong(1));
            }
        }
        return a;
    }

    public void delete(long id, long schoolId) throws SQLException {
        String sql = "DELETE FROM " + TeacherAttendance.TABLE_NAME + " WHERE id = ? AND school_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.setLong(2, schoolId);
            ps.executeUpdate();
        }
    }
}
