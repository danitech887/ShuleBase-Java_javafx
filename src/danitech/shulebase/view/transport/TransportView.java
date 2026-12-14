package danitech.shulebase.view.transport;

import danitech.shulebase.model.transport.Route;
import danitech.shulebase.model.transport.RouteStop;
import danitech.shulebase.model.transport.StudentTransportAssignment;
import danitech.shulebase.model.transport.TransportBoardingLog;
import danitech.shulebase.model.transport.TransportVehicle;
import danitech.shulebase.util.AlertHelper;
import danitech.shulebase.util.TableHelper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * School transport workspace. Persistence is deliberately delegated to callbacks so the
 * owning application can keep school scoping and DAO error handling in one place.
 */
public class TransportView {
    private static final String[] VEHICLE_STATUSES = {"active", "inactive", "maintenance"};
    private static final String[] TRIP_TYPES = {"two_way", "morning_only", "evening_only"};
    private static final String[] LOG_SESSIONS = {"morning", "evening"};
    private static final String[] LOG_STATUSES = {"boarded", "dropped", "absent", "on_leave"};

    private final BorderPane root = new BorderPane();
    private final ObservableList<TransportVehicle> vehicles = FXCollections.observableArrayList();
    private final ObservableList<Route> routes = FXCollections.observableArrayList();
    private final ObservableList<RouteStop> stops = FXCollections.observableArrayList();
    private final ObservableList<StudentTransportAssignment> assignments = FXCollections.observableArrayList();
    private final ObservableList<TransportBoardingLog> boardingLogs = FXCollections.observableArrayList();
    private final ObservableList<String> students = FXCollections.observableArrayList();

    private final TableView<TransportVehicle> vehicleTable = new TableView<>();
    private final TableView<Route> routeTable = new TableView<>();
    private final TableView<RouteStop> stopTable = new TableView<>();
    private final TableView<StudentTransportAssignment> assignmentTable = new TableView<>();
    private final TableView<TransportBoardingLog> boardingLogTable = new TableView<>();

    private final ComboBox<Route> stopRouteFilter = new ComboBox<>();
    private ComboBox<Route> assignmentRouteChoice;
    private ComboBox<RouteStop> assignmentStopChoice;
    private long schoolId;

    private Runnable onLoadVehicles;
    private Runnable onLoadRoutes;
    private Consumer<Route> onLoadStops;
    private Runnable onLoadAssignments;
    private Runnable onLoadBoardingLogs;
    private Consumer<TransportVehicle> onSaveVehicle;
    private Consumer<TransportVehicle> onDeleteVehicle;
    private Consumer<Route> onSaveRoute;
    private Consumer<Route> onDeleteRoute;
    private Consumer<RouteStop> onSaveStop;
    private Consumer<RouteStop> onDeleteStop;
    private Consumer<StudentTransportAssignment> onSaveAssignment;
    private Consumer<StudentTransportAssignment> onDeleteAssignment;
    private Consumer<TransportBoardingLog> onSaveBoardingLog;
    private Consumer<TransportBoardingLog> onDeleteBoardingLog;
    private Consumer<TransportVehicle> onVehicleStatusChange;
    private Consumer<Route> onRouteStatusChange;
    private Consumer<StudentTransportAssignment> onAssignmentStatusChange;
    private BiConsumer<TransportBoardingLog, String> onBoardingStatusChange;

    public TransportView() {
        root.setStyle("-fx-background-color: #f8fafc;");
        Label heading = new Label("School Transport");
        heading.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Label subtitle = new Label("Manage vehicles, routes, student allocations, and daily boarding.");
        subtitle.setStyle("-fx-text-fill: #64748b;");
        VBox header = new VBox(4, heading, subtitle);
        header.setPadding(new Insets(18, 20, 12, 20));
        root.setTop(header);

        TabPane modules = new TabPane(
                createTab("Vehicles", createVehiclePanel()),
                createTab("Routes", createRoutePanel()),
                createTab("Route Stops", createStopPanel()),
                createTab("Student Assignments", createAssignmentPanel()),
                createTab("Boarding Log", createBoardingPanel())
        );
        modules.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        root.setCenter(modules);
        root.setPadding(new Insets(0, 12, 12, 12));
        configureTables();
    }

    private Tab createTab(String name, Node content) {
        Tab tab = new Tab(name, content);
        tab.setClosable(false);
        return tab;
    }

    private Node createVehiclePanel() {
        Button add = button("Add Vehicle", "primary");
        Button edit = button("Edit Selected", "neutral");
        Button delete = button("Delete", "danger");
        Button status = button("Change Status", "neutral");
        Button refresh = button("Refresh", "neutral");
        add.setOnAction(e -> showVehicleDialog(null));
        edit.setOnAction(e -> showVehicleDialog(getSelectedVehicle()));
        delete.setOnAction(e -> deleteSelectedVehicle());
        status.setOnAction(e -> cycleVehicleStatus());
        refresh.setOnAction(e -> runLoad(onLoadVehicles));
        vehicleTable.setItems(vehicles);
        return panel("Fleet", "Vehicles assigned to this school.", vehicleTable,
                add, edit, status, delete, refresh);
    }

