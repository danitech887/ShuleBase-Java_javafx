package danitech.shulebase.dao.core;

import danitech.shulebase.config.Database;
import danitech.shulebase.model.student.Fee;
import danitech.shulebase.model.student.GradeFeeConfig;
import danitech.shulebase.model.student.LeaveManagement;
import danitech.shulebase.model.student.StudentAttendance;
import danitech.shulebase.model.student.StudentInfo;
import danitech.shulebase.model.teacher.TeacherInfo;
import danitech.shulebase.model.teacher.TeacherLeave;
import danitech.shulebase.model.teacher.TeachersRole;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Aggregated dashboard metrics query DAO mirroring {@code core.views.dashboard_views}.
 */
public class DashboardDao {
    public record DashboardStats(
            int totalStudents,
            int maleStudents,
            int femaleStudents,
            int totalTeachers,
            int teachersOnLeave,
            int classTeachersCount,
            double feeCollected,
            double feeExpected,
            int presentToday,
            int absentToday,
            Map<String, Integer> studentsPerGrade,
            List<ActivityItem> recentActivities
    ) {}

    public record ActivityItem(String timestamp, String category, String description, String statusOrAmount) {}

    public DashboardStats loadStats(long schoolId, Integer year, String term, String grade, String stream) throws SQLException {
        try (Connection conn = Database.getConnection()) {
            String studentFilter = buildStudentWhere(grade, stream);

            int totalStudents = 0, male = 0, female = 0;
            String genderSql = "SELECT LOWER(TRIM(COALESCE(gender, ''))) AS g_norm, COUNT(*) AS cnt " +
                    "FROM " + StudentInfo.TABLE_NAME +
                    " WHERE school_id = ?" + studentFilter + " GROUP BY g_norm";
            try (PreparedStatement ps = conn.prepareStatement(genderSql)) {
                int idx = 1;
                ps.setLong(idx++, schoolId);
                bindStudentParams(ps, idx, grade, stream);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String g = rs.getString("g_norm");
                        int cnt = rs.getInt("cnt");
                        totalStudents += cnt;
                        if ("male".equals(g) || "m".equals(g)) male += cnt;
                        else if ("female".equals(g) || "f".equals(g)) female += cnt;
                    }
                }
            }

