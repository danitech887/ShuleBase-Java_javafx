package danitech.shulebase.model.transport;

import java.math.BigDecimal;
import java.time.LocalTime;

/**
 * Mirrors Django {@code transport.models.RouteStop} ({@code db_table = "transport_route_stop"}).
 */
public class RouteStop {
    public static final String TABLE_NAME = "transport_route_stop";

    private long id;
    private long routeId;
    private String name;
    private int stopOrder;
    private LocalTime morningPickupTime;
    private LocalTime afternoonDropoffTime;
    private BigDecimal termFeeTwoWay = BigDecimal.ZERO;
    private BigDecimal termFeeOneWay = BigDecimal.ZERO;

    private String routeName;

    public RouteStop() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getRouteId() { return routeId; }
    public void setRouteId(long routeId) { this.routeId = routeId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getStopOrder() { return stopOrder; }
    public void setStopOrder(int stopOrder) { this.stopOrder = stopOrder; }

    public LocalTime getMorningPickupTime() { return morningPickupTime; }
    public void setMorningPickupTime(LocalTime morningPickupTime) { this.morningPickupTime = morningPickupTime; }

    public LocalTime getAfternoonDropoffTime() { return afternoonDropoffTime; }
    public void setAfternoonDropoffTime(LocalTime afternoonDropoffTime) { this.afternoonDropoffTime = afternoonDropoffTime; }

    public BigDecimal getTermFeeTwoWay() { return termFeeTwoWay; }
    public void setTermFeeTwoWay(BigDecimal termFeeTwoWay) { this.termFeeTwoWay = termFeeTwoWay; }

    public BigDecimal getTermFeeOneWay() { return termFeeOneWay; }
    public void setTermFeeOneWay(BigDecimal termFeeOneWay) { this.termFeeOneWay = termFeeOneWay; }

    public String getRouteName() { return routeName; }
    public void setRouteName(String routeName) { this.routeName = routeName; }

    @Override
    public String toString() {
        return name + " (#" + stopOrder + ")";
    }
}
