package danitech.shulebase.controller.student;

import danitech.shulebase.config.Database;
import danitech.shulebase.model.student.Fee;
import danitech.shulebase.model.student.GradeFeeConfig;
import danitech.shulebase.model.student.LeaveManagement;
import danitech.shulebase.model.student.StudentAttendance;
import danitech.shulebase.model.student.StudentInfo;
import danitech.shulebase.session.Sessions;
import danitech.shulebase.util.AlertHelper;
import danitech.shulebase.view.student.MainStudentView;
import danitech.shulebase.view.student.MainStudentView.StudentAction;
import danitech.shulebase.view.student.MainStudentView.StudentActivityRow;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class MainStudentController {
    private final MainStudentView view;
    private Consumer<StudentAction> onNavigate;

    public MainStudentController(MainStudentView view) {
        this.view = view;
        bindEvents();
        refreshStats();
    }

    private void bindEvents() {
        view.setOnRefresh(this::refreshStats);
        view.setOnNavigate(action -> {
            if (onNavigate != null) {
                onNavigate.accept(action);
            }
        });
    }

    public void setSelectedStudent(String summary) {
        view.setSelectedStudentText(summary);
    }

    public void refreshStats() {
        long schoolId = Sessions.getSchoolId();
        if (schoolId <= 0) {
            return;
        }

        try (Connection conn = Database.getConnection()) {
            loadLearnerStats(conn, schoolId);
            loadFeeStats(conn, schoolId);
            loadAttendanceStats(conn, schoolId);
            loadLeaveStats(conn, schoolId);
            loadRecentActivity(conn, schoolId);
        } catch (SQLException ex) {
            AlertHelper.error("Student Dashboard Error", "Failed to load student dashboard metrics: " + ex.getMessage());
        }
    }

    private void loadLearnerStats(Connection conn, long schoolId) throws SQLException {
        int total = 0;
        int male = 0;
        int female = 0;

        String sql = "SELECT LOWER(TRIM(COALESCE(gender, ''))) AS g, COUNT(*) AS cnt " +
                "FROM " + StudentInfo.TABLE_NAME + " WHERE school_id = ? GROUP BY g";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, schoolId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String g = rs.getString("g");
                    int cnt = rs.getInt("cnt");
                    total += cnt;
                    if ("male".equals(g) || "m".equals(g)) male += cnt;
                    else if ("female".equals(g) || "f".equals(g)) female += cnt;
                }
            }
        }
        view.setLearnerStats(total, male, female);
    }

    private void loadFeeStats(Connection conn, long schoolId) throws SQLException {
        double collected = 0.0;
        String collectedSql = "SELECT COALESCE(SUM(amount), 0) FROM " + Fee.TABLE_NAME +
                " WHERE school_id = ? AND LOWER(TRIM(COALESCE(status, ''))) = 'confirmed'";
        try (PreparedStatement ps = conn.prepareStatement(collectedSql)) {
            ps.setLong(1, schoolId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) collected = rs.getDouble(1);
            }
        }

        double expected = 0.0;
        String expectedSql = "SELECT COALESCE(SUM(g.expected_fee), 0) FROM " + StudentInfo.TABLE_NAME + " s " +
                "LEFT JOIN " + GradeFeeConfig.TABLE_NAME + " g " +
                "ON g.school_id = s.school_id AND g.grade = s.grade " +
                "WHERE s.school_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(expectedSql)) {
            ps.setLong(1, schoolId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) expected = rs.getDouble(1);
            }
        }

        view.setFeeStats(collected, expected);
    }

    private void loadAttendanceStats(Connection conn, long schoolId) throws SQLException {
        int present = 0;
        int absent = 0;

        String sql = "SELECT LOWER(TRIM(COALESCE(status, ''))) AS st, COUNT(*) AS cnt " +
                "FROM " + StudentAttendance.TABLE_NAME +
                " WHERE school_id = ? AND date_of_attendance = ? GROUP BY st";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, schoolId);
            ps.setDate(2, Date.valueOf(LocalDate.now()));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String st = rs.getString("st");
                    int cnt = rs.getInt("cnt");
                    if ("present".equals(st) || "late".equals(st)) present += cnt;
                    else if ("absent".equals(st)) absent += cnt;
                }
            }
        }

        int marked = present + absent;
        double rate = marked <= 0 ? 0.0 : (present * 100.0) / marked;
        view.setAttendanceStats(rate, present, absent);
    }

    private void loadLeaveStats(Connection conn, long schoolId) throws SQLException {
        int activeOut = 0;
        String activeSql = "SELECT COUNT(DISTINCT student_id) FROM " + LeaveManagement.TABLE_NAME +
                " WHERE school_id = ? AND LOWER(TRIM(COALESCE(status, ''))) = 'approved' " +
                "AND CURRENT_DATE BETWEEN date_of_leave AND COALESCE(return_date, date_of_leave)";
        try (PreparedStatement ps = conn.prepareStatement(activeSql)) {
            ps.setLong(1, schoolId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) activeOut = rs.getInt(1);
            }
        }

        int pending = 0;
        String pendingSql = "SELECT COUNT(*) FROM " + LeaveManagement.TABLE_NAME +
                " WHERE school_id = ? AND LOWER(TRIM(COALESCE(status, ''))) = 'pending'";
        try (PreparedStatement ps = conn.prepareStatement(pendingSql)) {
            ps.setLong(1, schoolId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) pending = rs.getInt(1);
            }
        }

        view.setLeaveStats(activeOut, pending);
    }

    private void loadRecentActivity(Connection conn, long schoolId) throws SQLException {
        List<StudentActivityRow> rows = new ArrayList<>();

        String feeSql = "SELECT f.date_of_payment, f.registration_no_id, " +
                "TRIM(CONCAT_WS(' ', s.first_name, s.second_name, s.surname)) AS full_name, " +
                "f.mode_of_payment, f.amount, f.status " +
                "FROM " + Fee.TABLE_NAME + " f " +
                "LEFT JOIN " + StudentInfo.TABLE_NAME + " s " +
                "ON s.registration_no = f.registration_no_id AND s.school_id = f.school_id " +
                "WHERE f.school_id = ? ORDER BY f.id DESC LIMIT 5";
        try (PreparedStatement ps = conn.prepareStatement(feeSql)) {
            ps.setLong(1, schoolId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date d = rs.getDate("date_of_payment");
                    String regNo = rs.getString("registration_no_id");
                    String name = rs.getString("full_name");
                    String displayStudent = (name != null && !name.isBlank()) ? regNo + " — " + name : regNo;
                    rows.add(new StudentActivityRow(
                            d != null ? d.toString() : "",
                            "Fees",
                            displayStudent,
                            String.format("KES %,.2f • %s (%s)",
                                    rs.getDouble("amount"),
                                    rs.getString("mode_of_payment"),
                                    rs.getString("status"))
                    ));
                }
            }
        }

        String leaveSql = "SELECT l.date_of_leave, l.student_id, " +
                "TRIM(CONCAT_WS(' ', s.first_name, s.second_name, s.surname)) AS full_name, " +
                "l.reason, l.status " +
                "FROM " + LeaveManagement.TABLE_NAME + " l " +
                "LEFT JOIN " + StudentInfo.TABLE_NAME + " s " +
                "ON s.registration_no = l.student_id AND s.school_id = l.school_id " +
                "WHERE l.school_id = ? ORDER BY l.id DESC LIMIT 5";
        try (PreparedStatement ps = conn.prepareStatement(leaveSql)) {
            ps.setLong(1, schoolId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date d = rs.getDate("date_of_leave");
                    String regNo = rs.getString("student_id");
                    String name = rs.getString("full_name");
                    String displayStudent = (name != null && !name.isBlank()) ? regNo + " — " + name : regNo;
                    rows.add(new StudentActivityRow(
                            d != null ? d.toString() : "",
                            "Leave",
                            displayStudent,
                            rs.getString("reason") + " (" + rs.getString("status") + ")"
                    ));
                }
            }
        }

        ObservableList<StudentActivityRow> obs = FXCollections.observableArrayList(rows);
        view.setActivities(obs);
    }

    public void setOnNavigate(Consumer<StudentAction> onNavigate) {
        this.onNavigate = onNavigate;
    }
}