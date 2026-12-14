package danitech.shulebase.dao.student;

import danitech.shulebase.config.Database;
import danitech.shulebase.model.student.Fee;
import danitech.shulebase.util.DateHelper;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Types;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for {@link Fee} ({@code fee}).
 */
public class FeeDao {
    public List<Fee> findByStudent(long schoolId, String registrationNo) throws SQLException {
        String sql = "SELECT id, registration_no_id, school_id, mode_of_payment, transaction_code, " +
                "amount, checkout_id, date_of_payment, time, term, year, status " +
                "FROM " + Fee.TABLE_NAME + " WHERE school_id = ? AND registration_no_id = ? " +
                "ORDER BY date_of_payment DESC NULLS LAST, id DESC";
        List<Fee> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, schoolId);
            ps.setString(2, registrationNo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public Fee create(Fee fee) throws SQLException {
        String sql = "INSERT INTO " + Fee.TABLE_NAME +
                " (registration_no_id, school_id, mode_of_payment, transaction_code, amount, checkout_id, " +
                "date_of_payment, time, term, year, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, fee.getRegistrationNoId());
            ps.setLong(2, fee.getSchoolId());
            ps.setString(3, fee.getModeOfPayment());
            ps.setString(4, fee.getTransactionCode());
            ps.setBigDecimal(5, fee.getAmount());
            ps.setString(6, fee.getCheckoutId());
            ps.setDate(7, DateHelper.toSqlDate(fee.getDateOfPayment()));
            ps.setTime(8, Time.valueOf(fee.getTime() != null ? fee.getTime() : LocalTime.now()));
            ps.setString(9, fee.getTerm());
            if (fee.getYear() != null) ps.setInt(10, fee.getYear());
            else ps.setNull(10, Types.INTEGER);
            ps.setString(11, fee.getStatus() != null ? fee.getStatus() : "Confirmed");
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) fee.setId(keys.getLong(1));
            }
        }
        return fee;
    }

    public void updateStatus(long id, long schoolId, String status) throws SQLException {
        String sql = "UPDATE " + Fee.TABLE_NAME + " SET status = ? WHERE id = ? AND school_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setLong(2, id);
            ps.setLong(3, schoolId);
            ps.executeUpdate();
        }
    }

    public void delete(long id, long schoolId) throws SQLException {
        String sql = "DELETE FROM " + Fee.TABLE_NAME + " WHERE id = ? AND school_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.setLong(2, schoolId);
            ps.executeUpdate();
        }
    }

    private Fee mapRow(ResultSet rs) throws SQLException {
        Fee f = new Fee();
        f.setId(rs.getLong("id"));
        f.setRegistrationNoId(rs.getString("registration_no_id"));
        f.setSchoolId(rs.getLong("school_id"));
        f.setModeOfPayment(rs.getString("mode_of_payment"));
        f.setTransactionCode(rs.getString("transaction_code"));
        f.setAmount(rs.getBigDecimal("amount"));
        f.setCheckoutId(rs.getString("checkout_id"));
        f.setDateOfPayment(DateHelper.getLocalDate(rs, "date_of_payment"));
        f.setTime(DateHelper.getLocalTime(rs, "time"));
        f.setTerm(rs.getString("term"));
        int yr = rs.getInt("year");
        f.setYear(rs.wasNull() ? null : yr);
        f.setStatus(rs.getString("status"));
        return f;
    }
}
