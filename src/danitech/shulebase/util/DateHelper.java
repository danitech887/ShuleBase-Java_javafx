package danitech.shulebase.util;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Year;
import java.time.format.DateTimeFormatter;

/**
 * Date/time conversion and academic-term helpers aligned with the ShuleBase backend.
 */
public final class DateHelper {
    public static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");
    public static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private DateHelper() {}

    public static Date toSqlDate(LocalDate date) {
        return date == null ? null : Date.valueOf(date);
    }

    public static LocalDate fromSqlDate(Date date) {
        return date == null ? null : date.toLocalDate();
    }

    public static Time toSqlTime(LocalTime time) {
        return time == null ? null : Time.valueOf(time);
    }

    public static LocalTime fromSqlTime(Time time) {
        return time == null ? null : time.toLocalTime();
    }

    public static LocalDateTime fromSqlTimestamp(Timestamp ts) {
        return ts == null ? null : ts.toLocalDateTime();
    }

    public static LocalDate getLocalDate(ResultSet rs, String col) throws SQLException {
        return fromSqlDate(rs.getDate(col));
    }

    public static LocalTime getLocalTime(ResultSet rs, String col) throws SQLException {
        return fromSqlTime(rs.getTime(col));
    }

    public static LocalDateTime getLocalDateTime(ResultSet rs, String col) throws SQLException {
        return fromSqlTimestamp(rs.getTimestamp(col));
    }

    public static String formatTime(LocalTime time) {
        return time == null ? "—" : time.format(TIME_FMT);
    }

    public static int currentYear() {
        return Year.now().getValue();
    }

    public static String inferCurrentTerm() {
        int month = LocalDate.now().getMonthValue();
        if (month <= 4) return "Term 1";
        if (month <= 8) return "Term 2";
        return "Term 3";
    }
}
