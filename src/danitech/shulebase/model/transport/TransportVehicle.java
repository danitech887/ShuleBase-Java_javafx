package danitech.shulebase.model.transport;

import java.time.LocalDateTime;

/**
 * Mirrors Django {@code transport.models.TransportVehicle} ({@code db_table = "transport_vehicles"}).
 */
public class TransportVehicle {
    public static final String TABLE_NAME = "transport_vehicles";

    private long id;
    private long schoolId;
    private String registrationNumber;
    private String vehicleType = "School Bus";
    private int capacity;
    private String driverName;
    private String driverPhone;
    private String attendantName;
    private String attendantPhone;
    private String status = "active"; // active | inactive | maintenance
    private LocalDateTime createdAt;

    public TransportVehicle() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getSchoolId() { return schoolId; }
    public void setSchoolId(long schoolId) { this.schoolId = schoolId; }

    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }

    public String getVehicleType() { return vehicleType; }
    public void setVehicleType(String vehicleType) { this.vehicleType = vehicleType; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public String getDriverName() { return driverName; }
    public void setDriverName(String driverName) { this.driverName = driverName; }

    public String getDriverPhone() { return driverPhone; }
    public void setDriverPhone(String driverPhone) { this.driverPhone = driverPhone; }

    public String getAttendantName() { return attendantName; }
    public void setAttendantName(String attendantName) { this.attendantName = attendantName; }

    public String getAttendantPhone() { return attendantPhone; }
    public void setAttendantPhone(String attendantPhone) { this.attendantPhone = attendantPhone; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return registrationNumber + " (" + capacity + " seats)";
    }
}