    private Node createRoutePanel() {
        Button add = button("Add Route", "primary");
        Button edit = button("Edit Selected", "neutral");
        Button delete = button("Delete", "danger");
        Button status = button("Toggle Active", "neutral");
        Button refresh = button("Refresh", "neutral");
        add.setOnAction(e -> showRouteDialog(null));
        edit.setOnAction(e -> showRouteDialog(getSelectedRoute()));
        delete.setOnAction(e -> deleteSelectedRoute());
        status.setOnAction(e -> toggleRouteActive());
        refresh.setOnAction(e -> runLoad(onLoadRoutes));
        routeTable.setItems(routes);
        return panel("Routes", "Plan routes and link them to the school's fleet.", routeTable,
                add, edit, status, delete, refresh);
    }

    private Node createStopPanel() {
        Button add = button("Add Stop", "primary");
        Button edit = button("Edit Selected", "neutral");
        Button delete = button("Delete", "danger");
        Button refresh = button("Refresh Stops", "neutral");
        stopRouteFilter.setItems(routes);
        stopRouteFilter.setPromptText("Select route");
        stopRouteFilter.setPrefWidth(220);
        stopRouteFilter.valueProperty().addListener((obs, oldRoute, route) -> {
            filterStops(route);
            if (route != null && onLoadStops != null) onLoadStops.accept(route);
        });
        add.setOnAction(e -> showStopDialog(null));
        edit.setOnAction(e -> showStopDialog(getSelectedStop()));
        delete.setOnAction(e -> deleteSelectedStop());
        refresh.setOnAction(e -> {
            Route selected = stopRouteFilter.getValue();
            if (selected != null && onLoadStops != null) onLoadStops.accept(selected);
        });
        stopTable.setItems(stops);
        return panel("Route Stops", "Arrange pickup points and term fares for a route.",
                stopTable, stopRouteFilter, add, edit, delete, refresh);
    }

    private Node createAssignmentPanel() {
        Button add = button("Assign Student", "primary");
        Button delete = button("Remove Assignment", "danger");
        Button status = button("Toggle Active", "neutral");
        Button refresh = button("Refresh", "neutral");
        add.setOnAction(e -> showAssignmentDialog());
        delete.setOnAction(e -> deleteSelectedAssignment());
        status.setOnAction(e -> toggleAssignmentActive());
        refresh.setOnAction(e -> runLoad(onLoadAssignments));
        assignmentTable.setItems(assignments);
        return panel("Student Transport", "Allocate students to routes and stops for a term.",
                assignmentTable, add, status, delete, refresh);
    }

    private Node createBoardingPanel() {
        Button add = button("Record Boarding", "primary");
        Button status = button("Update Status", "neutral");
        Button delete = button("Delete Log", "danger");
        Button refresh = button("Refresh", "neutral");
        add.setOnAction(e -> showBoardingDialog());
        status.setOnAction(e -> showBoardingStatusDialog());
        delete.setOnAction(e -> deleteSelectedBoardingLog());
        refresh.setOnAction(e -> runLoad(onLoadBoardingLogs));
        boardingLogTable.setItems(boardingLogs);
        return panel("Daily Boarding", "Record and review student transport attendance.",
                boardingLogTable, add, status, delete, refresh);
    }

