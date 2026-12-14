package danitech.shulebase.model.student;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Mirrors Django {@code students.models.Fee} ({@code db_table = "fee"}).
 */
public class Fee {
    public static final String TABLE_NAME = "fee";

    private long id;
    private String registrationNoId; // FK -> student_info.registration_no (column: registration_no_id)
    private long schoolId;
    private String modeOfPayment;
    private String transactionCode;
    private BigDecimal amount = BigDecimal.ZERO;
    private String checkoutId;
    private LocalDate dateOfPayment;
    private LocalTime time;
    private String term;
    private Integer year;
    private String status = "Pending";

    public Fee() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getRegistrationNoId() { return registrationNoId; }
    public void setRegistrationNoId(String registrationNoId) { this.registrationNoId = registrationNoId; }

    public long getSchoolId() { return schoolId; }
    public void setSchoolId(long schoolId) { this.schoolId = schoolId; }

    public String getModeOfPayment() { return modeOfPayment; }
    public void setModeOfPayment(String modeOfPayment) { this.modeOfPayment = modeOfPayment; }

    public String getTransactionCode() { return transactionCode; }
    public void setTransactionCode(String transactionCode) { this.transactionCode = transactionCode; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getCheckoutId() { return checkoutId; }
    public void setCheckoutId(String checkoutId) { this.checkoutId = checkoutId; }

    public LocalDate getDateOfPayment() { return dateOfPayment; }
    public void setDateOfPayment(LocalDate dateOfPayment) { this.dateOfPayment = dateOfPayment; }

    public LocalTime getTime() { return time; }
    public void setTime(LocalTime time) { this.time = time; }

    public String getTerm() { return term; }
    public void setTerm(String term) { this.term = term; }

    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
