package danitech.shulebase.controller.dashboard;

import danitech.shulebase.dao.core.DashboardDao;
import danitech.shulebase.dao.core.DashboardDao.ActivityItem;
import danitech.shulebase.dao.core.DashboardDao.DashboardStats;
import danitech.shulebase.session.Sessions;
import danitech.shulebase.util.AlertHelper;
import danitech.shulebase.util.DateHelper;
import danitech.shulebase.view.dashboard.DashboardView;
import danitech.shulebase.view.dashboard.DashboardView.QuickAction;
import danitech.shulebase.view.dashboard.DashboardView.RecentActivityRow;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.SQLException;
import java.util.function.Consumer;

public class DashboardController {
    private final DashboardView view;
    private final DashboardDao dashboardDao;
    private final long schoolId;

    private Consumer<QuickAction> onQuickAction;

    public DashboardController(DashboardView view, DashboardDao dashboardDao) {
        this(view, dashboardDao, Sessions.getSchoolId());
    }

    public DashboardController(DashboardView view, DashboardDao dashboardDao, long schoolId) {
        this.view = view;
        this.dashboardDao = dashboardDao;
        this.schoolId = schoolId > 0 ? schoolId : Sessions.getSchoolId();

        bindEvents();
        refreshMetrics();
    }

    private void bindEvents() {
        view.setOnRefreshRequested(this::refreshMetrics);
        view.setOnQuickAction(action -> {
            if (onQuickAction != null) {
                onQuickAction.accept(action);
            }
        });
    }

    public void refreshMetrics() {
        long activeSchoolId = schoolId > 0 ? schoolId : Sessions.getSchoolId();
        if (activeSchoolId <= 0) {
            return;
        }

        Integer year = view.getSelectedYear();
        String term = view.getSelectedTerm();
        String grade = view.getSelectedGrade();
        String stream = view.getSelectedStream();

        try {
            DashboardStats stats = dashboardDao.loadStats(activeSchoolId, year, term, grade, stream);

            int displayYear = year != null ? year : DateHelper.currentYear();
            String displayTerm = term != null ? term : DateHelper.inferCurrentTerm();
            view.setAcademicContext(displayYear, displayTerm);

            view.setLearnerMetrics(stats.totalStudents(), stats.maleStudents(), stats.femaleStudents());
            view.setTeacherMetrics(stats.totalTeachers(), stats.teachersOnLeave(), stats.classTeachersCount());
            view.setFeeMetrics(stats.feeCollected(), stats.feeExpected());

            int totalMarkedToday = stats.presentToday() + stats.absentToday();
            double presentRate = totalMarkedToday <= 0 ? 0.0 : (stats.presentToday() * 100.0) / totalMarkedToday;
            view.setAttendanceMetrics(presentRate, stats.presentToday(), stats.absentToday());

            view.setClassDistribution(stats.studentsPerGrade(), stats.totalStudents());

            ObservableList<RecentActivityRow> rows = FXCollections.observableArrayList();
            for (ActivityItem item : stats.recentActivities()) {
                rows.add(new RecentActivityRow(
                        item.timestamp(),
                        item.category(),
                        item.description(),
                        item.statusOrAmount()
                ));
            }
            view.setRecentActivities(rows);
        } catch (SQLException ex) {
            AlertHelper.error("Dashboard Load Error", "Failed to load dashboard metrics: " + ex.getMessage());
        }
    }

    public void setGradesAndStreams(ObservableList<String> grades, ObservableList<String> streams) {
        view.setAvailableGradesAndStreams(grades, streams);
    }

    public void setOnQuickAction(Consumer<QuickAction> onQuickAction) {
        this.onQuickAction = onQuickAction;
    }
}