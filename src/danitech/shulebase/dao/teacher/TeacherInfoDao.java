package danitech.shulebase.dao.teacher;

import danitech.shulebase.config.Database;
import danitech.shulebase.dao.core.UsersDao;
import danitech.shulebase.model.core.Users;
import danitech.shulebase.model.teacher.TeacherInfo;
import danitech.shulebase.util.DateHelper;
import danitech.shulebase.util.PasswordHelper;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for {@link TeacherInfo} ({@code teacher_info}).
 */
public class TeacherInfoDao {
    private final UsersDao usersDao = new UsersDao();

    public List<TeacherInfo> findBySchool(long schoolId) throws SQLException {
        String sql = "SELECT registration_no, school_id, first_name, second_name, surname, gender, " +
                "date_of_registration, phone, email, address FROM " + TeacherInfo.TABLE_NAME +
                " WHERE school_id = ? ORDER BY registration_no";
        List<TeacherInfo> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, schoolId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public boolean exists(long schoolId, String registrationNo) throws SQLException {
        String sql = "SELECT 1 FROM " + TeacherInfo.TABLE_NAME + " WHERE school_id = ? AND registration_no = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, schoolId);
            ps.setString(2, registrationNo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void create(TeacherInfo t, String schoolName, String username, String rawPassword) throws SQLException {
        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String sql = "INSERT INTO " + TeacherInfo.TABLE_NAME +
                        " (registration_no, school_id, first_name, second_name, surname, gender, " +
                        "date_of_registration, phone, email, address) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, t.getRegistrationNo());
                    ps.setLong(2, t.getSchoolId());
                    ps.setString(3, t.getFirstName());
                    ps.setString(4, t.getSecondName() != null ? t.getSecondName() : "");
                    ps.setString(5, t.getSurname());
                    ps.setString(6, t.getGender());
                    ps.setDate(7, DateHelper.toSqlDate(t.getDateOfRegistration() != null ? t.getDateOfRegistration() : LocalDate.now()));
                    ps.setString(8, t.getPhone());
                    ps.setString(9, t.getEmail());
                    ps.setString(10, t.getAddress() != null ? t.getAddress() : "");
                    ps.executeUpdate();
                }

                String loginUsername = (username != null && !username.isBlank()) ? username.trim() : t.getRegistrationNo();
                String pass = (rawPassword != null && !rawPassword.isBlank()) ? rawPassword : t.getRegistrationNo();
                Users u = new Users();
                u.setUsername(loginUsername);
                u.setPassword(PasswordHelper.hashPbkdf2(pass));
                u.setSchoolId(t.getSchoolId());
                u.setSchoolName(schoolName);
                u.setRole("Teacher");
                u.setRegistrationNo(t.getRegistrationNo());
                u.setEmail(t.getEmail());
                u.setActive(true);
                usersDao.createIfNotExists(conn, u);

                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    public void update(TeacherInfo t) throws SQLException {
        String sql = "UPDATE " + TeacherInfo.TABLE_NAME +
                " SET first_name = ?, second_name = ?, surname = ?, gender = ?, " +
                "date_of_registration = ?, phone = ?, email = ?, address = ? " +
                "WHERE school_id = ? AND registration_no = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, t.getFirstName());
            ps.setString(2, t.getSecondName() != null ? t.getSecondName() : "");
            ps.setString(3, t.getSurname());
            ps.setString(4, t.getGender());
            ps.setDate(5, DateHelper.toSqlDate(t.getDateOfRegistration() != null ? t.getDateOfRegistration() : LocalDate.now()));
            ps.setString(6, t.getPhone());
            ps.setString(7, t.getEmail());
            ps.setString(8, t.getAddress() != null ? t.getAddress() : "");
            ps.setLong(9, t.getSchoolId());
            ps.setString(10, t.getRegistrationNo());
            ps.executeUpdate();
        }
    }

    public void delete(long schoolId, String registrationNo) throws SQLException {
        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try {
                usersDao.deleteByRegistrationNo(conn, schoolId, registrationNo, "Teacher");
                String sql = "DELETE FROM " + TeacherInfo.TABLE_NAME + " WHERE school_id = ? AND registration_no = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setLong(1, schoolId);
                    ps.setString(2, registrationNo);
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    private TeacherInfo mapRow(ResultSet rs) throws SQLException {
        TeacherInfo t = new TeacherInfo();
        t.setRegistrationNo(rs.getString("registration_no"));
        t.setSchoolId(rs.getLong("school_id"));
        t.setFirstName(rs.getString("first_name"));
        t.setSecondName(rs.getString("second_name"));
        t.setSurname(rs.getString("surname"));
        t.setGender(rs.getString("gender"));
        t.setDateOfRegistration(DateHelper.getLocalDate(rs, "date_of_registration"));
        t.setPhone(rs.getString("phone"));
        t.setEmail(rs.getString("email"));
        t.setAddress(rs.getString("address"));
        return t;
    }
}
