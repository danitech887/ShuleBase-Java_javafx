package danitech.shulebase.dao.teacher;

import danitech.shulebase.config.Database;
import danitech.shulebase.model.teacher.TeacherInfo;
import danitech.shulebase.model.teacher.TeachingProgress;
import danitech.shulebase.model.teacher.TeachingTarget;
import danitech.shulebase.util.DateHelper;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for {@link TeachingTarget} ({@code teaching_targets}) and {@link TeachingProgress} ({@code teaching_progress}).
 */
public class TeachingProgressDao {
    public record ProgressDetail(TeachingProgress progress, String teacherName) {}
    public record TargetDetail(TeachingTarget target, String teacherName) {}

    public List<ProgressDetail> findProgress(long schoolId, String term, String teacherRegNo) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT p.id, p.registration_no, p.school_id, p.grade, p.stream, p.subject, p.term, p.year, " +
                        "p.topic, p.sub_topic, p.status, p.date_of_teaching, p.date_finished, " +
                        "t.first_name, t.surname " +
                        "FROM " + TeachingProgress.TABLE_NAME + " p " +
                        "JOIN " + TeacherInfo.TABLE_NAME + " t ON t.registration_no = p.registration_no " +
                        "WHERE p.school_id = ?"
        );
        if (term != null && !term.isBlank()) sql.append(" AND p.term = ?");
        if (teacherRegNo != null && !teacherRegNo.isBlank()) sql.append(" AND p.registration_no = ?");
        sql.append(" ORDER BY p.date_of_teaching DESC NULLS LAST, p.id DESC");

        List<ProgressDetail> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            ps.setLong(idx++, schoolId);
            if (term != null && !term.isBlank()) ps.setString(idx++, term);
            if (teacherRegNo != null && !teacherRegNo.isBlank()) ps.setString(idx++, teacherRegNo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TeachingProgress p = new TeachingProgress();
                    p.setId(rs.getLong("id"));
                    p.setRegistrationNo(rs.getString("registration_no"));
                    p.setSchoolId(rs.getLong("school_id"));
                    p.setGrade(rs.getString("grade"));
                    p.setStream(rs.getString("stream"));
                    p.setSubject(rs.getString("subject"));
                    p.setTerm(rs.getString("term"));
                    p.setYear(rs.getInt("year"));
                    p.setTopic(rs.getString("topic"));
                    p.setSubTopic(rs.getString("sub_topic"));
                    p.setStatus(rs.getString("status"));
                    p.setDateOfTeaching(DateHelper.getLocalDateTime(rs, "date_of_teaching"));
                    p.setDateFinished(DateHelper.getLocalDate(rs, "date_finished"));
                    list.add(new ProgressDetail(p, rs.getString("first_name") + " " + rs.getString("surname")));
                }
            }
        }
        return list;
    }

    public TeachingProgress saveProgress(TeachingProgress p) throws SQLException {
        if (p.getId() > 0) {
            String sql = "UPDATE " + TeachingProgress.TABLE_NAME +
                    " SET grade = ?, stream = ?, subject = ?, term = ?, year = ?, topic = ?, sub_topic = ?, " +
                    "status = ?, date_finished = ? WHERE id = ? AND school_id = ?";
            try (Connection conn = Database.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, p.getGrade());
                ps.setString(2, p.getStream());
                ps.setString(3, p.getSubject());
                ps.setString(4, p.getTerm());
                ps.setInt(5, p.getYear());
                ps.setString(6, p.getTopic());
                ps.setString(7, p.getSubTopic());
                ps.setString(8, p.getStatus());
                ps.setDate(9, DateHelper.toSqlDate(p.getDateFinished()));
                ps.setLong(10, p.getId());
                ps.setLong(11, p.getSchoolId());
                ps.executeUpdate();
            }
            return p;
        }
        String sql = "INSERT INTO " + TeachingProgress.TABLE_NAME +
                " (registration_no, school_id, grade, stream, subject, term, year, topic, sub_topic, status, date_of_teaching, date_finished) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getRegistrationNo());
            ps.setLong(2, p.getSchoolId());
            ps.setString(3, p.getGrade());
            ps.setString(4, p.getStream());
            ps.setString(5, p.getSubject());
            ps.setString(6, p.getTerm());
            ps.setInt(7, p.getYear());
            ps.setString(8, p.getTopic());
            ps.setString(9, p.getSubTopic());
            ps.setString(10, p.getStatus() != null ? p.getStatus() : "Ongoing");
            ps.setDate(11, DateHelper.toSqlDate(p.getDateFinished()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) p.setId(keys.getLong(1));
            }
        }
        return p;
    }

    public void deleteProgress(long id, long schoolId) throws SQLException {
        String sql = "DELETE FROM " + TeachingProgress.TABLE_NAME + " WHERE id = ? AND school_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.setLong(2, schoolId);
            ps.executeUpdate();
        }
    }

    public List<TargetDetail> findTargets(long schoolId, String term) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT tg.id, tg.school_id, tg.teacher_id, tg.grade, tg.stream, tg.subject, tg.total_topics, " +
                        "tg.term, tg.year, t.first_name, t.surname " +
                        "FROM " + TeachingTarget.TABLE_NAME + " tg " +
                        "JOIN " + TeacherInfo.TABLE_NAME + " t ON t.registration_no = tg.teacher_id " +
                        "WHERE tg.school_id = ?"
        );
        if (term != null && !term.isBlank()) sql.append(" AND tg.term = ?");
        sql.append(" ORDER BY t.first_name, tg.grade, tg.subject");

        List<TargetDetail> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setLong(1, schoolId);
            if (term != null && !term.isBlank()) ps.setString(2, term);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TeachingTarget tg = new TeachingTarget();
                    tg.setId(rs.getLong("id"));
                    tg.setSchoolId(rs.getLong("school_id"));
                    tg.setTeacherId(rs.getString("teacher_id"));
                    tg.setGrade(rs.getString("grade"));
                    tg.setStream(rs.getString("stream"));
                    tg.setSubject(rs.getString("subject"));
                    tg.setTotalTopics(rs.getInt("total_topics"));
                    tg.setTerm(rs.getString("term"));
                    tg.setYear(rs.getInt("year"));
                    list.add(new TargetDetail(tg, rs.getString("first_name") + " " + rs.getString("surname")));
                }
            }
        }
        return list;
    }

    public void saveTarget(TeachingTarget tg) throws SQLException {
        String sql = "INSERT INTO " + TeachingTarget.TABLE_NAME +
                " (school_id, teacher_id, grade, stream, subject, total_topics, term, year) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON CONFLICT (teacher_id, grade, stream, subject, term, year) DO UPDATE SET total_topics = EXCLUDED.total_topics";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, tg.getSchoolId());
            ps.setString(2, tg.getTeacherId());
            ps.setString(3, tg.getGrade());
            ps.setString(4, tg.getStream());
            ps.setString(5, tg.getSubject());
            ps.setInt(6, tg.getTotalTopics());
            ps.setString(7, tg.getTerm());
            ps.setInt(8, tg.getYear());
            ps.executeUpdate();
        }
    }
}