    private void configureTables() {
        configureTable(vehicleTable);
        addColumn(vehicleTable, "Registration", TransportVehicle::getRegistrationNumber, 130);
        addColumn(vehicleTable, "Type", TransportVehicle::getVehicleType, 120);
        addColumn(vehicleTable, "Seats", v -> v.getCapacity(), 65);
        addColumn(vehicleTable, "Driver", TransportVehicle::getDriverName, 130);
        addColumn(vehicleTable, "Driver Phone", TransportVehicle::getDriverPhone, 120);
        addColumn(vehicleTable, "Attendant", TransportVehicle::getAttendantName, 130);
        addColumn(vehicleTable, "Status", TransportVehicle::getStatus, 100);

        configureTable(routeTable);
        addColumn(routeTable, "Code", Route::getCode, 90);
        addColumn(routeTable, "Route", Route::getName, 150);
        addColumn(routeTable, "Vehicle", Route::getVehicleRegNo, 130);
        addColumn(routeTable, "Capacity", r -> r.getVehicleCapacity(), 85);
        addColumn(routeTable, "Students", r -> r.getActiveStudentsCount(), 85);
        addColumn(routeTable, "Seats Available", Route::getAvailableSeats, 110);
        addColumn(routeTable, "Status", r -> r.isActive() ? "Active" : "Inactive", 90);
        routeTable.getSelectionModel().selectedItemProperty().addListener((obs, oldRoute, route) -> {
            if (route != null) {
                stopRouteFilter.setValue(route);
            }
        });

        configureTable(stopTable);
        addColumn(stopTable, "Order", s -> s.getStopOrder(), 65);
        addColumn(stopTable, "Stop", RouteStop::getName, 150);
        addColumn(stopTable, "Morning Pickup", s -> display(s.getMorningPickupTime()), 120);
        addColumn(stopTable, "Afternoon Drop-off", s -> display(s.getAfternoonDropoffTime()), 140);
        addColumn(stopTable, "Two-way Fee", s -> display(s.getTermFeeTwoWay()), 100);
        addColumn(stopTable, "One-way Fee", s -> display(s.getTermFeeOneWay()), 100);

        configureTable(assignmentTable);
        addColumn(assignmentTable, "Student", StudentTransportAssignment::getStudentName, 150);
        addColumn(assignmentTable, "Registration", StudentTransportAssignment::getStudentId, 120);
        addColumn(assignmentTable, "Route", StudentTransportAssignment::getRouteName, 140);
        addColumn(assignmentTable, "Stop", StudentTransportAssignment::getStopName, 140);
        addColumn(assignmentTable, "Trip", StudentTransportAssignment::getTripType, 105);
        addColumn(assignmentTable, "Term", StudentTransportAssignment::getTerm, 85);
        addColumn(assignmentTable, "Year", a -> a.getAcademicYear(), 70);
        addColumn(assignmentTable, "Fee", a -> display(a.getAgreedFee()), 95);
        addColumn(assignmentTable, "Status", a -> a.isActive() ? "Active" : "Inactive", 90);

        configureTable(boardingLogTable);
        addColumn(boardingLogTable, "Date", l -> display(l.getDate()), 100);
        addColumn(boardingLogTable, "Session", TransportBoardingLog::getSession, 90);
        addColumn(boardingLogTable, "Student", TransportBoardingLog::getStudentName, 150);
        addColumn(boardingLogTable, "Registration", TransportBoardingLog::getStudentId, 120);
        addColumn(boardingLogTable, "Route", TransportBoardingLog::getRouteName, 140);
        addColumn(boardingLogTable, "Status", TransportBoardingLog::getStatus, 100);
        addColumn(boardingLogTable, "Remarks", TransportBoardingLog::getRemarks, 200);
    }

    private void filterStops(Route route) {
        if (route == null) {
            stopTable.setItems(FXCollections.observableArrayList());
            return;
        }
        ObservableList<RouteStop> routeStops = FXCollections.observableArrayList();
        for (RouteStop stop : stops) {
            if (stop.getRouteId() == route.getId()) routeStops.add(stop);
        }
        stopTable.setItems(routeStops);
    }

    private ObservableList<RouteStop> stopsForRoute(Route route) {
        ObservableList<RouteStop> matching = FXCollections.observableArrayList();
        if (route != null) {
            for (RouteStop stop : stops) {
                if (stop.getRouteId() == route.getId()) matching.add(stop);
            }
        }
        return matching;
    }

    private void showVehicleDialog(TransportVehicle existing) {
        boolean editing = existing != null;
        TransportVehicle vehicle = editing ? copyVehicle(existing) : new TransportVehicle();
        TextField registration = new TextField(value(vehicle.getRegistrationNumber()));
        TextField type = new TextField(value(vehicle.getVehicleType()));
        TextField capacity = new TextField(editing ? Integer.toString(vehicle.getCapacity()) : "");
        TextField driver = new TextField(value(vehicle.getDriverName()));
        TextField driverPhone = new TextField(value(vehicle.getDriverPhone()));
        TextField attendant = new TextField(value(vehicle.getAttendantName()));
        TextField attendantPhone = new TextField(value(vehicle.getAttendantPhone()));
        ComboBox<String> status = new ComboBox<>(FXCollections.observableArrayList(VEHICLE_STATUSES));
        status.setValue(vehicle.getStatus() == null ? "active" : vehicle.getStatus());

        GridPane fields = formGrid(
                "Registration *", registration, "Vehicle type", type, "Capacity *", capacity,
                "Driver", driver, "Driver phone", driverPhone, "Attendant", attendant,
                "Attendant phone", attendantPhone, "Status", status);
        if (!showFormDialog(editing ? "Edit Vehicle" : "Add Vehicle", fields)) return;
        int seats;
        try {
            seats = Integer.parseInt(capacity.getText().trim());
            if (seats <= 0) throw new NumberFormatException();
        } catch (RuntimeException ex) {
            AlertHelper.warn("Invalid Capacity", "Enter a positive whole number for vehicle capacity.");
            return;
        }
        if (registration.getText().trim().isEmpty()) {
            AlertHelper.warn("Missing Registration", "Enter a vehicle registration number.");
            return;
        }
        vehicle.setSchoolId(schoolId);
        vehicle.setRegistrationNumber(registration.getText().trim());
        vehicle.setVehicleType(type.getText().trim());
        vehicle.setCapacity(seats);
        vehicle.setDriverName(blankToNull(driver.getText()));
        vehicle.setDriverPhone(blankToNull(driverPhone.getText()));
        vehicle.setAttendantName(blankToNull(attendant.getText()));
        vehicle.setAttendantPhone(blankToNull(attendantPhone.getText()));
        vehicle.setStatus(status.getValue());
        if (onSaveVehicle != null) onSaveVehicle.accept(vehicle);
    }

