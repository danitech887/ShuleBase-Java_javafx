package danitech.shulebase.dao.student;

import danitech.shulebase.config.Database;
import danitech.shulebase.model.core.LearningArea;
import danitech.shulebase.model.student.LearnerCompetency;
import danitech.shulebase.model.student.LearningAreaMark;
import danitech.shulebase.model.student.ReportCardComment;
import danitech.shulebase.model.student.Strand;
import danitech.shulebase.model.student.SubStrand;
import danitech.shulebase.model.student.SubStrandMark;
import danitech.shulebase.model.student.StudentInfo;
import danitech.shulebase.util.DateHelper;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for CBC Strands, SubStrands, SubStrandMarks, LearningAreaMarks, LearnerCompetencies, and ReportCardComments.
 */
public class CbcAcademicsDao {
    public record SubStrandMarkDetail(
            SubStrandMark mark,
            String subject,
            String strandName,
            String subStrandName
    ) {}

    public record LearningAreaMarkDetail(
            LearningAreaMark mark,
            String learningAreaName
    ) {}

    public List<Strand> findStrands(long schoolId, String grade, String subject) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT id, school_id, grade, stream, subject, name, description, created_by_id, created_at " +
                        "FROM " + Strand.TABLE_NAME + " WHERE school_id = ?"
        );
        if (grade != null && !grade.isBlank()) sql.append(" AND grade = ?");
        if (subject != null && !subject.isBlank()) sql.append(" AND subject = ?");
        sql.append(" ORDER BY subject, name");

        List<Strand> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            ps.setLong(idx++, schoolId);
            if (grade != null && !grade.isBlank()) ps.setString(idx++, grade);
            if (subject != null && !subject.isBlank()) ps.setString(idx++, subject);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Strand st = new Strand();
                    st.setId(rs.getLong("id"));
                    st.setSchoolId(rs.getLong("school_id"));
                    st.setGrade(rs.getString("grade"));
                    st.setStream(rs.getString("stream"));
                    st.setSubject(rs.getString("subject"));
                    st.setName(rs.getString("name"));
                    st.setDescription(rs.getString("description"));
                    long cb = rs.getLong("created_by_id");
                    st.setCreatedById(rs.wasNull() ? null : cb);
                    st.setCreatedAt(DateHelper.getLocalDateTime(rs, "created_at"));
                    list.add(st);
                }
            }
        }
        return list;
    }

    public Strand createStrand(Strand s) throws SQLException {
        String sql = "INSERT INTO " + Strand.TABLE_NAME +
                " (school_id, grade, stream, subject, name, description, created_by_id, created_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, NOW())";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, s.getSchoolId());
            ps.setString(2, s.getGrade() != null ? s.getGrade() : "");
            ps.setString(3, s.getStream() != null ? s.getStream() : "");
            ps.setString(4, s.getSubject() != null ? s.getSubject() : "");
            ps.setString(5, s.getName());
            ps.setString(6, s.getDescription());
            if (s.getCreatedById() != null) ps.setLong(7, s.getCreatedById());
            else ps.setNull(7, Types.BIGINT);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) s.setId(keys.getLong(1));
            }
        }
        return s;
    }

    public Strand updateStrand(Strand s, long schoolId) throws SQLException {
        String sql = "UPDATE " + Strand.TABLE_NAME +
                " SET grade = ?, stream = ?, subject = ?, name = ?, description = ? " +
                "WHERE id = ? AND school_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getGrade() != null ? s.getGrade() : "");
            ps.setString(2, s.getStream() != null ? s.getStream() : "");
            ps.setString(3, s.getSubject() != null ? s.getSubject() : "");
            ps.setString(4, s.getName());
            ps.setString(5, s.getDescription());
            ps.setLong(6, s.getId());
            ps.setLong(7, schoolId);
            if (ps.executeUpdate() == 0) throw new SQLException("Selected strand was not found for this school.");
        }
        return s;
    }

    public void deleteStrand(long strandId, long schoolId) throws SQLException {
        String sql = "DELETE FROM " + Strand.TABLE_NAME + " WHERE id = ? AND school_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, strandId);
            ps.setLong(2, schoolId);
            ps.executeUpdate();
        }
    }

    public List<SubStrand> findSubStrands(long schoolId, long strandId) throws SQLException {
        String sql = "SELECT ss.id, ss.strand_id, ss.name, ss.description, ss.created_by_id, ss.created_at " +
                "FROM " + SubStrand.TABLE_NAME + " ss JOIN " + Strand.TABLE_NAME +
                " st ON st.id = ss.strand_id WHERE st.school_id = ? AND ss.strand_id = ? ORDER BY ss.name";
        List<SubStrand> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, schoolId);
            ps.setLong(2, strandId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    SubStrand ss = new SubStrand();
                    ss.setId(rs.getLong("id"));
                    ss.setStrandId(rs.getLong("strand_id"));
                    ss.setName(rs.getString("name"));
                    ss.setDescription(rs.getString("description"));
                    long cb = rs.getLong("created_by_id");
                    ss.setCreatedById(rs.wasNull() ? null : cb);
                    ss.setCreatedAt(DateHelper.getLocalDateTime(rs, "created_at"));
                    list.add(ss);
                }
            }
        }
        return list;
    }

    public SubStrand createSubStrand(SubStrand ss, long schoolId) throws SQLException {
        String sql = "INSERT INTO " + SubStrand.TABLE_NAME +
                " (strand_id, name, description, created_by_id, created_at) " +
                "SELECT ?, ?, ?, ?, NOW() WHERE EXISTS (SELECT 1 FROM " + Strand.TABLE_NAME +
                " WHERE id = ? AND school_id = ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, ss.getStrandId());
            ps.setString(2, ss.getName());
            ps.setString(3, ss.getDescription());
            if (ss.getCreatedById() != null) ps.setLong(4, ss.getCreatedById());
            else ps.setNull(4, Types.BIGINT);
            ps.setLong(5, ss.getStrandId());
            ps.setLong(6, schoolId);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) ss.setId(keys.getLong(1));
                else throw new SQLException("Selected strand does not belong to this school.");
            }
        }
        return ss;
    }

    public SubStrand updateSubStrand(SubStrand ss, long schoolId) throws SQLException {
        String sql = "UPDATE " + SubStrand.TABLE_NAME +
                " SET strand_id = ?, name = ?, description = ? " +
                "WHERE id = ? AND EXISTS (SELECT 1 FROM " + Strand.TABLE_NAME +
                " source WHERE source.id = " + SubStrand.TABLE_NAME + ".strand_id AND source.school_id = ?) " +
                "AND EXISTS (SELECT 1 FROM " + Strand.TABLE_NAME + " target " +
                "WHERE target.id = ? AND target.school_id = ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, ss.getStrandId());
            ps.setString(2, ss.getName());
            ps.setString(3, ss.getDescription());
            ps.setLong(4, ss.getId());
            ps.setLong(5, schoolId);
            ps.setLong(6, ss.getStrandId());
            ps.setLong(7, schoolId);
            if (ps.executeUpdate() == 0) throw new SQLException("Selected sub-strand or parent strand is outside this school.");
        }
        return ss;
    }

    public void deleteSubStrand(long subStrandId, long schoolId) throws SQLException {
        String sql = "DELETE FROM " + SubStrand.TABLE_NAME + " ss WHERE ss.id = ? AND EXISTS (SELECT 1 FROM " +
                Strand.TABLE_NAME + " st WHERE st.id = ss.strand_id AND st.school_id = ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, subStrandId);
            ps.setLong(2, schoolId);
            ps.executeUpdate();
        }
    }

    public List<SubStrandMarkDetail> findSubStrandMarks(long schoolId, String studentRegNo) throws SQLException {
        String sql = "SELECT m.id, m.student_id, m.sub_strand_id, m.term, m.year, m.raw_score, m.score, " +
                "m.remark, m.level, m.assessement_type, m.recorded_by_id, m.date_recorded, " +
                "st.subject, st.name AS strand_name, ss.name AS sub_strand_name " +
                "FROM " + SubStrandMark.TABLE_NAME + " m " +
                "JOIN " + SubStrand.TABLE_NAME + " ss ON ss.id = m.sub_strand_id " +
                "JOIN " + Strand.TABLE_NAME + " st ON st.id = ss.strand_id " +
                "JOIN " + StudentInfo.TABLE_NAME + " si ON si.registration_no = m.student_id " +
                "WHERE si.school_id = ? AND st.school_id = ? AND m.student_id = ? " +
                "ORDER BY m.year DESC, m.term, st.subject, st.name";
        List<SubStrandMarkDetail> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, schoolId);
            ps.setLong(2, schoolId);
            ps.setString(3, studentRegNo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    SubStrandMark m = new SubStrandMark();
                    m.setId(rs.getLong("id"));
                    m.setStudentId(rs.getString("student_id"));
                    m.setSubStrandId(rs.getLong("sub_strand_id"));
                    m.setTerm(rs.getString("term"));
                    m.setYear(rs.getInt("year"));
                    m.setRawScore(rs.getDouble("raw_score"));
                    m.setScore(rs.getDouble("score"));
                    m.setRemark(rs.getString("remark"));
                    m.setLevel(rs.getInt("level"));
                    m.setAssessementType(rs.getString("assessement_type"));
                    long rb = rs.getLong("recorded_by_id");
                    m.setRecordedById(rs.wasNull() ? null : rb);
                    m.setDateRecorded(DateHelper.getLocalDateTime(rs, "date_recorded"));
                    list.add(new SubStrandMarkDetail(
                            m,
                            rs.getString("subject"),
                            rs.getString("strand_name"),
                            rs.getString("sub_strand_name")
                    ));
                }
            }
        }
        return list;
    }

    public SubStrandMark saveSubStrandMark(SubStrandMark mark, long schoolId) throws SQLException {
        requireStudentAndSubStrand(mark.getStudentId(), mark.getSubStrandId(), schoolId);
        String sql = "INSERT INTO " + SubStrandMark.TABLE_NAME +
                " (student_id, sub_strand_id, term, year, raw_score, score, remark, level, assessement_type, recorded_by_id, date_recorded) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW()) " +
                "ON CONFLICT (student_id, sub_strand_id, term, year) DO UPDATE SET " +
                "raw_score = EXCLUDED.raw_score, score = EXCLUDED.score, remark = EXCLUDED.remark, " +
                "level = EXCLUDED.level, assessement_type = EXCLUDED.assessement_type, recorded_by_id = EXCLUDED.recorded_by_id";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, mark.getStudentId());
            ps.setLong(2, mark.getSubStrandId());
            ps.setString(3, mark.getTerm());
            ps.setInt(4, mark.getYear());
            ps.setDouble(5, mark.getRawScore());
            ps.setDouble(6, mark.getScore());
            ps.setString(7, mark.getRemark());
            ps.setInt(8, mark.getLevel());
            ps.setString(9, mark.getAssessementType() != null ? mark.getAssessementType() : "SBA-Written");
            if (mark.getRecordedById() != null) ps.setLong(10, mark.getRecordedById());
            else ps.setNull(10, Types.BIGINT);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) mark.setId(keys.getLong(1));
            }
        }
        return mark;
    }

    public void deleteSubStrandMark(long id, long schoolId) throws SQLException {
        String sql = "DELETE FROM " + SubStrandMark.TABLE_NAME + " m WHERE m.id = ? AND EXISTS (" +
                "SELECT 1 FROM " + StudentInfo.TABLE_NAME + " si " +
                "JOIN " + SubStrand.TABLE_NAME + " ss ON ss.id = m.sub_strand_id " +
                "JOIN " + Strand.TABLE_NAME + " st ON st.id = ss.strand_id " +
                "WHERE si.registration_no = m.student_id AND si.school_id = ? AND st.school_id = ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.setLong(2, schoolId);
            ps.setLong(3, schoolId);
            ps.executeUpdate();
        }
    }

    public List<LearningAreaMarkDetail> findLearningAreaMarks(long schoolId, String studentRegNo) throws SQLException {
        String sql = "SELECT m.id, m.school_id, m.student_id, m.learning_area_id, m.grade, m.stream, " +
                "m.term, m.year, m.exam_type, m.marks, m.remark, m.recorded_by_id, m.recorded_at, " +
                "la.name AS area_name " +
                "FROM " + LearningAreaMark.TABLE_NAME + " m " +
                "JOIN " + LearningArea.TABLE_NAME + " la ON la.id = m.learning_area_id AND la.school_id = m.school_id " +
                "WHERE m.school_id = ? AND m.student_id = ? ORDER BY m.year DESC, m.term, m.exam_type, la.name";
        List<LearningAreaMarkDetail> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, schoolId);
            ps.setString(2, studentRegNo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LearningAreaMark m = new LearningAreaMark();
                    m.setId(rs.getLong("id"));
                    m.setSchoolId(rs.getLong("school_id"));
                    m.setStudentId(rs.getString("student_id"));
                    m.setLearningAreaId(rs.getLong("learning_area_id"));
                    m.setGrade(rs.getString("grade"));
                    m.setStream(rs.getString("stream"));
                    m.setTerm(rs.getString("term"));
                    m.setYear(rs.getInt("year"));
                    m.setExamType(rs.getString("exam_type"));
                    m.setMarks(rs.getDouble("marks"));
                    m.setRemark(rs.getString("remark"));
                    long rb = rs.getLong("recorded_by_id");
                    m.setRecordedById(rs.wasNull() ? null : rb);
                    m.setRecordedAt(DateHelper.getLocalDateTime(rs, "recorded_at"));
                    list.add(new LearningAreaMarkDetail(m, rs.getString("area_name")));
                }
            }
        }
        return list;
    }

    public void saveLearningAreaMark(LearningAreaMark m) throws SQLException {
        requireLearningAreaAndStudent(m.getStudentId(), m.getLearningAreaId(), m.getSchoolId());
        String sql = "INSERT INTO " + LearningAreaMark.TABLE_NAME +
                " (school_id, student_id, learning_area_id, grade, stream, term, year, exam_type, marks, remark, recorded_by_id, recorded_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW()) " +
                "ON CONFLICT (student_id, learning_area_id, term, year, exam_type) DO UPDATE SET " +
                "marks = EXCLUDED.marks, remark = EXCLUDED.remark, recorded_by_id = EXCLUDED.recorded_by_id " +
                "WHERE " + LearningAreaMark.TABLE_NAME + ".school_id = EXCLUDED.school_id";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, m.getSchoolId());
            ps.setString(2, m.getStudentId());
            ps.setLong(3, m.getLearningAreaId());
            ps.setString(4, m.getGrade());
            ps.setString(5, m.getStream());
            ps.setString(6, m.getTerm());
            ps.setInt(7, m.getYear());
            ps.setString(8, m.getExamType());
            ps.setDouble(9, m.getMarks());
            ps.setString(10, m.getRemark());
            if (m.getRecordedById() != null) ps.setLong(11, m.getRecordedById());
            else ps.setNull(11, Types.BIGINT);
            ps.executeUpdate();
        }
    }

    public void deleteLearningAreaMark(long id, long schoolId) throws SQLException {
        String sql = "DELETE FROM " + LearningAreaMark.TABLE_NAME + " WHERE id = ? AND school_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.setLong(2, schoolId);
            ps.executeUpdate();
        }
    }

    public List<LearnerCompetency> findCompetencies(long schoolId, String studentRegNo) throws SQLException {
        String sql = "SELECT id, school_id, student_id, grade, stream, subject, term, year, competency, " +
                "level, comment, recorded_by_id, recorded_at FROM " + LearnerCompetency.TABLE_NAME +
                " WHERE school_id = ? AND student_id = ? ORDER BY year DESC, term, subject, competency";
        List<LearnerCompetency> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, schoolId);
            ps.setString(2, studentRegNo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LearnerCompetency c = new LearnerCompetency();
                    c.setId(rs.getLong("id"));
                    c.setSchoolId(rs.getLong("school_id"));
                    c.setStudentId(rs.getString("student_id"));
                    c.setGrade(rs.getString("grade"));
                    c.setStream(rs.getString("stream"));
                    c.setSubject(rs.getString("subject"));
                    c.setTerm(rs.getString("term"));
                    c.setYear(rs.getInt("year"));
                    c.setCompetency(rs.getString("competency"));
                    c.setLevel(rs.getInt("level"));
                    c.setComment(rs.getString("comment"));
                    list.add(c);
                }
            }
        }
        return list;
    }

    public void saveCompetency(LearnerCompetency c) throws SQLException {
        requireStudent(c.getStudentId(), c.getSchoolId());
        String sql = "INSERT INTO " + LearnerCompetency.TABLE_NAME +
                " (school_id, student_id, grade, stream, subject, term, year, competency, level, comment, recorded_by_id, recorded_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW()) " +
                "ON CONFLICT (student_id, term, year, competency, subject) DO UPDATE SET " +
                "level = EXCLUDED.level, comment = EXCLUDED.comment " +
                "WHERE " + LearnerCompetency.TABLE_NAME + ".school_id = EXCLUDED.school_id";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, c.getSchoolId());
            ps.setString(2, c.getStudentId());
            ps.setString(3, c.getGrade());
            ps.setString(4, c.getStream());
            ps.setString(5, c.getSubject());
            ps.setString(6, c.getTerm());
            ps.setInt(7, c.getYear());
            ps.setString(8, c.getCompetency());
            ps.setInt(9, c.getLevel());
            ps.setString(10, c.getComment());
            if (c.getRecordedById() != null) ps.setLong(11, c.getRecordedById());
            else ps.setNull(11, Types.BIGINT);
            ps.executeUpdate();
        }
    }

    public void saveReportComment(ReportCardComment rc) throws SQLException {
        requireStudent(rc.getStudentId(), rc.getSchoolId());
        String sql = "INSERT INTO " + ReportCardComment.TABLE_NAME +
                " (school_id, student_id, term, year, class_teacher_comment, headteacher_comment) " +
                "VALUES (?, ?, ?, ?, ?, ?) " +
                "ON CONFLICT (student_id, term, year) DO UPDATE SET " +
                "class_teacher_comment = COALESCE(EXCLUDED.class_teacher_comment, " + ReportCardComment.TABLE_NAME + ".class_teacher_comment), " +
                "headteacher_comment = COALESCE(EXCLUDED.headteacher_comment, " + ReportCardComment.TABLE_NAME + ".headteacher_comment) " +
                "WHERE " + ReportCardComment.TABLE_NAME + ".school_id = EXCLUDED.school_id";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, rc.getSchoolId());
            ps.setString(2, rc.getStudentId());
            ps.setString(3, rc.getTerm());
            ps.setInt(4, rc.getYear());
            ps.setString(5, rc.getClassTeacherComment());
            ps.setString(6, rc.getHeadteacherComment());
            ps.executeUpdate();
        }
    }

    private void requireStudent(String registrationNo, long schoolId) throws SQLException {
        String sql = "SELECT 1 FROM " + StudentInfo.TABLE_NAME + " WHERE registration_no = ? AND school_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, registrationNo);
            ps.setLong(2, schoolId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("Selected student does not belong to this school.");
            }
        }
    }

    private void requireStudentAndSubStrand(String registrationNo, long subStrandId, long schoolId) throws SQLException {
        String sql = "SELECT 1 FROM " + StudentInfo.TABLE_NAME + " si " +
                "JOIN " + Strand.TABLE_NAME + " st ON st.school_id = si.school_id " +
                "JOIN " + SubStrand.TABLE_NAME + " ss ON ss.strand_id = st.id " +
                "WHERE si.registration_no = ? AND si.school_id = ? AND ss.id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, registrationNo);
            ps.setLong(2, schoolId);
            ps.setLong(3, subStrandId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("Selected student and sub-strand must belong to this school.");
            }
        }
    }

    private void requireLearningAreaAndStudent(String registrationNo, long learningAreaId, long schoolId) throws SQLException {
        String sql = "SELECT 1 FROM " + StudentInfo.TABLE_NAME + " si JOIN " + LearningArea.TABLE_NAME +
                " la ON la.school_id = si.school_id WHERE si.registration_no = ? AND si.school_id = ? AND la.id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, registrationNo);
            ps.setLong(2, schoolId);
            ps.setLong(3, learningAreaId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("Selected student and learning area must belong to this school.");
            }
        }
    }
}
