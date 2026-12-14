package danitech.shulebase.dao.transport;

import danitech.shulebase.config.Database;
import danitech.shulebase.model.student.StudentInfo;
import danitech.shulebase.model.transport.Route;
import danitech.shulebase.model.transport.RouteStop;
import danitech.shulebase.model.transport.StudentTransportAssignment;
import danitech.shulebase.model.transport.TransportBoardingLog;
import danitech.shulebase.model.transport.TransportVehicle;
import danitech.shulebase.util.DateHelper;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for {@link TransportVehicle}, {@link Route}, {@link RouteStop},
 * {@link StudentTransportAssignment}, and {@link TransportBoardingLog}.
 */
public class TransportDao {
    public List<TransportVehicle> findVehicles(long schoolId) throws SQLException {
        String sql = "SELECT id, school_id, registration_number, vehicle_type, capacity, driver_name, " +
                "driver_phone, attendant_name, attendant_phone, status, created_at " +
                "FROM " + TransportVehicle.TABLE_NAME + " WHERE school_id = ? ORDER BY registration_number";
        List<TransportVehicle> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, schoolId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TransportVehicle v = new TransportVehicle();
                    v.setId(rs.getLong("id"));
                    v.setSchoolId(rs.getLong("school_id"));
                    v.setRegistrationNumber(rs.getString("registration_number"));
                    v.setVehicleType(rs.getString("vehicle_type"));
                    v.setCapacity(rs.getInt("capacity"));
                    v.setDriverName(rs.getString("driver_name"));
                    v.setDriverPhone(rs.getString("driver_phone"));
                    v.setAttendantName(rs.getString("attendant_name"));
                    v.setAttendantPhone(rs.getString("attendant_phone"));
                    v.setStatus(rs.getString("status"));
                    v.setCreatedAt(DateHelper.getLocalDateTime(rs, "created_at"));
                    list.add(v);
                }
            }
        }
        return list;
    }

    public TransportVehicle saveVehicle(TransportVehicle v) throws SQLException {
        if (v.getId() > 0) {
            String sql = "UPDATE " + TransportVehicle.TABLE_NAME +
                    " SET registration_number = ?, vehicle_type = ?, capacity = ?, driver_name = ?, " +
                    "driver_phone = ?, attendant_name = ?, attendant_phone = ?, status = ? " +
                    "WHERE id = ? AND school_id = ?";
            try (Connection conn = Database.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, v.getRegistrationNumber());
                ps.setString(2, v.getVehicleType());
                ps.setInt(3, v.getCapacity());
                ps.setString(4, v.getDriverName());
                ps.setString(5, v.getDriverPhone());
                ps.setString(6, v.getAttendantName());
                ps.setString(7, v.getAttendantPhone());
                ps.setString(8, v.getStatus());
                ps.setLong(9, v.getId());
                ps.setLong(10, v.getSchoolId());
                ps.executeUpdate();
            }
            return v;
        }
        String sql = "INSERT INTO " + TransportVehicle.TABLE_NAME +
                " (school_id, registration_number, vehicle_type, capacity, driver_name, driver_phone, " +
                "attendant_name, attendant_phone, status, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, NOW())";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, v.getSchoolId());
            ps.setString(2, v.getRegistrationNumber());
            ps.setString(3, v.getVehicleType());
            ps.setInt(4, v.getCapacity());
            ps.setString(5, v.getDriverName());
            ps.setString(6, v.getDriverPhone());
            ps.setString(7, v.getAttendantName());
            ps.setString(8, v.getAttendantPhone());
            ps.setString(9, v.getStatus() != null ? v.getStatus() : "active");
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) v.setId(keys.getLong(1));
            }
        }
        return v;
    }

    public void deleteVehicle(long id, long schoolId) throws SQLException {
        String sql = "DELETE FROM " + TransportVehicle.TABLE_NAME + " WHERE id = ? AND school_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.setLong(2, schoolId);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Vehicle was not found for this school.");
            }
        }
    }

    public List<Route> findRoutes(long schoolId) throws SQLException {
        String sql = "SELECT r.id, r.school_id, r.name, r.code, r.vehicle_id, r.descriptions, r.is_active, " +
                "v.registration_number, COALESCE(v.capacity, 0) AS capacity, " +
                "(SELECT COUNT(*) FROM " + StudentTransportAssignment.TABLE_NAME + " a " +
                "WHERE a.route_id = r.id AND a.school_id = r.school_id AND a.is_active = true) AS active_count " +
                "FROM " + Route.TABLE_NAME + " r " +
                "LEFT JOIN " + TransportVehicle.TABLE_NAME + " v ON v.id = r.vehicle_id AND v.school_id = r.school_id " +
                "WHERE r.school_id = ? ORDER BY r.code";
        List<Route> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, schoolId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Route r = new Route();
                    r.setId(rs.getLong("id"));
                    long sid = rs.getLong("school_id");
                    r.setSchoolId(rs.wasNull() ? null : sid);
                    r.setName(rs.getString("name"));
                    r.setCode(rs.getString("code"));
                    long vid = rs.getLong("vehicle_id");
                    r.setVehicleId(rs.wasNull() ? null : vid);
                    r.setDescriptions(rs.getString("descriptions"));
                    r.setActive(rs.getBoolean("is_active"));
                    r.setVehicleRegNo(rs.getString("registration_number"));
                    r.setVehicleCapacity(rs.getInt("capacity"));
                    r.setActiveStudentsCount(rs.getInt("active_count"));
                    list.add(r);
                }
            }
        }
        return list;
    }

    public Route saveRoute(Route r, long schoolId) throws SQLException {
        requireSchoolId(schoolId);
        requireVehicleInSchool(r.getVehicleId(), schoolId);
        r.setSchoolId(schoolId);
        if (r.getId() > 0) {
            String sql = "UPDATE " + Route.TABLE_NAME +
                    " SET name = ?, code = ?, vehicle_id = ?, descriptions = ?, is_active = ? " +
                    "WHERE id = ? AND school_id = ?";
            try (Connection conn = Database.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, r.getName());
                ps.setString(2, r.getCode());
                if (r.getVehicleId() != null) ps.setLong(3, r.getVehicleId());
                else ps.setNull(3, Types.BIGINT);
                ps.setString(4, r.getDescriptions());
                ps.setBoolean(5, r.isActive());
                ps.setLong(6, r.getId());
                ps.setLong(7, schoolId);
                ps.executeUpdate();
            }
            return r;
        }
        String sql = "INSERT INTO " + Route.TABLE_NAME +
                " (school_id, name, code, vehicle_id, descriptions, is_active) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, schoolId);
            ps.setString(2, r.getName());
            ps.setString(3, r.getCode());
            if (r.getVehicleId() != null) ps.setLong(4, r.getVehicleId());
            else ps.setNull(4, Types.BIGINT);
            ps.setString(5, r.getDescriptions());
            ps.setBoolean(6, r.isActive());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) r.setId(keys.getLong(1));
            }
        }
        return r;
    }

    public void deleteRoute(long id, long schoolId) throws SQLException {
        requireSchoolId(schoolId);
        String sql = "DELETE FROM " + Route.TABLE_NAME + " WHERE id = ? AND school_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.setLong(2, schoolId);
            ps.executeUpdate();
        }
    }

    public List<RouteStop> findStops(long schoolId, long routeId) throws SQLException {
        requireSchoolId(schoolId);
        if (routeId <= 0) throw new IllegalArgumentException("A route must be selected.");
        String sql = "SELECT s.id, s.route_id, s.name, s.stop_order, s.morning_pickup_time, s.afternoon_dropoff_time, " +
                "s.term_fee_two_way, s.term_fee_one_way, r.name AS route_name " +
                "FROM " + RouteStop.TABLE_NAME + " s " +
                "JOIN " + Route.TABLE_NAME + " r ON r.id = s.route_id " +
                "WHERE r.school_id = ? AND s.route_id = ? " +
                "ORDER BY s.route_id, s.stop_order";
        List<RouteStop> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, schoolId);
            ps.setLong(2, routeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RouteStop s = new RouteStop();
                    s.setId(rs.getLong("id"));
                    s.setRouteId(rs.getLong("route_id"));
                    s.setName(rs.getString("name"));
                    s.setStopOrder(rs.getInt("stop_order"));
                    s.setMorningPickupTime(DateHelper.getLocalTime(rs, "morning_pickup_time"));
                    s.setAfternoonDropoffTime(DateHelper.getLocalTime(rs, "afternoon_dropoff_time"));
                    s.setTermFeeTwoWay(rs.getBigDecimal("term_fee_two_way"));
                    s.setTermFeeOneWay(rs.getBigDecimal("term_fee_one_way"));
                    s.setRouteName(rs.getString("route_name"));
                    list.add(s);
                }
            }
        }
        return list;
    }

    public RouteStop saveStop(RouteStop s, long schoolId) throws SQLException {
        requireSchoolId(schoolId);
        requireRouteInSchool(s.getRouteId(), schoolId);
        if (s.getId() > 0) {
            String sql = "UPDATE " + RouteStop.TABLE_NAME +
                    " SET route_id = ?, name = ?, stop_order = ?, morning_pickup_time = ?, afternoon_dropoff_time = ?, " +
                    "term_fee_two_way = ?, term_fee_one_way = ? WHERE id = ? AND EXISTS (SELECT 1 FROM " +
                    Route.TABLE_NAME + " r WHERE r.id = " + RouteStop.TABLE_NAME + ".route_id AND r.school_id = ?)";
            try (Connection conn = Database.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setLong(1, s.getRouteId());
                ps.setString(2, s.getName());
                ps.setInt(3, s.getStopOrder());
                ps.setTime(4, Time.valueOf(s.getMorningPickupTime()));
                ps.setTime(5, Time.valueOf(s.getAfternoonDropoffTime()));
                ps.setBigDecimal(6, s.getTermFeeTwoWay());
                ps.setBigDecimal(7, s.getTermFeeOneWay());
                ps.setLong(8, s.getId());
                ps.setLong(9, schoolId);
                ps.executeUpdate();
            }
            return s;
        }
        String sql = "INSERT INTO " + RouteStop.TABLE_NAME +
                " (route_id, name, stop_order, morning_pickup_time, afternoon_dropoff_time, term_fee_two_way, term_fee_one_way) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, s.getRouteId());
            ps.setString(2, s.getName());
            ps.setInt(3, s.getStopOrder());
            ps.setTime(4, Time.valueOf(s.getMorningPickupTime()));
            ps.setTime(5, Time.valueOf(s.getAfternoonDropoffTime()));
            ps.setBigDecimal(6, s.getTermFeeTwoWay());
            ps.setBigDecimal(7, s.getTermFeeOneWay());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) s.setId(keys.getLong(1));
            }
        }
        return s;
    }

    public void deleteStop(long id, long schoolId) throws SQLException {
        requireSchoolId(schoolId);
        String sql = "DELETE FROM " + RouteStop.TABLE_NAME + " s WHERE s.id = ? AND EXISTS (SELECT 1 FROM " +
                Route.TABLE_NAME + " r WHERE r.id = s.route_id AND r.school_id = ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.setLong(2, schoolId);
            ps.executeUpdate();
        }
    }

    private void requireVehicleInSchool(Long vehicleId, long schoolId) throws SQLException {
        if (vehicleId == null) return;
        String sql = "SELECT 1 FROM " + TransportVehicle.TABLE_NAME + " WHERE id = ? AND school_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, vehicleId);
            ps.setLong(2, schoolId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("Selected vehicle does not belong to this school.");
            }
        }
    }

    private void requireRouteInSchool(long routeId, long schoolId) throws SQLException {
        String sql = "SELECT 1 FROM " + Route.TABLE_NAME + " WHERE id = ? AND school_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, routeId);
            ps.setLong(2, schoolId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("Selected route does not belong to this school.");
            }
        }
    }

    private void requireSchoolId(long schoolId) {
        if (schoolId <= 0) throw new IllegalArgumentException("A valid school is required.");
    }

    public List<StudentTransportAssignment> findAssignments(long schoolId) throws SQLException {
        String sql = "SELECT a.id, a.school_id, a.student_id, a.route_id, a.stop_id, a.trip_type, a.term, " +
                "a.academic_year, a.agreed_fee, a.is_active, a.assigned_date, " +
                "s.first_name, s.surname, r.name AS route_name, st.name AS stop_name " +
                "FROM " + StudentTransportAssignment.TABLE_NAME + " a " +
                "JOIN " + StudentInfo.TABLE_NAME + " s ON s.registration_no = a.student_id AND s.school_id = a.school_id " +
                "JOIN " + Route.TABLE_NAME + " r ON r.id = a.route_id AND r.school_id = a.school_id " +
                "JOIN " + RouteStop.TABLE_NAME + " st ON st.id = a.stop_id AND st.route_id = r.id " +
                "WHERE a.school_id = ? ORDER BY a.assigned_date DESC, a.id DESC";
        List<StudentTransportAssignment> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, schoolId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    StudentTransportAssignment a = new StudentTransportAssignment();
                    a.setId(rs.getLong("id"));
                    a.setSchoolId(rs.getLong("school_id"));
                    a.setStudentId(rs.getString("student_id"));
                    a.setRouteId(rs.getLong("route_id"));
                    a.setStopId(rs.getLong("stop_id"));
                    a.setTripType(rs.getString("trip_type"));
                    a.setTerm(rs.getString("term"));
                    a.setAcademicYear(rs.getInt("academic_year"));
                    a.setAgreedFee(rs.getBigDecimal("agreed_fee"));
                    a.setActive(rs.getBoolean("is_active"));
                    a.setAssignedDate(DateHelper.getLocalDate(rs, "assigned_date"));
                    a.setStudentName(rs.getString("first_name") + " " + rs.getString("surname"));
                    a.setRouteName(rs.getString("route_name"));
                    a.setStopName(rs.getString("stop_name"));
                    list.add(a);
                }
            }
        }
        return list;
    }

    public StudentTransportAssignment saveAssignment(StudentTransportAssignment a) throws SQLException {
        requireSchoolId(a.getSchoolId());
        requireAssignmentReferences(a);
        String sql = "INSERT INTO " + StudentTransportAssignment.TABLE_NAME +
                " (school_id, student_id, route_id, stop_id, trip_type, term, academic_year, agreed_fee, is_active, assigned_date) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, a.getSchoolId());
            ps.setString(2, a.getStudentId());
            ps.setLong(3, a.getRouteId());
            ps.setLong(4, a.getStopId());
            ps.setString(5, a.getTripType());
            ps.setString(6, a.getTerm());
            ps.setInt(7, a.getAcademicYear());
            ps.setBigDecimal(8, a.getAgreedFee());
            ps.setBoolean(9, a.isActive());
            ps.setDate(10, DateHelper.toSqlDate(a.getAssignedDate() != null ? a.getAssignedDate() : LocalDate.now()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) a.setId(keys.getLong(1));
            }
        }
        return a;
    }

    public void deleteAssignment(long id, long schoolId) throws SQLException {
        String sql = "DELETE FROM " + StudentTransportAssignment.TABLE_NAME + " WHERE id = ? AND school_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.setLong(2, schoolId);
            ps.executeUpdate();
        }
    }

    public void updateAssignmentStatus(long id, long schoolId, boolean active) throws SQLException {
        requireSchoolId(schoolId);
        String sql = "UPDATE " + StudentTransportAssignment.TABLE_NAME +
                " SET is_active = ? WHERE id = ? AND school_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, active);
            ps.setLong(2, id);
            ps.setLong(3, schoolId);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Transport assignment was not found for this school.");
            }
        }
    }

    public List<TransportBoardingLog> findBoardingLogs(long schoolId) throws SQLException {
        String sql = "SELECT l.id, l.school_id, l.date, l.session, l.route_id, l.student_id, l.status, " +
                "l.logged_by_id, l.logged_at, l.remarks, r.name AS route_name, s.first_name, s.surname " +
                "FROM " + TransportBoardingLog.TABLE_NAME + " l " +
                "JOIN " + Route.TABLE_NAME + " r ON r.id = l.route_id AND r.school_id = l.school_id " +
                "JOIN " + StudentInfo.TABLE_NAME + " s ON s.registration_no = l.student_id AND s.school_id = l.school_id " +
                "WHERE l.school_id = ? ORDER BY l.date DESC, l.logged_at DESC";
        List<TransportBoardingLog> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, schoolId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TransportBoardingLog l = new TransportBoardingLog();
                    l.setId(rs.getLong("id"));
                    l.setSchoolId(rs.getLong("school_id"));
                    l.setDate(DateHelper.getLocalDate(rs, "date"));
                    l.setSession(rs.getString("session"));
                    l.setRouteId(rs.getLong("route_id"));
                    l.setStudentId(rs.getString("student_id"));
                    l.setStatus(rs.getString("status"));
                    long lb = rs.getLong("logged_by_id");
                    l.setLoggedById(rs.wasNull() ? null : lb);
                    l.setLoggedAt(DateHelper.getLocalDateTime(rs, "logged_at"));
                    l.setRemarks(rs.getString("remarks"));
                    l.setRouteName(rs.getString("route_name"));
                    l.setStudentName(rs.getString("first_name") + " " + rs.getString("surname"));
                    list.add(l);
                }
            }
        }
        return list;
    }

    public void saveBoardingLog(TransportBoardingLog l) throws SQLException {
        requireSchoolId(l.getSchoolId());
        requireStudentAndRouteInSchool(l.getStudentId(), l.getRouteId(), l.getSchoolId());
        String sql = "INSERT INTO " + TransportBoardingLog.TABLE_NAME +
                " (school_id, date, session, route_id, student_id, status, logged_by_id, logged_at, remarks) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, NOW(), ?) " +
                "ON CONFLICT (date, session, student_id) DO UPDATE SET " +
                "status = EXCLUDED.status, remarks = EXCLUDED.remarks, logged_at = NOW() " +
                "WHERE " + TransportBoardingLog.TABLE_NAME + ".school_id = EXCLUDED.school_id";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, l.getSchoolId());
            ps.setDate(2, DateHelper.toSqlDate(l.getDate() != null ? l.getDate() : LocalDate.now()));
            ps.setString(3, l.getSession());
            ps.setLong(4, l.getRouteId());
            ps.setString(5, l.getStudentId());
            ps.setString(6, l.getStatus());
            if (l.getLoggedById() != null) ps.setLong(7, l.getLoggedById());
            else ps.setNull(7, Types.BIGINT);
            ps.setString(8, l.getRemarks() != null ? l.getRemarks() : "");
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Boarding log could not be saved for this school.");
            }
        }
    }

    public void deleteBoardingLog(long id, long schoolId) throws SQLException {
        requireSchoolId(schoolId);
        String sql = "DELETE FROM " + TransportBoardingLog.TABLE_NAME + " WHERE id = ? AND school_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.setLong(2, schoolId);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Boarding log was not found for this school.");
            }
        }
    }

    private void requireAssignmentReferences(StudentTransportAssignment assignment) throws SQLException {
        String sql = "SELECT 1 FROM " + StudentInfo.TABLE_NAME + " s " +
                "JOIN " + Route.TABLE_NAME + " r ON r.school_id = s.school_id " +
                "JOIN " + RouteStop.TABLE_NAME + " st ON st.route_id = r.id " +
                "WHERE s.registration_no = ? AND s.school_id = ? AND r.id = ? AND st.id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, assignment.getStudentId());
            ps.setLong(2, assignment.getSchoolId());
            ps.setLong(3, assignment.getRouteId());
            ps.setLong(4, assignment.getStopId());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("Student, route, and stop must belong to this school.");
            }
        }
    }

    private void requireStudentAndRouteInSchool(String studentId, long routeId, long schoolId) throws SQLException {
        String sql = "SELECT 1 FROM " + StudentInfo.TABLE_NAME + " s " +
                "JOIN " + Route.TABLE_NAME + " r ON r.school_id = s.school_id " +
                "WHERE s.registration_no = ? AND s.school_id = ? AND r.id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            ps.setLong(2, schoolId);
            ps.setLong(3, routeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("Student and route must belong to this school.");
            }
        }
    }
}