    private void showRouteDialog(Route existing) {
        boolean editing = existing != null;
        Route route = editing ? copyRoute(existing) : new Route();
        TextField name = new TextField(value(route.getName()));
        TextField code = new TextField(value(route.getCode()));
        ComboBox<TransportVehicle> vehicle = new ComboBox<>(vehicles);
        vehicle.setPromptText("No vehicle assigned");
        if (route.getVehicleId() != null) {
            vehicle.setValue(findVehicle(route.getVehicleId()));
        }
        TextArea description = new TextArea(value(route.getDescriptions()));
        description.setPrefRowCount(3);
        CheckBox active = new CheckBox("Route is active");
        active.setSelected(route.isActive());
        GridPane fields = formGrid("Route name *", name, "Route code *", code,
                "Assigned vehicle", vehicle, "Description", description, "Availability", active);
        if (!showFormDialog(editing ? "Edit Route" : "Add Route", fields)) return;
        if (name.getText().trim().isEmpty() || code.getText().trim().isEmpty()) {
            AlertHelper.warn("Incomplete Route", "Enter both a route name and route code.");
            return;
        }
        route.setSchoolId(schoolId);
        route.setName(name.getText().trim());
        route.setCode(code.getText().trim());
        route.setVehicleId(vehicle.getValue() == null ? null : vehicle.getValue().getId());
        route.setVehicleRegNo(vehicle.getValue() == null ? null : vehicle.getValue().getRegistrationNumber());
        route.setVehicleCapacity(vehicle.getValue() == null ? 0 : vehicle.getValue().getCapacity());
        route.setDescriptions(blankToNull(description.getText()));
        route.setActive(active.isSelected());
        if (onSaveRoute != null) onSaveRoute.accept(route);
    }

    private void showStopDialog(RouteStop existing) {
        boolean editing = existing != null;
        RouteStop stop = editing ? copyStop(existing) : new RouteStop();
        ComboBox<Route> route = new ComboBox<>(routes);
        route.setPromptText("Select route");
        if (editing) route.setValue(findRoute(stop.getRouteId()));
        else if (getSelectedRoute() != null) route.setValue(getSelectedRoute());
        TextField name = new TextField(value(stop.getName()));
        TextField order = new TextField(editing ? Integer.toString(stop.getStopOrder()) : "");
        TextField pickup = new TextField(display(stop.getMorningPickupTime()));
        TextField dropoff = new TextField(display(stop.getAfternoonDropoffTime()));
        TextField twoWayFee = new TextField(display(stop.getTermFeeTwoWay()));
        TextField oneWayFee = new TextField(display(stop.getTermFeeOneWay()));
        GridPane fields = formGrid("Route *", route, "Stop name *", name, "Stop order *", order,
                "Morning pickup (HH:mm)", pickup, "Afternoon drop-off (HH:mm)", dropoff,
                "Two-way term fee", twoWayFee, "One-way term fee", oneWayFee);
        if (!showFormDialog(editing ? "Edit Route Stop" : "Add Route Stop", fields)) return;
        int stopOrder;
        LocalTime morning;
        LocalTime afternoon;
        BigDecimal twoWay;
        BigDecimal oneWay;
        try {
            if (route.getValue() == null || name.getText().trim().isEmpty()) throw new IllegalArgumentException();
            stopOrder = Integer.parseInt(order.getText().trim());
            morning = LocalTime.parse(pickup.getText().trim());
            afternoon = LocalTime.parse(dropoff.getText().trim());
            twoWay = decimal(twoWayFee.getText());
            oneWay = decimal(oneWayFee.getText());
            if (stopOrder < 1 || twoWay.signum() < 0 || oneWay.signum() < 0) throw new IllegalArgumentException();
        } catch (RuntimeException ex) {
            AlertHelper.warn("Invalid Stop Details", "Choose a route and enter a name, positive order, valid times (HH:mm), and non-negative fees.");
            return;
        }
        stop.setRouteId(route.getValue().getId());
        stop.setRouteName(route.getValue().getName());
        stop.setName(name.getText().trim());
        stop.setStopOrder(stopOrder);
        stop.setMorningPickupTime(morning);
        stop.setAfternoonDropoffTime(afternoon);
        stop.setTermFeeTwoWay(twoWay);
        stop.setTermFeeOneWay(oneWay);
        if (onSaveStop != null) onSaveStop.accept(stop);
    }

