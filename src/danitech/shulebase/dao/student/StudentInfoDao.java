package danitech.shulebase.dao.student;

import danitech.shulebase.config.Database;
import danitech.shulebase.dao.core.UsersDao;
import danitech.shulebase.model.core.Users;
import danitech.shulebase.model.student.StudentInfo;
import danitech.shulebase.util.DateHelper;
import danitech.shulebase.util.PasswordHelper;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for {@link StudentInfo} ({@code student_info}).
 */
public class StudentInfoDao {
    private final UsersDao usersDao = new UsersDao();

    public List<StudentInfo> findBySchool(long schoolId) throws SQLException {
        String sql = "SELECT registration_no, assessment_number, school_id, first_name, second_name, surname, " +
                "gender, date_of_birth, date_of_registration, parent_name, grade, stream, phone, email, " +
                "address, parent_portal_user_id, profile_image, class_teacher " +
                "FROM " + StudentInfo.TABLE_NAME + " WHERE school_id = ? ORDER BY registration_no";
        List<StudentInfo> list = new ArrayList<>();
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

    public StudentInfo findByRegNo(long schoolId, String registrationNo) throws SQLException {
        String sql = "SELECT registration_no, assessment_number, school_id, first_name, second_name, surname, " +
                "gender, date_of_birth, date_of_registration, parent_name, grade, stream, phone, email, " +
                "address, parent_portal_user_id, profile_image, class_teacher " +
                "FROM " + StudentInfo.TABLE_NAME + " WHERE school_id = ? AND registration_no = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, schoolId);
            ps.setString(2, registrationNo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public boolean exists(long schoolId, String registrationNo) throws SQLException {
        String sql = "SELECT 1 FROM " + StudentInfo.TABLE_NAME + " WHERE school_id = ? AND registration_no = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, schoolId);
            ps.setString(2, registrationNo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void create(StudentInfo s, String schoolName) throws SQLException {
        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Long parentUserId = ensureParentUser(conn, s, schoolName);
                s.setParentPortalUserId(parentUserId);

                String sql = "INSERT INTO " + StudentInfo.TABLE_NAME +
                        " (registration_no, assessment_number, school_id, first_name, second_name, surname, " +
                        "gender, date_of_birth, date_of_registration, parent_name, grade, stream, phone, email, " +
                        "address, parent_portal_user_id, profile_image, class_teacher) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    bindStudent(ps, s);
                    ps.executeUpdate();
                }

                ensureStudentUser(conn, s, schoolName);
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    public void update(StudentInfo s, String schoolName) throws SQLException {
        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Long parentUserId = ensureParentUser(conn, s, schoolName);
                if (parentUserId != null) {
                    s.setParentPortalUserId(parentUserId);
                }

                String sql = "UPDATE " + StudentInfo.TABLE_NAME +
                        " SET assessment_number = ?, first_name = ?, second_name = ?, surname = ?, " +
                        "gender = ?, date_of_birth = ?, date_of_registration = ?, parent_name = ?, " +
                        "grade = ?, stream = ?, phone = ?, email = ?, address = ?, " +
                        "parent_portal_user_id = ?, class_teacher = ? " +
                        "WHERE school_id = ? AND registration_no = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, emptyToNull(s.getAssessmentNumber()));
                    ps.setString(2, s.getFirstName());
                    ps.setString(3, s.getSecondName() != null ? s.getSecondName() : "");
                    ps.setString(4, s.getSurname());
                    ps.setString(5, s.getGender());
                    ps.setDate(6, DateHelper.toSqlDate(s.getDateOfBirth()));
                    ps.setDate(7, DateHelper.toSqlDate(s.getDateOfRegistration() != null ? s.getDateOfRegistration() : LocalDate.now()));
                    ps.setString(8, s.getParentName());
                    ps.setString(9, s.getGrade());
                    ps.setString(10, s.getStream());
                    ps.setString(11, s.getPhone());
                    ps.setString(12, emptyToNull(s.getEmail()));
                    ps.setString(13, s.getAddress());
                    if (s.getParentPortalUserId() != null) ps.setLong(14, s.getParentPortalUserId());
                    else ps.setNull(14, Types.BIGINT);
                    ps.setString(15, emptyToNull(s.getClassTeacher()));
                    ps.setLong(16, s.getSchoolId());
                    ps.setString(17, s.getRegistrationNo());
                    ps.executeUpdate();
                }

                ensureStudentUser(conn, s, schoolName);
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    public void delete(long schoolId, String registrationNo) throws SQLException {
        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String sql = "DELETE FROM " + StudentInfo.TABLE_NAME + " WHERE school_id = ? AND registration_no = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setLong(1, schoolId);
                    ps.setString(2, registrationNo);
                    ps.executeUpdate();
                }
                usersDao.deleteByRegistrationNo(conn, schoolId, registrationNo, "Student");
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    private Long ensureParentUser(Connection conn, StudentInfo s, String schoolName) throws SQLException {
        String phone = s.getPhone() != null ? s.getPhone().trim() : "";
        if (phone.isEmpty() || "0".equals(phone)) return null;
        Users parent = new Users();
        parent.setUsername(phone);
        parent.setRole("Parent");
        parent.setPassword(PasswordHelper.hashMd5Django(phone));
        parent.setSchoolId(s.getSchoolId());
        parent.setSchoolName(schoolName);
        parent.setRegistrationNo("");
        parent.setEmail(emptyToNull(s.getEmail()));
        parent.setActive(true);
        usersDao.createIfNotExists(conn, parent);
        return parent.getId() > 0 ? parent.getId() : null;
    }

    private void ensureStudentUser(Connection conn, StudentInfo s, String schoolName) throws SQLException {
        if (s.getRegistrationNo() == null || s.getRegistrationNo().isBlank()) return;
        Users user = new Users();
        user.setUsername(s.getRegistrationNo().trim());
        user.setRole("Student");
        user.setPassword(PasswordHelper.hashMd5Django(s.getRegistrationNo().trim()));
        user.setSchoolId(s.getSchoolId());
        user.setSchoolName(schoolName);
        user.setRegistrationNo(s.getRegistrationNo().trim());
        user.setEmail(emptyToNull(s.getEmail()));
        user.setActive(true);
        usersDao.createIfNotExists(conn, user);
    }

    private void bindStudent(PreparedStatement ps, StudentInfo s) throws SQLException {
        ps.setString(1, s.getRegistrationNo());
        ps.setString(2, emptyToNull(s.getAssessmentNumber()));
        ps.setLong(3, s.getSchoolId());
        ps.setString(4, s.getFirstName());
        ps.setString(5, s.getSecondName() != null ? s.getSecondName() : "");
        ps.setString(6, s.getSurname());
        ps.setString(7, s.getGender());
        ps.setDate(8, DateHelper.toSqlDate(s.getDateOfBirth()));
        ps.setDate(9, DateHelper.toSqlDate(s.getDateOfRegistration() != null ? s.getDateOfRegistration() : LocalDate.now()));
        ps.setString(10, s.getParentName());
        ps.setString(11, s.getGrade());
        ps.setString(12, s.getStream());
        ps.setString(13, s.getPhone());
        ps.setString(14, emptyToNull(s.getEmail()));
        ps.setString(15, s.getAddress());
        if (s.getParentPortalUserId() != null) ps.setLong(16, s.getParentPortalUserId());
        else ps.setNull(16, Types.BIGINT);
        ps.setString(17, emptyToNull(s.getProfileImage()));
        ps.setString(18, emptyToNull(s.getClassTeacher()));
    }

    private StudentInfo mapRow(ResultSet rs) throws SQLException {
        StudentInfo s = new StudentInfo();
        s.setRegistrationNo(rs.getString("registration_no"));
        s.setAssessmentNumber(rs.getString("assessment_number"));
        s.setSchoolId(rs.getLong("school_id"));
        s.setFirstName(rs.getString("first_name"));
        s.setSecondName(rs.getString("second_name"));
        s.setSurname(rs.getString("surname"));
        s.setGender(rs.getString("gender"));
        s.setDateOfBirth(DateHelper.getLocalDate(rs, "date_of_birth"));
        s.setDateOfRegistration(DateHelper.getLocalDate(rs, "date_of_registration"));
        s.setParentName(rs.getString("parent_name"));
        s.setGrade(rs.getString("grade"));
        s.setStream(rs.getString("stream"));
        s.setPhone(rs.getString("phone"));
        s.setEmail(rs.getString("email"));
        s.setAddress(rs.getString("address"));
        long ppu = rs.getLong("parent_portal_user_id");
        s.setParentPortalUserId(rs.wasNull() ? null : ppu);
        s.setProfileImage(rs.getString("profile_image"));
        s.setClassTeacher(rs.getString("class_teacher"));
        return s;
    }

    private String emptyToNull(String val) {
        return val == null || val.trim().isEmpty() ? null : val.trim();
    }
}
