package danitech.shulebase.controller.student;

import danitech.shulebase.config.Database;
import danitech.shulebase.dao.student.FeeDao;
import danitech.shulebase.model.student.Fee;
import danitech.shulebase.model.student.GradeFeeConfig;
import danitech.shulebase.model.student.StudentInfo;
import danitech.shulebase.session.Sessions;
import danitech.shulebase.util.AlertHelper;
import danitech.shulebase.view.student.StudentFeeView;
import danitech.shulebase.view.student.StudentFeeView.PaymentRow;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class StudentFeeController {
    private final StudentFeeView view;
    private final FeeDao feeDao;

    private String currentRegistrationNo;
    private String currentStudentSummary;
    private Runnable onDataChanged;

    public StudentFeeController(StudentFeeView view) {
        this(view, new FeeDao());
    }

    public StudentFeeController(StudentFeeView view, FeeDao feeDao) {
        this.view = view;
        this.feeDao = feeDao;
        bindEvents();
    }

    private void bindEvents() {
        view.setOnRecordPayment(this::handleRecordPayment);
        view.setOnUpdateStatus(this::handleUpdateStatus);
        view.setOnDeletePayment(this::handleDeletePayment);
    }

    public void loadStudentFees(String registrationNo, String studentSummary) {
        this.currentRegistrationNo = registrationNo;
        this.currentStudentSummary = studentSummary;

        long schoolId = Sessions.getSchoolId();
        if (registrationNo == null || registrationNo.isBlank() || schoolId <= 0) {
            view.setStudentFeeContext(
                    "",
                    "No student selected — select a learner in Personal Details",
                    0.0,
                    FXCollections.observableArrayList()
            );
            return;
        }

        try {
            List<Fee> records = feeDao.findByStudent(schoolId, registrationNo);
            ObservableList<PaymentRow> rows = FXCollections.observableArrayList();
            for (Fee f : records) {
                rows.add(toRow(f));
            }

            double expectedFee = lookupExpectedFee(schoolId, registrationNo);
            view.setStudentFeeContext(registrationNo, studentSummary, expectedFee, rows);
        } catch (SQLException ex) {
            AlertHelper.error("Fee Load Error", "Failed to load student fee records: " + ex.getMessage());
        }
    }

    private void handleRecordPayment(PaymentRow row) {
        long schoolId = Sessions.getSchoolId();
        if (currentRegistrationNo == null || currentRegistrationNo.isBlank()) {
            AlertHelper.warn("No Student Selected", "Select a student in Personal Details first.");
            return;
        }

        try {
            Fee model = toModel(row, schoolId, currentRegistrationNo);
            feeDao.create(model);
            AlertHelper.info("Payment Recorded", "Saved payment of KES " + String.format("%,.2f", row.amount()) + ".");

            view.clearForm();
            loadStudentFees(currentRegistrationNo, currentStudentSummary);
            notifyDataChanged();
        } catch (SQLException ex) {
            AlertHelper.error("Save Failed", "Could not record fee payment: " + ex.getMessage());
        }
    }

    private void handleUpdateStatus(PaymentRow row, String newStatus) {
        long schoolId = Sessions.getSchoolId();
        try {
            feeDao.updateStatus(row.id(), schoolId, newStatus);
            AlertHelper.info("Status Updated", "Payment marked as " + newStatus + ".");

            loadStudentFees(currentRegistrationNo, currentStudentSummary);
            notifyDataChanged();
        } catch (SQLException ex) {
            AlertHelper.error("Update Failed", "Could not update payment status: " + ex.getMessage());
        }
    }

    private void handleDeletePayment(PaymentRow row) {
        long schoolId = Sessions.getSchoolId();
        try {
            feeDao.delete(row.id(), schoolId);
            AlertHelper.info("Payment Deleted", "Removed fee payment record.");

            loadStudentFees(currentRegistrationNo, currentStudentSummary);
            notifyDataChanged();
        } catch (SQLException ex) {
            AlertHelper.error("Delete Failed", "Could not delete fee payment: " + ex.getMessage());
        }
    }

    private double lookupExpectedFee(long schoolId, String registrationNo) {
        String sql = "SELECT COALESCE(g.expected_fee, 0) " +
                "FROM " + StudentInfo.TABLE_NAME + " s " +
                "LEFT JOIN " + GradeFeeConfig.TABLE_NAME + " g " +
                "ON g.school_id = s.school_id AND g.grade = s.grade " +
                "WHERE s.school_id = ? AND s.registration_no = ? LIMIT 1";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, schoolId);
            ps.setString(2, registrationNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }
        } catch (SQLException ignored) {
            // Fall back to 0.0 if grade_fee_config is not configured yet
        }
        return 0.0;
    }

    private Fee toModel(PaymentRow row, long schoolId, String regNo) {
        Fee f = new Fee();
        f.setId(row.id());
        f.setRegistrationNoId(regNo);
        f.setSchoolId(schoolId);
        f.setModeOfPayment(row.modeOfPayment());
        f.setTransactionCode(blankToNull(row.transactionCode()));
        f.setAmount(BigDecimal.valueOf(row.amount()));
        f.setCheckoutId(blankToNull(row.checkoutId()));
        f.setDateOfPayment(row.dateOfPayment() != null ? row.dateOfPayment() : LocalDate.now());
        f.setTime(LocalTime.now());
        f.setTerm(row.term());
        f.setYear(row.year());
        f.setStatus(row.status() != null ? row.status() : "Confirmed");
        return f;
    }

    private PaymentRow toRow(Fee f) {
        return new PaymentRow(
                f.getId(),
                f.getRegistrationNoId(),
                f.getTerm(),
                f.getYear() != null ? f.getYear() : LocalDate.now().getYear(),
                f.getDateOfPayment(),
                f.getAmount() != null ? f.getAmount().doubleValue() : 0.0,
                f.getModeOfPayment(),
                f.getTransactionCode() != null ? f.getTransactionCode() : "",
                f.getCheckoutId() != null ? f.getCheckoutId() : "",
                f.getStatus() != null ? f.getStatus() : "Confirmed"
        );
    }

    private String blankToNull(String val) {
        return val == null || val.trim().isEmpty() ? null : val.trim();
    }

    private void notifyDataChanged() {
        if (onDataChanged != null) {
            onDataChanged.run();
        }
    }

    public void setOnDataChanged(Runnable onDataChanged) {
        this.onDataChanged = onDataChanged;
    }
}