    private void showAssignmentDialog() {
        StudentTransportAssignment assignment = new StudentTransportAssignment();
        ComboBox<String> student = new ComboBox<>(students);
        student.setEditable(true);
        student.setPromptText("Select or enter student registration");
        ComboBox<Route> route = new ComboBox<>(routes);
        route.setPromptText("Select route");
        ComboBox<RouteStop> stop = new ComboBox<>();
        stop.setPromptText("Select stop");
        assignmentRouteChoice = route;
        assignmentStopChoice = stop;
        route.valueProperty().addListener((obs, oldRoute, newRoute) -> {
            stop.setItems(stopsForRoute(newRoute));
            if (newRoute != null && onLoadStops != null) onLoadStops.accept(newRoute);
        });
        ComboBox<String> tripType = new ComboBox<>(FXCollections.observableArrayList(TRIP_TYPES));
        tripType.setValue(TRIP_TYPES[0]);
        TextField term = new TextField();
        term.setPromptText("e.g. Term 1");
        TextField year = new TextField(Integer.toString(LocalDate.now().getYear()));
        TextField fee = new TextField("0.00");
        DatePicker assignedDate = new DatePicker(LocalDate.now());
        CheckBox active = new CheckBox("Assignment is active");
        active.setSelected(true);
        GridPane fields = formGrid("Student *", student, "Route *", route, "Stop *", stop,
                "Trip type *", tripType, "Term *", term, "Academic year *", year,
                "Agreed term fee *", fee, "Assigned date", assignedDate, "Status", active);
        if (!showFormDialog("Assign Student to Transport", fields)) return;
        String studentId = student.getEditor().getText().trim();
        int academicYear;
        BigDecimal agreedFee;
        if (studentId.isEmpty() || route.getValue() == null || stop.getValue() == null
                || tripType.getValue() == null || term.getText().trim().isEmpty()) {
            AlertHelper.warn("Incomplete Assignment", "Choose a student, route, stop, trip type, and term.");
            return;
        }
        try {
            academicYear = Integer.parseInt(year.getText().trim());
            agreedFee = decimal(fee.getText());
            if (academicYear <= 0 || agreedFee.signum() < 0) throw new IllegalArgumentException();
        } catch (RuntimeException ex) {
            AlertHelper.warn("Invalid Assignment", "Enter a valid academic year and non-negative agreed fee.");
            return;
        }
        assignment.setSchoolId(schoolId);
        assignment.setStudentId(studentId);
        assignment.setRouteId(route.getValue().getId());
        assignment.setStopId(stop.getValue().getId());
        assignment.setRouteName(route.getValue().getName());
        assignment.setStopName(stop.getValue().getName());
        assignment.setTripType(tripType.getValue());
        assignment.setTerm(term.getText().trim());
        assignment.setAcademicYear(academicYear);
        assignment.setAgreedFee(agreedFee);
        assignment.setActive(active.isSelected());
        assignment.setAssignedDate(assignedDate.getValue());
        if (onSaveAssignment != null) onSaveAssignment.accept(assignment);
    }

    private void showBoardingDialog() {
        TransportBoardingLog log = new TransportBoardingLog();
        DatePicker date = new DatePicker(LocalDate.now());
        ComboBox<String> session = new ComboBox<>(FXCollections.observableArrayList(LOG_SESSIONS));
        session.setValue(LOG_SESSIONS[0]);
        ComboBox<Route> route = new ComboBox<>(routes);
        route.setPromptText("Select route");
        ComboBox<String> student = new ComboBox<>(students);
        student.setEditable(true);
        student.setPromptText("Select or enter registration");
        ComboBox<String> status = new ComboBox<>(FXCollections.observableArrayList(LOG_STATUSES));
        status.setValue(LOG_STATUSES[0]);
        TextArea remarks = new TextArea();
        remarks.setPrefRowCount(3);
        GridPane fields = formGrid("Date *", date, "Session *", session, "Route *", route,
                "Student *", student, "Status *", status, "Remarks", remarks);
        if (!showFormDialog("Record Boarding", fields)) return;
        String studentId = student.getEditor().getText().trim();
        if (date.getValue() == null || route.getValue() == null || studentId.isEmpty()) {
            AlertHelper.warn("Incomplete Boarding Log", "Choose a date, route, and student.");
            return;
        }
        log.setSchoolId(schoolId);
        log.setDate(date.getValue());
        log.setSession(session.getValue());
        log.setRouteId(route.getValue().getId());
        log.setRouteName(route.getValue().getName());
        log.setStudentId(studentId);
        log.setStudentName(studentId);
        log.setStatus(status.getValue());
        log.setRemarks(remarks.getText().trim());
        if (onSaveBoardingLog != null) onSaveBoardingLog.accept(log);
    }

