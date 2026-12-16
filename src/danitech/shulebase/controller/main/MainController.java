package danitech.shulebase.controller.main;

import danitech.shulebase.controller.dashboard.DashboardController;
import danitech.shulebase.controller.student.StudentFeeController;
import danitech.shulebase.controller.student.StudentProfileController;
import danitech.shulebase.dao.core.DashboardDao;
import danitech.shulebase.dao.student.StudentInfoDao;
import danitech.shulebase.dao.student.FeeDao;
import danitech.shulebase.session.Sessions;
import danitech.shulebase.view.dashboard.DashboardView;
import danitech.shulebase.view.main.MainShellView;
import danitech.shulebase.view.student.MainStudentView;
import danitech.shulebase.view.student.StudentAcademicsView;
import danitech.shulebase.view.student.StudentAttendanceView;
import danitech.shulebase.view.student.StudentFeeView;
import danitech.shulebase.view.student.StudentLeaveView;
import danitech.shulebase.view.student.StudentProfileView;
import danitech.shulebase.view.teacher.TeacherAttendanceView;
import danitech.shulebase.view.teacher.TeacherLeaveView;
import danitech.shulebase.view.teacher.TeacherProfileView;
import danitech.shulebase.view.teacher.TeacherRoleView;
import javafx.collections.FXCollections;
import javafx.scene.Parent;

public class MainController {
    private final MainShellView shell;

    // Dashboard & Student Views
    private final DashboardView dashboardView;
    private final MainStudentView studentMainView;
    private final StudentProfileView studentProfileView;
    private final StudentFeeView studentFeeView;
    private final StudentAttendanceView studentAttendanceView;
    private final StudentAcademicsView studentAcademicsView;
    private final StudentLeaveView studentLeaveView;

    // Teacher Views
    private final TeacherProfileView teacherProfileView;
    private final TeacherRoleView teacherRoleView;
    private final TeacherAttendanceView teacherAttendanceView;
    private final TeacherLeaveView teacherLeaveView;

    // Controllers
    private final DashboardController dashboardController;
    private final StudentProfileController studentProfileController;
    private final StudentFeeController studentFeeController;

    public MainController(MainShellView shell) {
        this.shell = shell;

        long schoolId = Sessions.getSchoolId();
        String schoolName = Sessions.getSchoolName();

        // 1. Instantiate Views
        this.dashboardView = new DashboardView();
        this.studentMainView = new MainStudentView();
        this.studentProfileView = new StudentProfileView();
        this.studentFeeView = new StudentFeeView();
        this.studentAttendanceView = new StudentAttendanceView();
        this.studentAcademicsView = new StudentAcademicsView();
        this.studentLeaveView = new StudentLeaveView();

        this.teacherProfileView = new TeacherProfileView();
        this.teacherRoleView = new TeacherRoleView();
        this.teacherAttendanceView = new TeacherAttendanceView();
        this.teacherLeaveView = new TeacherLeaveView();

        // 2. Instantiate DAOs & Controllers
        this.dashboardController = new DashboardController(dashboardView, new DashboardDao(), schoolId);
        this.studentProfileController = new StudentProfileController(studentProfileView, new StudentInfoDao());
        this.studentFeeController = new StudentFeeController(studentFeeView, new FeeDao());

//        studentFeeController.loadStudentFees(student.registrationNo(), summary);

        registerShellViews();
        bindNavigation();
        bindCrossViewSync();
    }

    private void registerShellViews() {
        shell.registerView(MainShellView.NavSection.DASHBOARD, dashboardView.getRoot());
        shell.registerView(MainShellView.NavSection.STUDENT_DASHBOARD, studentMainView.getRoot());
        shell.registerView(MainShellView.NavSection.STUDENT_DIRECTORY, studentProfileView.getRoot());
        shell.registerView(MainShellView.NavSection.STUDENT_FEES, studentFeeView.getRoot());
        shell.registerView(MainShellView.NavSection.STUDENT_ACADEMICS, studentAcademicsView.getRoot());
        shell.registerView(MainShellView.NavSection.STUDENT_ATTENDANCE, studentAttendanceView.getRoot());
        shell.registerView(MainShellView.NavSection.STUDENT_LEAVE, studentLeaveView.getRoot());

        shell.registerView(MainShellView.NavSection.TEACHER_DIRECTORY, teacherProfileView.getRoot());
        shell.registerView(MainShellView.NavSection.TEACHER_ROLES, teacherRoleView.getRoot());
        shell.registerView(MainShellView.NavSection.TEACHER_ATTENDANCE, teacherAttendanceView.getRoot());
        shell.registerView(MainShellView.NavSection.TEACHER_LEAVE, teacherLeaveView.getRoot());

        shell.navigateTo(MainShellView.NavSection.DASHBOARD);
    }

    private void bindNavigation() {
        dashboardController.setOnQuickAction(action -> {
            switch (action) {
                case REGISTER_STUDENT -> shell.navigateTo(MainShellView.NavSection.STUDENT_DIRECTORY);
                case RECORD_FEE_PAYMENT -> shell.navigateTo(MainShellView.NavSection.STUDENT_FEES);
                case MARK_ATTENDANCE -> shell.navigateTo(MainShellView.NavSection.STUDENT_ATTENDANCE);
                case ENTER_CBC_ASSESSMENT -> shell.navigateTo(MainShellView.NavSection.STUDENT_ACADEMICS);
                case MANAGE_TEACHERS -> shell.navigateTo(MainShellView.NavSection.TEACHER_DIRECTORY);
                case MANAGE_TIMETABLE, MANAGE_TRANSPORT, SCHOOL_SETTINGS ->
                        shell.navigateTo(MainShellView.NavSection.DASHBOARD);
            }
        });

        studentProfileView.setOnBackToDashboard(() ->
                shell.navigateTo(MainShellView.NavSection.STUDENT_DASHBOARD)
        );
    }

    private void bindCrossViewSync() {
        studentProfileController.setOnStudentSelected(student -> {
            String fullName = student.fullName();
            String gradeStream = formatGradeStream(student.grade(), student.stream());
            String summary = student.registrationNo() + " - " + fullName + " (" + gradeStream + ")";

            studentFeeView.setStudentFeeContext(
                    student.registrationNo(), summary, 0.0, FXCollections.observableArrayList()
            );
            studentAttendanceView.setStudentContext(
                    student.registrationNo(), fullName, student.gender(), summary
            );
        });

        studentProfileController.setOnDataChanged(dashboardController::refreshMetrics);
    }

    private String formatGradeStream(String grade, String stream) {
        String g = grade == null ? "" : grade.trim();
        String s = stream == null ? "" : stream.trim();
        return s.isEmpty() ? g : g + " " + s;
    }

    public Parent getRoot() {
        return shell.getRoot();
    }
}