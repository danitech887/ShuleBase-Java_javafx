package danitech.shulebase.dao.timetable;

import danitech.shulebase.config.Database;
import danitech.shulebase.model.core.LearningArea;
import danitech.shulebase.model.teacher.TeacherInfo;
import danitech.shulebase.model.timetable.LearnigAreaLessonConfig;
import danitech.shulebase.model.timetable.TimetableEntry;
import danitech.shulebase.model.timetable.TimetableSlot;
import danitech.shulebase.util.DateHelper;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for {@link TimetableSlot}, {@link LearnigAreaLessonConfig}, and {@link TimetableEntry}.
 */
public class TimetableDao {
    public List<TimetableSlot> findSlots(long schoolId) throws SQLException {
        String sql = "SELECT id, school_id, grade, stream, slot_number, label, start_time, end_time, slot_type, is_active " +
                "FROM " + TimetableSlot.TABLE_NAME + " WHERE school_id = ? ORDER BY grade, slot_number";
        List<TimetableSlot> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, schoolId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TimetableSlot s = new TimetableSlot();
                    s.setId(rs.getLong("id"));
                    s.setSchoolId(rs.getLong("school_id"));
                    s.setGrade(rs.getString("grade"));
                    s.setStream(rs.getString("stream"));
                    s.setSlotNumber(rs.getInt("slot_number"));
                    s.setLabel(rs.getString("label"));
                    s.setStartTime(DateHelper.getLocalTime(rs, "start_time"));
                    s.setEndTime(DateHelper.getLocalTime(rs, "end_time"));
                    s.setSlotType(rs.getString("slot_type"));
                    s.setActive(rs.getBoolean("is_active"));
                    list.add(s);
                }
            }
        }
        return list;
    }

    public TimetableSlot saveSlot(TimetableSlot s) throws SQLException {
        if (s.getId() > 0) {
            String sql = "UPDATE " + TimetableSlot.TABLE_NAME +
                    " SET grade = ?, stream = ?, slot_number = ?, label = ?, start_time = ?, end_time = ?, " +
                    "slot_type = ?, is_active = ? WHERE id = ? AND school_id = ?";
            try (Connection conn = Database.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, s.getGrade());
                ps.setString(2, s.getStream());
                ps.setInt(3, s.getSlotNumber());
                ps.setString(4, s.getLabel());
                ps.setTime(5, Time.valueOf(s.getStartTime()));
                ps.setTime(6, Time.valueOf(s.getEndTime()));
                ps.setString(7, s.getSlotType());
                ps.setBoolean(8, s.isActive());
                ps.setLong(9, s.getId());
                ps.setLong(10, s.getSchoolId());
                ps.executeUpdate();
            }
            return s;
        }
        String sql = "INSERT INTO " + TimetableSlot.TABLE_NAME +
                " (school_id, grade, stream, slot_number, label, start_time, end_time, slot_type, is_active) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, s.getSchoolId());
            ps.setString(2, s.getGrade());
            ps.setString(3, s.getStream());
            ps.setInt(4, s.getSlotNumber());
            ps.setString(5, s.getLabel());
            ps.setTime(6, Time.valueOf(s.getStartTime()));
            ps.setTime(7, Time.valueOf(s.getEndTime()));
            ps.setString(8, s.getSlotType());
            ps.setBoolean(9, s.isActive());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) s.setId(keys.getLong(1));
            }
        }
        return s;
    }

    public void deleteSlot(long id, long schoolId) throws SQLException {
        String sql = "DELETE FROM " + TimetableSlot.TABLE_NAME + " WHERE id = ? AND school_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.setLong(2, schoolId);
            ps.executeUpdate();
        }
    }

    public List<LearnigAreaLessonConfig> findLessonConfigs(long schoolId) throws SQLException {
        String sql = "SELECT c.id, c.school_id, c.learning_area_id, c.lessons_per_week, c.allow_double_lesson, " +
                "la.name AS area_name, la.grade_level, la.category " +
                "FROM " + LearnigAreaLessonConfig.TABLE_NAME + " c " +
                "JOIN " + LearningArea.TABLE_NAME + " la ON la.id = c.learning_area_id " +
                "WHERE c.school_id = ? ORDER BY la.grade_level, la.name";
        List<LearnigAreaLessonConfig> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, schoolId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LearnigAreaLessonConfig c = new LearnigAreaLessonConfig();
                    c.setId(rs.getLong("id"));
                    c.setSchoolId(rs.getLong("school_id"));
                    c.setLearningAreaId(rs.getLong("learning_area_id"));
                    c.setLessonsPerWeek(rs.getInt("lessons_per_week"));
                    c.setAllowDoubleLesson(rs.getBoolean("allow_double_lesson"));
                    c.setLearningAreaName(rs.getString("area_name"));
                    c.setGradeLevel(rs.getString("grade_level"));
                    c.setCategory(rs.getString("category"));
                    list.add(c);
                }
            }
        }
        return list;
    }

    public void saveLessonConfig(LearnigAreaLessonConfig c) throws SQLException {
        String sql = "INSERT INTO " + LearnigAreaLessonConfig.TABLE_NAME +
                " (school_id, learning_area_id, lessons_per_week, allow_double_lesson) " +
                "VALUES (?, ?, ?, ?) " +
                "ON CONFLICT (school_id, learning_area_id) DO UPDATE SET " +
                "lessons_per_week = EXCLUDED.lessons_per_week, allow_double_lesson = EXCLUDED.allow_double_lesson";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, c.getSchoolId());
            ps.setLong(2, c.getLearningAreaId());
            ps.setInt(3, c.getLessonsPerWeek());
            ps.setBoolean(4, c.isAllowDoubleLesson());
            ps.executeUpdate();
        }
    }

    public List<TimetableEntry> findEntries(long schoolId) throws SQLException {
        String sql = "SELECT e.id, e.school_id, e.term, e.year, e.grade, e.stream, e.day_of_week, " +
                "e.slot_id, e.learning_area_id, e.teacher_id, e.is_published, " +
                "sl.label AS slot_label, sl.start_time, sl.end_time, " +
                "la.name AS area_name, t.first_name, t.surname " +
                "FROM " + TimetableEntry.TABLE_NAME + " e " +
                "JOIN " + TimetableSlot.TABLE_NAME + " sl ON sl.id = e.slot_id AND sl.school_id = e.school_id " +
                "JOIN " + LearningArea.TABLE_NAME + " la ON la.id = e.learning_area_id AND la.school_id = e.school_id " +
                "LEFT JOIN " + TeacherInfo.TABLE_NAME + " t ON t.registration_no = e.teacher_id AND t.school_id = e.school_id " +
                "WHERE e.school_id = ? ORDER BY e.grade, e.stream, e.day_of_week, sl.slot_number";
        List<TimetableEntry> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, schoolId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TimetableEntry e = new TimetableEntry();
                    e.setId(rs.getLong("id"));
                    e.setSchoolId(rs.getLong("school_id"));
                    e.setTerm(rs.getString("term"));
                    e.setYear(rs.getInt("year"));
                    e.setGrade(rs.getString("grade"));
                    e.setStream(rs.getString("stream"));
                    e.setDayOfWeek(rs.getString("day_of_week"));
                    e.setSlotId(rs.getLong("slot_id"));
                    e.setLearningAreaId(rs.getLong("learning_area_id"));
                    e.setTeacherId(rs.getString("teacher_id"));
                    e.setPublished(rs.getBoolean("is_published"));
                    e.setSlotLabel(rs.getString("slot_label"));
                    String start = DateHelper.formatTime(DateHelper.getLocalTime(rs, "start_time"));
                    String end = DateHelper.formatTime(DateHelper.getLocalTime(rs, "end_time"));
                    e.setTimeRange(start + " - " + end);
                    e.setLearningAreaName(rs.getString("area_name"));
                    String fn = rs.getString("first_name");
                    String sn = rs.getString("surname");
                    e.setTeacherName(fn != null ? (fn + " " + (sn != null ? sn : "")).trim() : "");
                    list.add(e);
                }
            }
        }
        return list;
    }

    public TimetableEntry saveEntry(TimetableEntry e) throws SQLException {
        requireEntryReferences(e);
        if (e.getId() > 0) {
            String sql = "UPDATE " + TimetableEntry.TABLE_NAME +
                    " SET term = ?, year = ?, grade = ?, stream = ?, day_of_week = ?, slot_id = ?, " +
                    "learning_area_id = ?, teacher_id = ?, is_published = ? WHERE id = ? AND school_id = ?";
            try (Connection conn = Database.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, e.getTerm());
                ps.setInt(2, e.getYear());
                ps.setString(3, e.getGrade());
                ps.setString(4, e.getStream());
                ps.setString(5, e.getDayOfWeek());
                ps.setLong(6, e.getSlotId());
                ps.setLong(7, e.getLearningAreaId());
                if (e.getTeacherId() != null && !e.getTeacherId().isBlank()) ps.setString(8, e.getTeacherId());
                else ps.setNull(8, Types.VARCHAR);
                ps.setBoolean(9, e.isPublished());
                ps.setLong(10, e.getId());
                ps.setLong(11, e.getSchoolId());
                ps.executeUpdate();
            }
            return e;
        }

        String sql = "INSERT INTO " + TimetableEntry.TABLE_NAME +
                " (school_id, term, year, grade, stream, day_of_week, slot_id, learning_area_id, teacher_id, is_published) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, e.getSchoolId());
            ps.setString(2, e.getTerm());
            ps.setInt(3, e.getYear());
            ps.setString(4, e.getGrade());
            ps.setString(5, e.getStream());
            ps.setString(6, e.getDayOfWeek());
            ps.setLong(7, e.getSlotId());
            ps.setLong(8, e.getLearningAreaId());
            if (e.getTeacherId() != null && !e.getTeacherId().isBlank()) ps.setString(9, e.getTeacherId());
            else ps.setNull(9, Types.VARCHAR);
            ps.setBoolean(10, e.isPublished());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) e.setId(keys.getLong(1));
            }
        }
        return e;
    }

    private void requireEntryReferences(TimetableEntry entry) throws SQLException {
        if (entry.getSchoolId() <= 0) {
            throw new IllegalArgumentException("A valid school is required.");
        }
        String sql = "SELECT 1 FROM " + TimetableSlot.TABLE_NAME + " sl " +
                "JOIN " + LearningArea.TABLE_NAME + " la ON la.id = ? AND la.school_id = sl.school_id " +
                "WHERE sl.id = ? AND sl.school_id = ? AND sl.grade = ? AND sl.stream = ? " +
                (entry.getTeacherId() == null || entry.getTeacherId().isBlank()
                        ? ""
                        : "AND EXISTS (SELECT 1 FROM " + TeacherInfo.TABLE_NAME +
                        " t WHERE t.registration_no = ? AND t.school_id = sl.school_id)");
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, entry.getLearningAreaId());
            ps.setLong(2, entry.getSlotId());
            ps.setLong(3, entry.getSchoolId());
            ps.setString(4, entry.getGrade());
            ps.setString(5, entry.getStream());
            if (entry.getTeacherId() != null && !entry.getTeacherId().isBlank()) {
                ps.setString(6, entry.getTeacherId());
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Timetable slot, learning area, and teacher must belong to this school and class.");
                }
            }
        }
    }

    public void deleteEntry(long id, long schoolId) throws SQLException {
        String sql = "DELETE FROM " + TimetableEntry.TABLE_NAME + " WHERE id = ? AND school_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.setLong(2, schoolId);
            ps.executeUpdate();
        }
    }
}