    private void showBoardingStatusDialog() {
        TransportBoardingLog log = getSelectedBoardingLog();
        if (log == null) {
            AlertHelper.warn("No Boarding Log Selected", "Select a boarding log before updating its status.");
            return;
        }
        ComboBox<String> status = new ComboBox<>(FXCollections.observableArrayList(LOG_STATUSES));
        status.setValue(log.getStatus());
        VBox content = new VBox(8, new Label("New status"), status);
        content.setPadding(new Insets(12));
        if (!showFormDialog("Update Boarding Status", content) || status.getValue() == null) return;
        TransportBoardingLog updated = copyBoardingLog(log);
        updated.setStatus(status.getValue());
        if (onBoardingStatusChange != null) onBoardingStatusChange.accept(updated, status.getValue());
        else if (onSaveBoardingLog != null) onSaveBoardingLog.accept(updated);
    }

    private void deleteSelectedVehicle() {
        TransportVehicle selected = getSelectedVehicle();
        if (selected == null) {
            noSelection();
            return;
        }
        if (confirmDelete("vehicle " + value(selected.getRegistrationNumber()))) {
            if (onDeleteVehicle != null) onDeleteVehicle.accept(selected);
        }
    }

    private void deleteSelectedRoute() {
        Route selected = getSelectedRoute();
        if (selected == null) {
            noSelection();
            return;
        }
        if (confirmDelete("route " + value(selected.getName()))) {
            if (onDeleteRoute != null) onDeleteRoute.accept(selected);
        }
    }

    private void deleteSelectedStop() {
        RouteStop selected = getSelectedStop();
        if (selected == null) {
            noSelection();
            return;
        }
        if (confirmDelete("stop " + value(selected.getName()))) {
            if (onDeleteStop != null) onDeleteStop.accept(selected);
        }
    }

    private void deleteSelectedAssignment() {
        StudentTransportAssignment selected = getSelectedAssignment();
        if (selected == null) {
            noSelection();
            return;
        }
        if (confirmDelete("transport assignment for " + value(selected.getStudentName()))) {
            if (onDeleteAssignment != null) onDeleteAssignment.accept(selected);
        }
    }

    private void deleteSelectedBoardingLog() {
        TransportBoardingLog selected = getSelectedBoardingLog();
        if (selected == null) {
            noSelection();
            return;
        }
        if (confirmDelete("boarding log for " + value(selected.getStudentName()))) {
            if (onDeleteBoardingLog != null) onDeleteBoardingLog.accept(selected);
        }
    }

    private void cycleVehicleStatus() {
        TransportVehicle selected = getSelectedVehicle();
        if (selected == null) {
            noSelection();
            return;
        }
        TransportVehicle updated = copyVehicle(selected);
        updated.setStatus("active".equalsIgnoreCase(selected.getStatus()) ? "inactive" : "active");
        if (onVehicleStatusChange != null) onVehicleStatusChange.accept(updated);
        else if (onSaveVehicle != null) onSaveVehicle.accept(updated);
    }

    private void toggleRouteActive() {
        Route selected = getSelectedRoute();
        if (selected == null) {
            noSelection();
            return;
        }
        Route updated = copyRoute(selected);
        updated.setActive(!selected.isActive());
        if (onRouteStatusChange != null) onRouteStatusChange.accept(updated);
        else if (onSaveRoute != null) onSaveRoute.accept(updated);
    }

    private void toggleAssignmentActive() {
        StudentTransportAssignment selected = getSelectedAssignment();
        if (selected == null) {
            noSelection();
            return;
        }
        StudentTransportAssignment updated = copyAssignment(selected);
        updated.setActive(!selected.isActive());
        if (onAssignmentStatusChange != null) onAssignmentStatusChange.accept(updated);
        else if (onSaveAssignment != null) onSaveAssignment.accept(updated);
    }

