package danitech.shulebase.model.transport;

/**
 * Mirrors Django {@code transport.models.Route} ({@code db_table = "routes"}).
 */
public class Route {
    public static final String TABLE_NAME = "routes";

    private long id;
    private Long schoolId;
    private String name;
    private String code;
    private Long vehicleId;
    private String descriptions;
    private boolean isActive = true;

    // Derived / joined properties
    private String vehicleRegNo;
    private int vehicleCapacity;
    private int activeStudentsCount;

    public Route() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public Long getSchoolId() { return schoolId; }
    public void setSchoolId(Long schoolId) { this.schoolId = schoolId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public Long getVehicleId() { return vehicleId; }
    public void setVehicleId(Long vehicleId) { this.vehicleId = vehicleId; }

    public String getDescriptions() { return descriptions; }
    public void setDescriptions(String descriptions) { this.descriptions = descriptions; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public String getVehicleRegNo() { return vehicleRegNo; }
    public void setVehicleRegNo(String vehicleRegNo) { this.vehicleRegNo = vehicleRegNo; }

    public int getVehicleCapacity() { return vehicleCapacity; }
    public void setVehicleCapacity(int vehicleCapacity) { this.vehicleCapacity = vehicleCapacity; }

    public int getActiveStudentsCount() { return activeStudentsCount; }
    public void setActiveStudentsCount(int activeStudentsCount) { this.activeStudentsCount = activeStudentsCount; }

    public int getAvailableSeats() {
        return vehicleId == null ? 0 : Math.max(vehicleCapacity - activeStudentsCount, 0);
    }

    @Override
    public String toString() {
        return code + " - " + name;
    }
}