            Map<String, Integer> perGrade = new LinkedHashMap<>();
            String gradeDistSql = "SELECT grade, COUNT(*) AS cnt FROM " + StudentInfo.TABLE_NAME +
                    " WHERE school_id = ?" + studentFilter + " GROUP BY grade ORDER BY grade";
            try (PreparedStatement ps = conn.prepareStatement(gradeDistSql)) {
                int idx = 1;
                ps.setLong(idx++, schoolId);
                bindStudentParams(ps, idx, grade, stream);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String gName = rs.getString("grade");
                        if (gName != null && !gName.isBlank()) {
                            perGrade.put(gName, rs.getInt("cnt"));
                        }
                    }
                }
            }

            int totalTeachers = scalarInt(conn,
                    "SELECT COUNT(*) FROM " + TeacherInfo.TABLE_NAME + " WHERE school_id = ?", schoolId);
            int teachersOnLeave = scalarInt(conn,
                    "SELECT COUNT(DISTINCT teacher_id) FROM " + TeacherLeave.TABLE_NAME +
                            " WHERE school_id = ? AND LOWER(status) = 'approved' AND CURRENT_DATE BETWEEN start_date AND end_date",
                    schoolId);
            int classTeachers = scalarInt(conn,
                    "SELECT COUNT(DISTINCT registration_no) FROM " + TeachersRole.TABLE_NAME +
                            " WHERE school_id = ? AND LOWER(TRIM(type_of_teacher)) = 'class teacher'",
                    schoolId);

            // Fee collected (Confirmed payments)
            StringBuilder feeSql = new StringBuilder(
                    "SELECT COALESCE(SUM(f.amount), 0) FROM " + Fee.TABLE_NAME + " f " +
                            "JOIN " + StudentInfo.TABLE_NAME + " s " +
                            "ON s.registration_no = f.registration_no_id AND s.school_id = f.school_id " +
                            "WHERE f.school_id = ? AND LOWER(f.status) = 'confirmed'"
            );
            if (year != null) feeSql.append(" AND f.year = ?");
            if (term != null && !term.isBlank()) feeSql.append(" AND f.term = ?");
            if (grade != null && !grade.isBlank()) feeSql.append(" AND s.grade = ?");
            if (stream != null && !stream.isBlank()) feeSql.append(" AND s.stream = ?");

            double feeCollected = 0;
            try (PreparedStatement ps = conn.prepareStatement(feeSql.toString())) {
                int idx = 1;
                ps.setLong(idx++, schoolId);
                if (year != null) ps.setInt(idx++, year);
                if (term != null && !term.isBlank()) ps.setString(idx++, term);
                if (grade != null && !grade.isBlank()) ps.setString(idx++, grade);
                if (stream != null && !stream.isBlank()) ps.setString(idx++, stream);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) feeCollected = rs.getDouble(1);
                }
            }

            // Expected fee across matching students
            StringBuilder expSql = new StringBuilder(
                    "SELECT COALESCE(SUM(g.expected_fee), 0) FROM " + StudentInfo.TABLE_NAME + " s " +
                            "LEFT JOIN " + GradeFeeConfig.TABLE_NAME + " g " +
                            "ON g.school_id = s.school_id AND g.grade = s.grade " +
                            "WHERE s.school_id = ?"
            );
            if (grade != null && !grade.isBlank()) expSql.append(" AND s.grade = ?");
            if (stream != null && !stream.isBlank()) expSql.append(" AND s.stream = ?");

            double feeExpected = 0;
            try (PreparedStatement ps = conn.prepareStatement(expSql.toString())) {
                int idx = 1;
                ps.setLong(idx++, schoolId);
                if (grade != null && !grade.isBlank()) ps.setString(idx++, grade);
                if (stream != null && !stream.isBlank()) ps.setString(idx++, stream);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) feeExpected = rs.getDouble(1);
                }
            }

            // Today's student attendance
            int presentToday = 0, absentToday = 0;
            StringBuilder attSql = new StringBuilder(
                    "SELECT LOWER(TRIM(a.status)) AS st_norm, COUNT(*) AS cnt FROM " + StudentAttendance.TABLE_NAME + " a " +
                            "JOIN " + StudentInfo.TABLE_NAME + " s " +
                            "ON s.registration_no = a.registration_no_id AND s.school_id = a.school_id " +
                            "WHERE a.school_id = ? AND a.date_of_attendance = ?"
            );
            if (grade != null && !grade.isBlank()) attSql.append(" AND s.grade = ?");
            if (stream != null && !stream.isBlank()) attSql.append(" AND s.stream = ?");
            attSql.append(" GROUP BY st_norm");

            try (PreparedStatement ps = conn.prepareStatement(attSql.toString())) {
                int idx = 1;
                ps.setLong(idx++, schoolId);
                ps.setDate(idx++, Date.valueOf(LocalDate.now()));
                if (grade != null && !grade.isBlank()) ps.setString(idx++, grade);
                if (stream != null && !stream.isBlank()) ps.setString(idx++, stream);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String st = rs.getString("st_norm");
                        int cnt = rs.getInt("cnt");
                        if ("present".equals(st) || "late".equals(st)) presentToday += cnt;
                        else if ("absent".equals(st)) absentToday += cnt;
                    }
                }
            }

            List<ActivityItem> activities = loadRecentActivities(conn, schoolId, year, term, grade, stream);
            return new DashboardStats(
                    totalStudents, male, female,
                    totalTeachers, teachersOnLeave, classTeachers,
                    feeCollected, feeExpected,
                    presentToday, absentToday,
                    perGrade, activities
            );
        }
    }

    private List<ActivityItem> loadRecentActivities(
            Connection conn, long schoolId, Integer year, String term, String grade, String stream) throws SQLException {
        List<ActivityItem> items = new ArrayList<>();

        StringBuilder feeSql = new StringBuilder(
                "SELECT f.date_of_payment, f.registration_no_id, f.mode_of_payment, f.amount, f.status " +
                        "FROM " + Fee.TABLE_NAME + " f " +
                        "JOIN " + StudentInfo.TABLE_NAME + " s " +
                        "ON s.registration_no = f.registration_no_id AND s.school_id = f.school_id " +
                        "WHERE f.school_id = ?"
        );
        if (year != null) feeSql.append(" AND f.year = ?");
        if (term != null && !term.isBlank()) feeSql.append(" AND f.term = ?");
        if (grade != null && !grade.isBlank()) feeSql.append(" AND s.grade = ?");
        if (stream != null && !stream.isBlank()) feeSql.append(" AND s.stream = ?");
        feeSql.append(" ORDER BY f.id DESC LIMIT 5");

        try (PreparedStatement ps = conn.prepareStatement(feeSql.toString())) {
            int idx = 1;
            ps.setLong(idx++, schoolId);
            if (year != null) ps.setInt(idx++, year);
            if (term != null && !term.isBlank()) ps.setString(idx++, term);
            if (grade != null && !grade.isBlank()) ps.setString(idx++, grade);
            if (stream != null && !stream.isBlank()) ps.setString(idx++, stream);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date payDate = rs.getDate("date_of_payment");
                    items.add(new ActivityItem(
                            payDate != null ? payDate.toString() : "",
                            "Fee Payment",
                            "Student " + rs.getString("registration_no_id") + " via " + rs.getString("mode_of_payment"),
                            String.format("KES %,.2f (%s)", rs.getDouble("amount"), rs.getString("status"))
                    ));
                }
            }
        }

        StringBuilder leaveSql = new StringBuilder(
                "SELECT l.date_of_leave, l.student_id, l.reason, l.status " +
                        "FROM " + LeaveManagement.TABLE_NAME + " l " +
                        "JOIN " + StudentInfo.TABLE_NAME + " s " +
                        "ON s.registration_no = l.student_id AND s.school_id = l.school_id " +
                        "WHERE l.school_id = ?"
        );
        if (grade != null && !grade.isBlank()) leaveSql.append(" AND s.grade = ?");
        if (stream != null && !stream.isBlank()) leaveSql.append(" AND s.stream = ?");
        leaveSql.append(" ORDER BY l.id DESC LIMIT 5");

        try (PreparedStatement ps = conn.prepareStatement(leaveSql.toString())) {
            int idx = 1;
            ps.setLong(idx++, schoolId);
            if (grade != null && !grade.isBlank()) ps.setString(idx++, grade);
            if (stream != null && !stream.isBlank()) ps.setString(idx++, stream);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date leaveDate = rs.getDate("date_of_leave");
                    items.add(new ActivityItem(
                            leaveDate != null ? leaveDate.toString() : "",
                            "Student Leave",
                            "Student " + rs.getString("student_id") + " (" + rs.getString("reason") + ")",
                            rs.getString("status")
                    ));
                }
            }
        }
        return items;
    }

    private int scalarInt(Connection conn, String sql, long schoolId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, schoolId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private String buildStudentWhere(String grade, String stream) {
        StringBuilder sb = new StringBuilder();
        if (grade != null && !grade.isBlank()) sb.append(" AND grade = ?");
        if (stream != null && !stream.isBlank()) sb.append(" AND stream = ?");
        return sb.toString();
    }

    private int bindStudentParams(PreparedStatement ps, int idx, String grade, String stream) throws SQLException {
        if (grade != null && !grade.isBlank()) ps.setString(idx++, grade);
        if (stream != null && !stream.isBlank()) ps.setString(idx++, stream);
        return idx;
    }
}