    private boolean showFormDialog(String title, Node content) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.getDialogPane().getButtonTypes().setAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().setPrefWidth(540);
        return dialog.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    private GridPane formGrid(Object... labelControlPairs) {
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(14));
        for (int i = 0; i < labelControlPairs.length; i += 2) {
            Label label = new Label((String) labelControlPairs[i]);
            label.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");
            Node input = (Node) labelControlPairs[i + 1];
            if (input instanceof Region) ((Region) input).setMaxWidth(Double.MAX_VALUE);
            grid.add(label, 0, i / 2);
            grid.add(input, 1, i / 2);
            GridPane.setHgrow(input, Priority.ALWAYS);
        }
        return grid;
    }

    private Node panel(String title, String subtitle, TableView<?> table, Node... toolbarItems) {
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Label subtitleLabel = new Label(subtitle);
        subtitleLabel.setStyle("-fx-text-fill: #64748b;");
        HBox toolbar = new HBox(8, toolbarItems);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(10, 0, 10, 0));
        VBox card = new VBox(7, titleLabel, subtitleLabel, toolbar, table);
        card.setPadding(new Insets(16));
        card.setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0;");
        VBox.setVgrow(table, Priority.ALWAYS);
        return card;
    }

    private Button button(String text, String kind) {
        Button button = new Button(text);
        button.setStyle("primary".equals(kind)
                ? "-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 12; -fx-background-radius: 6;"
                : "danger".equals(kind)
                ? "-fx-background-color: #fee2e2; -fx-text-fill: #b91c1c; -fx-font-weight: bold; -fx-padding: 8 12; -fx-background-radius: 6;"
                : "-fx-background-color: #e2e8f0; -fx-text-fill: #1e293b; -fx-font-weight: bold; -fx-padding: 8 12; -fx-background-radius: 6;");
        return button;
    }

    private <T> void configureTable(TableView<T> table) {
        TableHelper.configureDefaults(table);
        table.setPlaceholder(new Label("No records to display"));
        table.setMinHeight(240);
    }

    private <T> void addColumn(TableView<T> table, String title, Function<T, ?> extractor, double width) {
        TableColumn<T, Object> column = new TableColumn<>(title);
        column.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleObjectProperty<>(extractor.apply(cell.getValue())));
        column.setMinWidth(width);
        table.getColumns().add(column);
    }

    private boolean confirmDelete(String subject) {
        return AlertHelper.confirm("Delete Transport Record", "Delete " + subject + "? This cannot be undone.");
    }

    private void noSelection() {
        AlertHelper.warn("No Selection", "Select a record first.");
    }

    private void runLoad(Runnable callback) {
        if (callback != null) callback.run();
    }

    private String value(String text) {
        return text == null ? "" : text;
    }

    private String blankToNull(String text) {
        return text == null || text.trim().isEmpty() ? null : text.trim();
    }

    private String display(Object value) {
        return value == null ? "" : value.toString();
    }

    private BigDecimal decimal(String raw) {
        return new BigDecimal(raw == null || raw.trim().isEmpty() ? "0" : raw.trim());
    }

    private TransportVehicle findVehicle(Long id) {
        if (id == null) return null;
        for (TransportVehicle item : vehicles) if (item.getId() == id) return item;
        return null;
    }

    private Route findRoute(long id) {
        for (Route item : routes) if (item.getId() == id) return item;
        return null;
    }

    private TransportVehicle copyVehicle(TransportVehicle source) {
        TransportVehicle copy = new TransportVehicle();
        copy.setId(source.getId());
        copy.setSchoolId(source.getSchoolId());
        copy.setRegistrationNumber(source.getRegistrationNumber());
        copy.setVehicleType(source.getVehicleType());
        copy.setCapacity(source.getCapacity());
        copy.setDriverName(source.getDriverName());
        copy.setDriverPhone(source.getDriverPhone());
        copy.setAttendantName(source.getAttendantName());
        copy.setAttendantPhone(source.getAttendantPhone());
        copy.setStatus(source.getStatus());
        copy.setCreatedAt(source.getCreatedAt());
        return copy;
    }

    private Route copyRoute(Route source) {
        Route copy = new Route();
        copy.setId(source.getId());
        copy.setSchoolId(source.getSchoolId());
        copy.setName(source.getName());
        copy.setCode(source.getCode());
        copy.setVehicleId(source.getVehicleId());
        copy.setDescriptions(source.getDescriptions());
        copy.setActive(source.isActive());
        copy.setVehicleRegNo(source.getVehicleRegNo());
        copy.setVehicleCapacity(source.getVehicleCapacity());
        copy.setActiveStudentsCount(source.getActiveStudentsCount());
        return copy;
    }

    private RouteStop copyStop(RouteStop source) {
        RouteStop copy = new RouteStop();
        copy.setId(source.getId());
        copy.setRouteId(source.getRouteId());
        copy.setRouteName(source.getRouteName());
        copy.setName(source.getName());
        copy.setStopOrder(source.getStopOrder());
        copy.setMorningPickupTime(source.getMorningPickupTime());
        copy.setAfternoonDropoffTime(source.getAfternoonDropoffTime());
        copy.setTermFeeTwoWay(source.getTermFeeTwoWay());
        copy.setTermFeeOneWay(source.getTermFeeOneWay());
        return copy;
    }

    private StudentTransportAssignment copyAssignment(StudentTransportAssignment source) {
        StudentTransportAssignment copy = new StudentTransportAssignment();
        copy.setId(source.getId());
        copy.setSchoolId(source.getSchoolId());
        copy.setStudentId(source.getStudentId());
        copy.setStudentName(source.getStudentName());
        copy.setRouteId(source.getRouteId());
        copy.setRouteName(source.getRouteName());
        copy.setStopId(source.getStopId());
        copy.setStopName(source.getStopName());
        copy.setTripType(source.getTripType());
        copy.setTerm(source.getTerm());
        copy.setAcademicYear(source.getAcademicYear());
        copy.setAgreedFee(source.getAgreedFee());
        copy.setActive(source.isActive());
        copy.setAssignedDate(source.getAssignedDate());
        return copy;
    }

    private TransportBoardingLog copyBoardingLog(TransportBoardingLog source) {
        TransportBoardingLog copy = new TransportBoardingLog();
        copy.setId(source.getId());
        copy.setSchoolId(source.getSchoolId());
        copy.setDate(source.getDate());
        copy.setSession(source.getSession());
        copy.setRouteId(source.getRouteId());
        copy.setRouteName(source.getRouteName());
        copy.setStudentId(source.getStudentId());
        copy.setStudentName(source.getStudentName());
        copy.setStatus(source.getStatus());
        copy.setLoggedById(source.getLoggedById());
        copy.setLoggedAt(source.getLoggedAt());
        copy.setRemarks(source.getRemarks());
        return copy;
    }

    public Node getRoot() { return root; }

    public long getSchoolId() { return schoolId; }
    public void setSchoolId(long schoolId) { this.schoolId = schoolId; }

    public TransportVehicle getSelectedVehicle() { return vehicleTable.getSelectionModel().getSelectedItem(); }
    public Route getSelectedRoute() { return routeTable.getSelectionModel().getSelectedItem(); }
    public RouteStop getSelectedStop() { return stopTable.getSelectionModel().getSelectedItem(); }
    public StudentTransportAssignment getSelectedAssignment() { return assignmentTable.getSelectionModel().getSelectedItem(); }
    public TransportBoardingLog getSelectedBoardingLog() { return boardingLogTable.getSelectionModel().getSelectedItem(); }

    public void setVehicles(List<TransportVehicle> items) {
        vehicles.setAll(items == null ? List.of() : items);
        vehicleTable.refresh();
    }
    public void setRoutes(List<Route> items) {
        routes.setAll(items == null ? List.of() : items);
        stopRouteFilter.setItems(routes);
        routeTable.refresh();
    }
    public void setStops(List<RouteStop> items) {
        stops.setAll(items == null ? List.of() : items);
        filterStops(stopRouteFilter.getValue());
        if (assignmentStopChoice != null) {
            assignmentStopChoice.setItems(stopsForRoute(
                    assignmentRouteChoice == null ? null : assignmentRouteChoice.getValue()));
        }
    }
    public void setAssignments(List<StudentTransportAssignment> items) {
        assignments.setAll(items == null ? List.of() : items);
        assignmentTable.refresh();
    }
    public void setBoardingLogs(List<TransportBoardingLog> items) {
        boardingLogs.setAll(items == null ? List.of() : items);
        boardingLogTable.refresh();
    }
    public void setAvailableStudents(List<String> registrationNumbers) {
        students.setAll(registrationNumbers == null ? List.of() : registrationNumbers);
    }

    public void setOnLoadVehicles(Runnable callback) { onLoadVehicles = callback; }
    public void setOnLoadRoutes(Runnable callback) { onLoadRoutes = callback; }
    public void setOnLoadStops(Consumer<Route> callback) { onLoadStops = callback; }
    public void setOnLoadAssignments(Runnable callback) { onLoadAssignments = callback; }
    public void setOnLoadBoardingLogs(Runnable callback) { onLoadBoardingLogs = callback; }
    public void setOnSaveVehicle(Consumer<TransportVehicle> callback) { onSaveVehicle = callback; }
    public void setOnDeleteVehicle(Consumer<TransportVehicle> callback) { onDeleteVehicle = callback; }
    public void setOnSaveRoute(Consumer<Route> callback) { onSaveRoute = callback; }
    public void setOnDeleteRoute(Consumer<Route> callback) { onDeleteRoute = callback; }
    public void setOnSaveStop(Consumer<RouteStop> callback) { onSaveStop = callback; }
    public void setOnDeleteStop(Consumer<RouteStop> callback) { onDeleteStop = callback; }
    public void setOnSaveAssignment(Consumer<StudentTransportAssignment> callback) { onSaveAssignment = callback; }
    public void setOnDeleteAssignment(Consumer<StudentTransportAssignment> callback) { onDeleteAssignment = callback; }
    public void setOnSaveBoardingLog(Consumer<TransportBoardingLog> callback) { onSaveBoardingLog = callback; }
    public void setOnDeleteBoardingLog(Consumer<TransportBoardingLog> callback) { onDeleteBoardingLog = callback; }
    public void setOnVehicleStatusChange(Consumer<TransportVehicle> callback) { onVehicleStatusChange = callback; }
    public void setOnRouteStatusChange(Consumer<Route> callback) { onRouteStatusChange = callback; }
    public void setOnAssignmentStatusChange(Consumer<StudentTransportAssignment> callback) { onAssignmentStatusChange = callback; }
    public void setOnBoardingStatusChange(BiConsumer<TransportBoardingLog, String> callback) { onBoardingStatusChange = callback; }
}
