package danitech.shulebase;

import danitech.shulebase.config.AppSession;
import danitech.shulebase.controller.auth.AuthController;
import danitech.shulebase.dao.core.DashboardDao;
import danitech.shulebase.dao.core.AnnouncementDao;
import danitech.shulebase.dao.core.LearningAreaDao;
import danitech.shulebase.dao.core.RegConfigDao;
import danitech.shulebase.dao.student.CbcAcademicsDao;
import danitech.shulebase.dao.student.FeeDao;
import danitech.shulebase.dao.student.GradeFeeConfigDao;
import danitech.shulebase.dao.student.LeaveManagementDao;
import danitech.shulebase.dao.student.StudentAttendanceDao;
import danitech.shulebase.dao.student.StudentInfoDao;
import danitech.shulebase.dao.student.GradeStreamConfigDao;
import danitech.shulebase.dao.timetable.TimetableDao;
import danitech.shulebase.dao.transport.TransportDao;
import danitech.shulebase.dao.teacher.TeacherAttendanceDao;
import danitech.shulebase.dao.teacher.TeacherInfoDao;
import danitech.shulebase.dao.teacher.TeacherLeaveDao;
import danitech.shulebase.dao.teacher.TeachersRoleDao;
import danitech.shulebase.model.core.Users;
import danitech.shulebase.model.student.Fee;
import danitech.shulebase.model.student.FeeActivity;
import danitech.shulebase.model.student.GradeFeeConfig;
import danitech.shulebase.model.student.GradeStreamConfig;
import danitech.shulebase.model.student.LearnerCompetency;
import danitech.shulebase.model.student.LearningAreaMark;
import danitech.shulebase.model.student.LeaveManagement;
import danitech.shulebase.model.student.ReportCardComment;
import danitech.shulebase.model.student.StudentInfo;
import danitech.shulebase.model.student.StudentAttendance;
import danitech.shulebase.model.student.SubStrandMark;
import danitech.shulebase.model.student.Strand;
import danitech.shulebase.model.student.SubStrand;
import danitech.shulebase.model.teacher.TeacherInfo;
import danitech.shulebase.model.teacher.TeacherAttendance;
import danitech.shulebase.model.teacher.TeacherLeave;
import danitech.shulebase.model.teacher.TeachersRole;
import danitech.shulebase.model.core.LearningArea;
import danitech.shulebase.model.core.Announcement;
import danitech.shulebase.model.core.RegConfig;
import danitech.shulebase.model.timetable.TimetableEntry;
import danitech.shulebase.model.timetable.TimetableSlot;
import danitech.shulebase.model.transport.Route;
import danitech.shulebase.model.transport.RouteStop;
import danitech.shulebase.model.transport.StudentTransportAssignment;
import danitech.shulebase.model.transport.TransportBoardingLog;
import danitech.shulebase.model.transport.TransportVehicle;
import danitech.shulebase.view.auth.LoginView;
import danitech.shulebase.view.config.FeeSettingsView;
import danitech.shulebase.view.config.GradeStreamView;
import danitech.shulebase.view.config.CurriculumSettingsView;
import danitech.shulebase.view.config.TimetableView;
import danitech.shulebase.view.config.RegistrationSettingsView;
import danitech.shulebase.view.core.AnnouncementsView;
import danitech.shulebase.view.transport.TransportView;
import danitech.shulebase.view.dashboard.DashboardView;
import danitech.shulebase.view.main.MainShellView;
import danitech.shulebase.view.student.AcademicsTab;
import danitech.shulebase.view.student.AttendanceTab;
import danitech.shulebase.view.student.FeeTab;
import danitech.shulebase.view.student.LeaveTab;
import danitech.shulebase.view.student.ProfileTab;
import danitech.shulebase.util.AlertHelper;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.time.LocalTime;
import java.math.BigDecimal;
import java.util.Map;
import java.util.LinkedHashMap;

public final class Main extends Application {
    private final AuthController authController = new AuthController();
    private Stage stage;
    private ProfileTab.StudentRow selectedStudent;
    private danitech.shulebase.view.teacher.ProfileTab.TeacherRow selectedTeacher;

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        stage.setTitle("ShuleBase");
        stage.setMinWidth(980);
        stage.setMinHeight(650);
        showLogin();
        stage.show();
    }

    private void showLogin() {
        LoginView loginView = new LoginView();
        loginView.setOnLogin((username, password) -> authenticate(loginView, username, password));
        stage.setScene(new Scene(loginView.getRoot(), 1000, 680));
    }

    private void authenticate(LoginView loginView, String username, String password) {
        loginView.clearError();
        loginView.setBusy(true);
        Task<Users> task = new Task<>() {
            @Override
            protected Users call() throws Exception {
                return authController.authenticate(username, password);
            }
        };
        task.setOnSucceeded(event -> {
            loginView.setBusy(false);
            Users user = task.getValue();
            if (user == null) {
                loginView.showError("The username or password is incorrect.");
                return;
            }
            if (!AuthController.isSchoolAdmin(user)) {
                loginView.showError("Sign in with a school administrator account for an assigned school.");
                return;
            }
            AppSession.setCurrentUser(user);
            openSchoolAdminPortal(user);
        });
        task.setOnFailed(event -> {
            loginView.setBusy(false);
            Throwable error = task.getException();
            loginView.showError("Unable to sign in: " +
                    (error == null || error.getMessage() == null ? "database error" : error.getMessage()));
        });
        Thread thread = new Thread(task, "shulebase-authentication");
        thread.setDaemon(true);
        thread.start();
    }

    private void openSchoolAdminPortal(Users user) {
        MainShellView shell = new MainShellView();
        DashboardView dashboard = new DashboardView();
        shell.registerView(MainShellView.NavSection.DASHBOARD, dashboard.getRoot());
        shell.setAdminDisplayName(user.getUsername());
        shell.setSchoolBadge(user.getSchoolName());

        ProfileTab studentDirectory = new ProfileTab();
        FeeTab studentFees = new FeeTab();
        AttendanceTab studentAttendance = new AttendanceTab();
        AcademicsTab studentAcademics = new AcademicsTab();
        LeaveTab studentLeave = new LeaveTab();
        shell.registerView(MainShellView.NavSection.STUDENT_DIRECTORY, studentDirectory.getRoot());
        shell.registerView(MainShellView.NavSection.STUDENT_FEES, studentFees.getRoot());
        shell.registerView(MainShellView.NavSection.STUDENT_ATTENDANCE, studentAttendance.getRoot());
        shell.registerView(MainShellView.NavSection.STUDENT_ACADEMICS, studentAcademics.getRoot());
        shell.registerView(MainShellView.NavSection.STUDENT_LEAVE, studentLeave.getRoot());
        connectStudentModules(studentDirectory, studentFees, studentAttendance, studentAcademics,
                studentLeave, shell);

        danitech.shulebase.view.teacher.ProfileTab teacherDirectory =
                new danitech.shulebase.view.teacher.ProfileTab();
        danitech.shulebase.view.teacher.AttendanceTab teacherAttendance =
                new danitech.shulebase.view.teacher.AttendanceTab();
        danitech.shulebase.view.teacher.RoleTab teacherRoles =
                new danitech.shulebase.view.teacher.RoleTab();
        danitech.shulebase.view.teacher.LeaveTab teacherLeave =
                new danitech.shulebase.view.teacher.LeaveTab();
        shell.registerView(MainShellView.NavSection.TEACHER_DIRECTORY, teacherDirectory.getRoot());
        shell.registerView(MainShellView.NavSection.TEACHER_ATTENDANCE, teacherAttendance.getRoot());
        shell.registerView(MainShellView.NavSection.TEACHER_ROLES, teacherRoles.getRoot());
        shell.registerView(MainShellView.NavSection.TEACHER_LEAVE, teacherLeave.getRoot());
        connectTeacherModules(teacherDirectory, teacherAttendance, teacherRoles, teacherLeave, shell);

        TimetableView timetable = new TimetableView();
        shell.registerView(MainShellView.NavSection.TIMETABLE, timetable.getRoot());
        connectTimetableModule(timetable);
        TransportView transport = new TransportView();
        shell.registerView(MainShellView.NavSection.TRANSPORT, transport.getRoot());
        connectTransportModule(transport);
        GradeStreamView gradeStreams = new GradeStreamView();
        shell.registerView(MainShellView.NavSection.SETTINGS_GRADE_STREAM, gradeStreams.getRoot());
        connectGradeStreams(gradeStreams);
        FeeSettingsView feeSettings = new FeeSettingsView();
        shell.registerView(MainShellView.NavSection.SETTINGS_FEES, feeSettings.getRoot());
        connectFeeSettings(feeSettings);
        CurriculumSettingsView curriculumSettings = new CurriculumSettingsView();
        shell.registerView(MainShellView.NavSection.SETTINGS_LEARNING_AREAS, curriculumSettings.getRoot());
        connectCurriculumSettings(curriculumSettings);
        RegistrationSettingsView registrationSettings = new RegistrationSettingsView();
        AnnouncementsView announcements = new AnnouncementsView();
        shell.registerView(MainShellView.NavSection.SETTINGS_REGISTRATION, registrationSettings.getRoot());
        shell.registerView(MainShellView.NavSection.SETTINGS_ANNOUNCEMENTS, announcements.getRoot());
        connectRegistrationSettings(registrationSettings);
        connectAnnouncements(announcements);

        dashboard.setOnQuickAction(action -> shell.navigateTo(switch (action) {
            case REGISTER_STUDENT -> MainShellView.NavSection.STUDENT_DIRECTORY;
            case RECORD_FEE_PAYMENT -> MainShellView.NavSection.STUDENT_FEES;
            case MARK_ATTENDANCE -> MainShellView.NavSection.STUDENT_ATTENDANCE;
            case ENTER_CBC_ASSESSMENT -> MainShellView.NavSection.STUDENT_ACADEMICS;
            case MANAGE_TEACHERS -> MainShellView.NavSection.TEACHER_DIRECTORY;
            case MANAGE_TIMETABLE -> MainShellView.NavSection.TIMETABLE;
            case MANAGE_TRANSPORT -> MainShellView.NavSection.TRANSPORT;
            case SCHOOL_SETTINGS -> MainShellView.NavSection.SETTINGS_GRADE_STREAM;
        }));
        dashboard.setOnRefreshRequested(() -> refreshDashboard(dashboard));
        shell.setOnLogout(() -> {
            AppSession.clear();
            showLogin();
        });

        stage.setScene(new Scene(shell.getRoot(), 1440, 900));
        refreshDashboard(dashboard);
    }

    private void connectStudentModules(
            ProfileTab directory,
            FeeTab fees,
            AttendanceTab attendance,
            AcademicsTab academics,
            LeaveTab leave,
            MainShellView shell
    ) {
        long schoolId = AppSession.getSchoolId();
        String schoolName = AppSession.getSchoolName();
        StudentInfoDao studentDao = new StudentInfoDao();
        FeeDao feeDao = new FeeDao();
        GradeFeeConfigDao feeConfigDao = new GradeFeeConfigDao();
        GradeStreamConfigDao gradeStreamDao = new GradeStreamConfigDao();
        RegConfigDao regConfigDao = new RegConfigDao();
        StudentAttendanceDao attendanceDao = new StudentAttendanceDao();
        LeaveManagementDao leaveDao = new LeaveManagementDao();
        CbcAcademicsDao academicsDao = new CbcAcademicsDao();
        LearningAreaDao learningAreaDao = new LearningAreaDao();

        loadSchoolData("shulebase-student-class-options", "Student classes", () -> new ClassOptions(
                        gradeStreamDao.findDistinctGrades(schoolId),
                        gradeStreamDao.findStreamsForGrade(schoolId, null)),
                options -> directory.setAvailableGradesAndStreams(
                        FXCollections.observableArrayList(options.grades()),
                        FXCollections.observableArrayList(options.streams())));

        directory.setOnGenerateNextRegNo(() -> runDatabaseTask(
                "shulebase-next-student-registration", "Student registration number",
                () -> regConfigDao.generateNextRegistrationNo(schoolId, "student"),
                directory::setNextRegistrationNo));

        directory.setOnStudentSelected(student -> {
            selectedStudent = student;
            shell.setContextBadge(student.registrationNo() + " — " + student.fullName());
            fees.setStudentFeeContext(student.registrationNo(), student.fullName(), 0, FXCollections.observableArrayList());
            attendance.setStudentContext(student.registrationNo(), student.fullName(), student.gender(),
                    student.registrationNo() + " — " + student.fullName());
            leave.setStudentContext(student.registrationNo(), student.fullName(), student.phone(),
                    student.registrationNo() + " — " + student.fullName());
            loadStudentFees(student, fees, feeDao, feeConfigDao, schoolId);
            loadStudentAttendance(student, attendance, attendanceDao, schoolId);
            loadStudentLeave(student, leave, leaveDao, schoolId);
            loadStudentAcademics(student, academics, academicsDao, learningAreaDao, schoolId);
        });
        directory.setOnSaveStudent(row -> runDatabaseTask(
                "shulebase-save-student",
                "Students",
                () -> {
                    StudentInfo student = toStudentInfo(row, schoolId);
                    if (row.isNew()) studentDao.create(student, schoolName);
                    else studentDao.update(student, schoolName);
                    return studentDao.findBySchool(schoolId);
                },
                students -> {
                    directory.setStudents(FXCollections.observableArrayList(
                            students.stream().map(Main::toStudentRow).toList()));
                    directory.resetForm();
                }
        ));
        directory.setOnDeleteStudent(row -> runDatabaseTask(
                "shulebase-delete-student",
                "Students",
                () -> {
                    studentDao.delete(schoolId, row.registrationNo());
                    return studentDao.findBySchool(schoolId);
                },
                students -> {
                    if (selectedStudent != null && selectedStudent.registrationNo().equals(row.registrationNo())) {
                        selectedStudent = null;
                        shell.setContextBadge("");
                    }
                    directory.setStudents(FXCollections.observableArrayList(
                            students.stream().map(Main::toStudentRow).toList()));
                }
        ));
        loadSchoolData("shulebase-students", "Students", () -> studentDao.findBySchool(schoolId), students ->
                directory.setStudents(FXCollections.observableArrayList(
                        students.stream().map(Main::toStudentRow).toList())));

        fees.setOnRecordPayment(row -> {
            if (!requireSelectedStudent("Students")) return;
            ProfileTab.StudentRow student = selectedStudent;
            runDatabaseTask("shulebase-save-fee", "Student fees", () -> {
                Fee fee = new Fee();
                fee.setRegistrationNoId(student.registrationNo());
                fee.setSchoolId(schoolId);
                fee.setModeOfPayment(row.modeOfPayment());
                fee.setTransactionCode(row.transactionCode());
                fee.setAmount(BigDecimal.valueOf(row.amount()));
                fee.setCheckoutId(row.checkoutId());
                fee.setDateOfPayment(row.dateOfPayment());
                fee.setTime(LocalTime.now());
                fee.setTerm(row.term());
                fee.setYear(row.year());
                fee.setStatus(row.status());
                feeDao.create(fee);
                return feeDao.findByStudent(schoolId, student.registrationNo());
            }, payments -> refreshStudentFees(student, fees, feeConfigDao, payments, schoolId));
        });
        fees.setOnDeletePayment(row -> {
            ProfileTab.StudentRow student = selectedStudent;
            runDatabaseTask("shulebase-delete-fee", "Student fees", () -> {
                feeDao.delete(row.id(), schoolId);
                return feeDao.findByStudent(schoolId, row.registrationNo());
            }, payments -> refreshStudentFees(student, fees, feeConfigDao, payments, schoolId));
        });
        fees.setOnUpdateStatus((row, status) -> {
            ProfileTab.StudentRow student = selectedStudent;
            runDatabaseTask("shulebase-update-fee", "Student fees", () -> {
                feeDao.updateStatus(row.id(), schoolId, status);
                return feeDao.findByStudent(schoolId, row.registrationNo());
            }, payments -> refreshStudentFees(student, fees, feeConfigDao, payments, schoolId));
        });

        attendance.setOnRecordAttendance(row -> {
            if (!requireSelectedStudent("Students")) return;
            ProfileTab.StudentRow student = selectedStudent;
            runDatabaseTask("shulebase-save-student-attendance", "Student attendance", () -> {
                StudentAttendance record = new StudentAttendance();
                record.setSchoolId(schoolId);
                record.setRegistrationNoId(student.registrationNo());
                record.setDateOfAttendance(row.dateOfAttendance());
                record.setTerm(row.term());
                record.setTime(parseTime(row.time()));
                record.setYear(row.year());
                record.setStatus(row.status());
                attendanceDao.create(record);
                return attendanceDao.findRecords(schoolId, student.registrationNo(),
                        attendance.getFromDate(), attendance.getToDate());
            }, records -> refreshStudentAttendance(student, attendance, records));
        });
        attendance.setOnDeleteAttendance(row -> {
            ProfileTab.StudentRow student = selectedStudent;
            runDatabaseTask("shulebase-delete-student-attendance", "Student attendance", () -> {
                    attendanceDao.delete(row.id(), schoolId);
                    return attendanceDao.findRecords(schoolId, row.registrationNo(),
                            attendance.getFromDate(), attendance.getToDate());
                }, records -> refreshStudentAttendance(student, attendance, records));
        });
        attendance.setOnDateRangeChanged((from, to) -> {
            if (selectedStudent == null) return;
            ProfileTab.StudentRow student = selectedStudent;
            runDatabaseTask("shulebase-filter-student-attendance", "Student attendance",
                    () -> attendanceDao.findRecords(schoolId, student.registrationNo(), from, to),
                    records -> refreshStudentAttendance(student, attendance, records));
        });

        leave.setOnSaveLeave(row -> {
            if (!requireSelectedStudent("Students")) return;
            ProfileTab.StudentRow student = selectedStudent;
            runDatabaseTask("shulebase-save-student-leave", "Student leave", () -> {
                LeaveManagement record = toLeaveManagement(row, schoolId, student.registrationNo());
                leaveDao.save(record);
                return leaveDao.findBySchool(schoolId, student.registrationNo());
            }, records -> refreshStudentLeave(student, leave, records));
        });
        leave.setOnDeleteLeave(row -> {
            ProfileTab.StudentRow student = selectedStudent;
            runDatabaseTask("shulebase-delete-student-leave", "Student leave", () -> {
                leaveDao.delete(row.id(), schoolId);
                return leaveDao.findBySchool(schoolId, row.studentId());
            }, records -> refreshStudentLeave(student, leave, records));
        });
        leave.setOnStatusChanged((row, status) -> {
            ProfileTab.StudentRow student = selectedStudent;
            runDatabaseTask("shulebase-review-student-leave", "Student leave", () -> {
                    leaveDao.updateStatus(row.id(), schoolId, status);
                    return leaveDao.findBySchool(schoolId, row.studentId());
                }, records -> refreshStudentLeave(student, leave, records));
        });

        connectStudentAcademics(academics, academicsDao, learningAreaDao, schoolId);
    }

    private boolean requireSelectedStudent(String module) {
        if (selectedStudent != null) return true;
        AlertHelper.warn(module, "Select a student from Students > Directory first.");
        return false;
    }

    private void loadStudentFees(
            ProfileTab.StudentRow student,
            FeeTab view,
            FeeDao feeDao,
            GradeFeeConfigDao configDao,
            long schoolId
    ) {
        runDatabaseTask("shulebase-student-fees", "Student fees", () -> {
            double expected = configDao.getExpectedFeeForGrade(schoolId, student.grade()).doubleValue();
            return new StudentFeeState(expected, feeDao.findByStudent(schoolId, student.registrationNo()));
        }, state -> refreshStudentFees(student, view, configDao, state.payments(), schoolId, state.expected()));
    }

    private void refreshStudentFees(
            ProfileTab.StudentRow student,
            FeeTab view,
            GradeFeeConfigDao configDao,
            java.util.List<Fee> payments,
            long schoolId
    ) {
        if (student == null || !student.equals(selectedStudent)) return;
        runDatabaseTask("shulebase-refresh-student-fees", "Student fees",
                () -> configDao.getExpectedFeeForGrade(schoolId, student.grade()).doubleValue(),
                expected -> refreshStudentFees(student, view, configDao, payments, schoolId, expected));
    }

    private void refreshStudentFees(
            ProfileTab.StudentRow student,
            FeeTab view,
            GradeFeeConfigDao configDao,
            java.util.List<Fee> payments,
            long schoolId,
            double expected
    ) {
        if (student == null || !student.equals(selectedStudent)) return;
        view.setStudentFeeContext(
                student.registrationNo(),
                student.registrationNo() + " — " + student.fullName(),
                expected,
                FXCollections.observableArrayList(payments.stream().map(Main::toPaymentRow).toList()));
    }

    private void loadStudentAttendance(
            ProfileTab.StudentRow student,
            AttendanceTab view,
            StudentAttendanceDao dao,
            long schoolId
    ) {
        runDatabaseTask("shulebase-student-attendance", "Student attendance",
                () -> dao.findRecords(schoolId, student.registrationNo(), view.getFromDate(), view.getToDate()),
                records -> refreshStudentAttendance(student, view, records));
    }

    private void refreshStudentAttendance(
            ProfileTab.StudentRow student,
            AttendanceTab view,
            java.util.List<StudentAttendanceDao.AttendanceDetail> records
    ) {
        if (student == null || !student.equals(selectedStudent)) return;
        view.setAttendanceRecords(FXCollections.observableArrayList(
                records.stream().map(Main::toAttendanceRow).toList()));
    }

    private void loadStudentLeave(
            ProfileTab.StudentRow student,
            LeaveTab view,
            LeaveManagementDao dao,
            long schoolId
    ) {
        runDatabaseTask("shulebase-student-leave", "Student leave",
                () -> dao.findBySchool(schoolId, student.registrationNo()),
                records -> refreshStudentLeave(student, view, records));
    }

    private void refreshStudentLeave(
            ProfileTab.StudentRow student,
            LeaveTab view,
            java.util.List<LeaveManagementDao.LeaveDetail> records
    ) {
        if (student == null || !student.equals(selectedStudent)) return;
        view.setLeaveRecords(FXCollections.observableArrayList(
                records.stream().map(Main::toLeaveRow).toList()));
    }

    private void loadStudentAcademics(
            ProfileTab.StudentRow student,
            AcademicsTab view,
            CbcAcademicsDao dao,
            LearningAreaDao learningAreaDao,
            long schoolId
    ) {
        runDatabaseTask("shulebase-student-academics", "Student academics", () -> {
            java.util.List<AcademicRowState> cbc = dao.findSubStrandMarks(schoolId, student.registrationNo())
                    .stream().map(Main::toAcademicRowState).toList();
            java.util.List<AcademicsTab.SummativeRow> summative = dao.findLearningAreaMarks(schoolId, student.registrationNo())
                    .stream().map(Main::toSummativeRow).toList();
            java.util.List<AcademicsTab.CompetencyRow> competencies = dao.findCompetencies(schoolId, student.registrationNo())
                    .stream().map(Main::toCompetencyRow).toList();
            java.util.Map<String, Long> areas = learningAreaDao.findBySchool(schoolId).stream()
                    .collect(java.util.stream.Collectors.toMap(LearningArea::getName, LearningArea::getId, (first, ignored) -> first));
            java.util.Map<String, java.util.Map<String, java.util.Map<String, Long>>> hierarchy =
                    buildCbcHierarchy(dao, schoolId, student.grade());
            return new StudentAcademicsState(cbc, summative, competencies, areas, hierarchy);
        }, state -> {
            if (!student.equals(selectedStudent)) return;
            view.setLearningAreaOptions(state.learningAreas());
            view.setCbcHierarchy(state.hierarchy());
            view.setStudentAcademicsContext(student.registrationNo(), student.grade(), student.stream(),
                    student.fullName(), FXCollections.observableArrayList(
                            state.cbc().stream().map(AcademicRowState::row).toList()),
                    FXCollections.observableArrayList(state.summative()),
                    FXCollections.observableArrayList(state.competencies()));
        });
    }

    private static java.util.Map<String, java.util.Map<String, java.util.Map<String, Long>>> buildCbcHierarchy(
            CbcAcademicsDao dao,
            long schoolId,
            String grade
    ) throws java.sql.SQLException {
        java.util.Map<String, java.util.Map<String, java.util.Map<String, Long>>> hierarchy =
                new java.util.LinkedHashMap<>();
        for (var strand : dao.findStrands(schoolId, grade, null)) {
            var subject = hierarchy.computeIfAbsent(strand.getSubject(), ignored -> new java.util.LinkedHashMap<>());
            var subStrands = subject.computeIfAbsent(strand.getName(), ignored -> new java.util.LinkedHashMap<>());
            for (var subStrand : dao.findSubStrands(schoolId, strand.getId())) {
                subStrands.put(subStrand.getName(), subStrand.getId());
            }
        }
        return hierarchy;
    }

    private void connectStudentAcademics(
            AcademicsTab view,
            CbcAcademicsDao dao,
            LearningAreaDao learningAreaDao,
            long schoolId
    ) {
        view.setOnSaveCbcMark(row -> {
            if (!requireSelectedStudent("Student academics")) return;
            ProfileTab.StudentRow student = selectedStudent;
            runDatabaseTask("shulebase-save-cbc-mark", "Student academics", () -> {
                SubStrandMark mark = new SubStrandMark();
                mark.setStudentId(student.registrationNo());
                mark.setSubStrandId(row.subStrandId());
                mark.setTerm(row.term());
                mark.setYear(row.year());
                mark.setRawScore(row.rawScore());
                mark.setScore(row.score());
                mark.setRemark(row.remark());
                mark.setLevel(row.level());
                mark.setAssessementType(row.assessmentType());
                dao.saveSubStrandMark(mark, schoolId);
                return true;
            }, saved -> reloadStudentAcademics(student, view, dao, learningAreaDao, schoolId));
        });
        view.setOnDeleteCbcMark(row -> {
            ProfileTab.StudentRow student = selectedStudent;
            runDatabaseTask("shulebase-delete-cbc-mark", "Student academics", () -> {
                dao.deleteSubStrandMark(row.id(), schoolId);
                return true;
            }, saved -> reloadStudentAcademics(student, view, dao, learningAreaDao, schoolId));
        });
        view.setOnSaveSummative(row -> {
            if (!requireSelectedStudent("Student academics")) return;
            ProfileTab.StudentRow student = selectedStudent;
            runDatabaseTask("shulebase-save-summative", "Student academics", () -> {
                LearningAreaMark mark = new LearningAreaMark();
                mark.setSchoolId(schoolId);
                mark.setStudentId(student.registrationNo());
                mark.setLearningAreaId(row.learningAreaId());
                mark.setGrade(student.grade());
                mark.setStream(student.stream());
                mark.setTerm(row.term());
                mark.setYear(row.year());
                mark.setExamType(row.examType());
                mark.setMarks(row.marks());
                mark.setRemark(row.remark());
                dao.saveLearningAreaMark(mark);
                return true;
            }, saved -> reloadStudentAcademics(student, view, dao, learningAreaDao, schoolId));
        });
        view.setOnDeleteSummative(row -> {
            ProfileTab.StudentRow student = selectedStudent;
            runDatabaseTask("shulebase-delete-summative", "Student academics", () -> {
                dao.deleteLearningAreaMark(row.id(), schoolId);
                return true;
            }, saved -> reloadStudentAcademics(student, view, dao, learningAreaDao, schoolId));
        });
        view.setOnSaveCompetency(row -> {
            if (!requireSelectedStudent("Student academics")) return;
            ProfileTab.StudentRow student = selectedStudent;
            runDatabaseTask("shulebase-save-competency", "Student academics", () -> {
                LearnerCompetency competency = new LearnerCompetency();
                competency.setSchoolId(schoolId);
                competency.setStudentId(student.registrationNo());
                competency.setGrade(student.grade());
                competency.setStream(student.stream());
                competency.setSubject(row.subject());
                competency.setTerm(row.term());
                competency.setYear(row.year());
                competency.setCompetency(row.competency());
                competency.setLevel(row.level());
                competency.setComment(row.comment());
                dao.saveCompetency(competency);
                return true;
            }, saved -> reloadStudentAcademics(student, view, dao, learningAreaDao, schoolId));
        });
        view.setOnSaveReportComment(values -> {
            if (!requireSelectedStudent("Student academics")) return;
            ProfileTab.StudentRow student = selectedStudent;
            runDatabaseTask("shulebase-save-report-comments", "Student academics", () -> {
                ReportCardComment comments = new ReportCardComment();
                comments.setSchoolId(schoolId);
                comments.setStudentId(student.registrationNo());
                comments.setTerm(values[0]);
                comments.setYear(Integer.parseInt(values[1]));
                comments.setClassTeacherComment(values[2]);
                comments.setHeadteacherComment(values[3]);
                dao.saveReportComment(comments);
                return true;
            }, saved -> reloadStudentAcademics(student, view, dao, learningAreaDao, schoolId));
        });
    }

    private void reloadStudentAcademics(
            ProfileTab.StudentRow student,
            AcademicsTab view,
            CbcAcademicsDao dao,
            LearningAreaDao learningAreaDao,
            long schoolId
    ) {
        if (student != null && student.equals(selectedStudent)) {
            loadStudentAcademics(student, view, dao, learningAreaDao, schoolId);
        }
    }

    private static java.time.LocalTime parseTime(String value) {
        try {
            return value == null || value.isBlank() ? LocalTime.now() : LocalTime.parse(value);
        } catch (java.time.format.DateTimeParseException ex) {
            return LocalTime.now();
        }
    }

    private static FeeTab.PaymentRow toPaymentRow(Fee fee) {
        return new FeeTab.PaymentRow(fee.getId(), fee.getRegistrationNoId(), fee.getTerm(),
                fee.getYear() != null ? fee.getYear() : 0, fee.getDateOfPayment(),
                fee.getAmount() != null ? fee.getAmount().doubleValue() : 0,
                fee.getModeOfPayment(), fee.getTransactionCode(), fee.getCheckoutId(), fee.getStatus());
    }

    private static AttendanceTab.AttendanceRow toAttendanceRow(StudentAttendanceDao.AttendanceDetail detail) {
        StudentAttendance record = detail.attendance();
        return new AttendanceTab.AttendanceRow(record.getId(), record.getRegistrationNoId(),
                detail.studentName(), detail.gender(), record.getDateOfAttendance(), record.getTerm(),
                record.getYear() != null ? record.getYear() : 0,
                record.getTime() != null ? record.getTime().toString() : "", record.getStatus());
    }

    private static LeaveManagement toLeaveManagement(LeaveTab.LeaveRow row, long schoolId, String studentId) {
        LeaveManagement leave = new LeaveManagement();
        leave.setId(row.id());
        leave.setStudentId(studentId);
        leave.setSchoolId(schoolId);
        leave.setTarget(row.target());
        leave.setReason(row.reason());
        leave.setOtherReason(row.otherReason());
        leave.setTerm(row.term());
        leave.setStatus(row.status());
        leave.setPhone(row.phone());
        leave.setDateOfLeave(row.dateOfLeave());
        leave.setReturnDate(row.returnDate());
        leave.setYear(row.year());
        return leave;
    }

    private static LeaveTab.LeaveRow toLeaveRow(LeaveManagementDao.LeaveDetail detail) {
        LeaveManagement leave = detail.leave();
        return new LeaveTab.LeaveRow(leave.getId(), leave.getStudentId(), detail.studentName(),
                leave.getTarget(), leave.getReason(), leave.getOtherReason(), leave.getTerm(),
                leave.getYear() != null ? leave.getYear() : 0, leave.getPhone(), leave.getDateOfLeave(),
                leave.getReturnDate(), leave.getStatus());
    }

    private static AcademicRowState toAcademicRowState(CbcAcademicsDao.SubStrandMarkDetail detail) {
        SubStrandMark mark = detail.mark();
        return new AcademicRowState(new AcademicsTab.AcademicRow(
                mark.getId(), mark.getStudentId(), mark.getTerm(), mark.getYear(), detail.subject(),
                detail.strandName(), mark.getSubStrandId(), detail.subStrandName(), mark.getAssessementType(),
                mark.getLevel(), SubStrandMark.levelToRubricCode(mark.getLevel()), mark.getRawScore(),
                mark.getScore(), mark.getRemark()));
    }

    private static AcademicsTab.SummativeRow toSummativeRow(CbcAcademicsDao.LearningAreaMarkDetail detail) {
        LearningAreaMark mark = detail.mark();
        return new AcademicsTab.SummativeRow(mark.getId(), mark.getStudentId(), mark.getLearningAreaId(),
                detail.learningAreaName(), mark.getGrade(), mark.getStream(), mark.getTerm(), mark.getYear(),
                mark.getExamType(), mark.getMarks(), mark.getRemark());
    }

    private static AcademicsTab.CompetencyRow toCompetencyRow(LearnerCompetency competency) {
        return new AcademicsTab.CompetencyRow(competency.getId(), competency.getStudentId(),
                competency.getSubject(), competency.getTerm(), competency.getYear(), competency.getCompetency(),
                competency.getLevel(), competency.getComment());
    }

    private record StudentFeeState(double expected, java.util.List<Fee> payments) {}
    private record AcademicRowState(AcademicsTab.AcademicRow row) {}
    private record StudentAcademicsState(
            java.util.List<AcademicRowState> cbc,
            java.util.List<AcademicsTab.SummativeRow> summative,
            java.util.List<AcademicsTab.CompetencyRow> competencies,
            java.util.Map<String, Long> learningAreas,
            java.util.Map<String, java.util.Map<String, java.util.Map<String, Long>>> hierarchy
    ) {}

    private void connectTeacherModules(
            danitech.shulebase.view.teacher.ProfileTab directory,
            danitech.shulebase.view.teacher.AttendanceTab attendance,
            danitech.shulebase.view.teacher.RoleTab roles,
            danitech.shulebase.view.teacher.LeaveTab leave,
            MainShellView shell
    ) {
        long schoolId = AppSession.getSchoolId();
        String schoolName = AppSession.getSchoolName();
        TeacherInfoDao teacherDao = new TeacherInfoDao();
        RegConfigDao regConfigDao = new RegConfigDao();
        TeacherAttendanceDao attendanceDao = new TeacherAttendanceDao();
        TeachersRoleDao roleDao = new TeachersRoleDao();
        TeacherLeaveDao leaveDao = new TeacherLeaveDao();
        GradeStreamConfigDao gradeDao = new GradeStreamConfigDao();
        LearningAreaDao learningAreaDao = new LearningAreaDao();

        directory.setOnGenerateNextRegNo(() -> runDatabaseTask(
                "shulebase-next-teacher-registration", "Teacher registration number",
                () -> regConfigDao.generateNextRegistrationNo(schoolId, "teacher"),
                directory::setNextRegistrationNo));

        directory.setOnTeacherSelected(teacher -> {
            selectedTeacher = teacher;
            String fullName = teacherName(teacher);
            shell.setContextBadge(teacher.registration_no() + " — " + fullName);
            attendance.setTeacherContext(teacher.registration_no(), fullName,
                    teacher.registration_no() + " — " + fullName);
            roles.setTeacherContext(teacher.registration_no(), teacherLabel(teacher),
                    teacher.registration_no() + " — " + fullName);
            leave.setTeacherContext(teacher.registration_no(), fullName,
                    teacher.registration_no() + " — " + fullName);
            loadTeacherAttendance(teacher, attendance, attendanceDao, schoolId);
            loadTeacherRoles(teacher, roles, roleDao, schoolId);
            loadTeacherLeave(teacher, leave, leaveDao, schoolId);
        });
        directory.setOnSaveTeacher(row -> runDatabaseTask(
                "shulebase-save-teacher",
                "Teachers",
                () -> {
                    TeacherInfo teacher = toTeacherInfo(row, schoolId);
                    if (teacherDao.exists(schoolId, row.registration_no())) {
                        teacherDao.update(teacher);
                    } else {
                        teacherDao.create(teacher, schoolName, row.username(), row.password());
                    }
                    return teacherDao.findBySchool(schoolId);
                },
                teachers -> {
                    directory.setTeachers(FXCollections.observableArrayList(
                            teachers.stream().map(Main::toTeacherRow).toList()));
                    directory.resetForm();
                }
        ));
        directory.setOnDeleteTeacher(row -> runDatabaseTask(
                "shulebase-delete-teacher",
                "Teachers",
                () -> {
                    teacherDao.delete(schoolId, row.registration_no());
                    return teacherDao.findBySchool(schoolId);
                },
                teachers -> {
                    if (selectedTeacher != null && selectedTeacher.registration_no().equals(row.registration_no())) {
                        selectedTeacher = null;
                        shell.setContextBadge("");
                    }
                    directory.setTeachers(FXCollections.observableArrayList(
                            teachers.stream().map(Main::toTeacherRow).toList()));
                }
        ));
        loadSchoolData("shulebase-teachers", "Teachers", () -> teacherDao.findBySchool(schoolId), teachers -> {
                directory.setTeachers(FXCollections.observableArrayList(
                        teachers.stream().map(Main::toTeacherRow).toList()));
                java.util.Map<String, String> labels = teachers.stream().collect(
                        java.util.stream.Collectors.toMap(
                                Main::teacherLabel,
                                TeacherInfo::getRegistrationNo,
                                (first, ignored) -> first));
                roles.setAvailableTeachers(labels);
                loadRoleOptions(roles, gradeDao, learningAreaDao, schoolId);
        });

        attendance.setOnRecordAttendance(row -> {
            if (!requireSelectedTeacher("Teacher attendance")) return;
            danitech.shulebase.view.teacher.ProfileTab.TeacherRow teacher = selectedTeacher;
            runDatabaseTask("shulebase-save-teacher-attendance", "Teacher attendance", () -> {
                TeacherAttendance record = new TeacherAttendance();
                record.setRegistrationNo(teacher.registration_no());
                record.setSchoolId(schoolId);
                record.setDateOfAttendance(row.attendanceDate());
                record.setTerm(row.term());
                record.setYear(row.year());
                record.setStatus(row.status());
                record.setTimeIn("Absent".equalsIgnoreCase(row.status()) ? null : parseTime(row.checkInTime()));
                attendanceDao.create(record);
                return attendanceDao.findRecords(schoolId, teacher.registration_no(),
                        attendance.getFromDate(), attendance.getToDate());
            }, records -> refreshTeacherAttendance(teacher, attendance, records));
        });
        attendance.setOnDeleteAttendance(row -> {
            danitech.shulebase.view.teacher.ProfileTab.TeacherRow teacher = selectedTeacher;
            runDatabaseTask("shulebase-delete-teacher-attendance", "Teacher attendance", () -> {
                    attendanceDao.delete(row.id(), schoolId);
                    return attendanceDao.findRecords(schoolId, row.staffId(),
                            attendance.getFromDate(), attendance.getToDate());
                }, records -> refreshTeacherAttendance(teacher, attendance, records));
        });
        attendance.setOnDateRangeChanged((from, to) -> {
            if (selectedTeacher == null) return;
            danitech.shulebase.view.teacher.ProfileTab.TeacherRow teacher = selectedTeacher;
            runDatabaseTask("shulebase-filter-teacher-attendance", "Teacher attendance",
                    () -> attendanceDao.findRecords(schoolId, teacher.registration_no(), from, to),
                    records -> refreshTeacherAttendance(teacher, attendance, records));
        });

        roles.setOnSaveAssignment(row -> {
            if (row.staffId() == null || row.staffId().isBlank()) {
                AlertHelper.warn("Teacher roles", "Choose a teacher from the school directory.");
                return;
            }
            runDatabaseTask("shulebase-save-teacher-role", "Teacher roles", () -> {
                TeachersRole role = new TeachersRole();
                role.setId(row.id());
                role.setRegistrationNo(row.staffId());
                role.setSchoolId(schoolId);
                role.setTypeOfTeacher(row.roleName());
                role.setGrade(row.gradeName());
                role.setStream(row.streamName());
                role.setSubject(row.learningArea());
                roleDao.save(role);
                return roleDao.findBySchool(schoolId);
            }, assignments -> refreshTeacherRoles(roles, assignments));
        });
        roles.setOnDeleteAssignment(row -> runDatabaseTask(
                "shulebase-delete-teacher-role", "Teacher roles", () -> {
                    roleDao.delete(row.id(), schoolId);
                    return roleDao.findBySchool(schoolId);
                }, assignments -> refreshTeacherRoles(roles, assignments)));

        leave.setOnSaveLeave(row -> {
            if (!requireSelectedTeacher("Teacher leave")) return;
            danitech.shulebase.view.teacher.ProfileTab.TeacherRow teacher = selectedTeacher;
            runDatabaseTask("shulebase-save-teacher-leave", "Teacher leave", () -> {
                TeacherLeave record = toTeacherLeave(row, schoolId, teacher.registration_no());
                leaveDao.save(record);
                return leaveDao.findBySchool(schoolId, teacher.registration_no());
            }, records -> refreshTeacherLeave(teacher, leave, records));
        });
        leave.setOnDeleteLeave(row -> {
            danitech.shulebase.view.teacher.ProfileTab.TeacherRow teacher = selectedTeacher;
            runDatabaseTask("shulebase-delete-teacher-leave", "Teacher leave", () -> {
                    leaveDao.delete(row.id(), schoolId);
                    return leaveDao.findBySchool(schoolId, row.staffId());
                }, records -> refreshTeacherLeave(teacher, leave, records));
        });
        leave.setOnStatusChanged((row, status) -> {
            danitech.shulebase.view.teacher.ProfileTab.TeacherRow teacher = selectedTeacher;
            runDatabaseTask("shulebase-review-teacher-leave", "Teacher leave", () -> {
                    leaveDao.updateStatus(row.id(), schoolId, status, row.notes(), AppSession.getUsername());
                    return leaveDao.findBySchool(schoolId, row.staffId());
                }, records -> refreshTeacherLeave(teacher, leave, records));
        });
    }

    private void connectTimetableModule(TimetableView view) {
        long schoolId = AppSession.getSchoolId();
        TimetableDao dao = new TimetableDao();
        GradeStreamConfigDao gradeDao = new GradeStreamConfigDao();
        LearningAreaDao areaDao = new LearningAreaDao();
        TeacherInfoDao teacherDao = new TeacherInfoDao();

        loadTimetable(view, dao, gradeDao, areaDao, teacherDao, schoolId);
        view.setOnSaveLesson(row -> runDatabaseTask(
                "shulebase-save-timetable-entry", "Timetable",
                () -> {
                    TimetableSlot slot = findOrCreateTimetableSlot(dao, row, schoolId);
                    TimetableEntry entry = new TimetableEntry();
                    entry.setId(row.id());
                    entry.setSchoolId(schoolId);
                    entry.setTerm(row.term());
                    entry.setYear(row.year());
                    entry.setGrade(row.gradeName());
                    entry.setStream(row.streamName());
                    entry.setDayOfWeek(row.dayOfWeek());
                    entry.setSlotId(slot.getId());
                    entry.setLearningAreaId(row.learningAreaId());
                    entry.setTeacherId(row.teacherId());
                    entry.setPublished(row.published());
                    dao.saveEntry(entry);
                    return readTimetableState(dao, gradeDao, areaDao, teacherDao, schoolId);
                },
                state -> applyTimetableState(view, state)
        ));
        view.setOnDeleteLesson(row -> runDatabaseTask(
                "shulebase-delete-timetable-entry", "Timetable",
                () -> {
                    dao.deleteEntry(row.id(), schoolId);
                    return readTimetableState(dao, gradeDao, areaDao, teacherDao, schoolId);
                },
                state -> applyTimetableState(view, state)
        ));
    }

    private void connectTransportModule(TransportView view) {
        long schoolId = AppSession.getSchoolId();
        TransportDao dao = new TransportDao();
        StudentInfoDao studentDao = new StudentInfoDao();
        view.setSchoolId(schoolId);
        view.setOnLoadVehicles(() -> loadTransportVehicles(view, dao, schoolId));
        view.setOnLoadRoutes(() -> loadTransportRoutes(view, dao, schoolId));
        view.setOnLoadStops(route -> loadTransportStops(view, dao, route.getId(), schoolId));
        view.setOnLoadAssignments(() -> loadTransportAssignments(view, dao, schoolId));
        view.setOnLoadBoardingLogs(() -> loadTransportBoardingLogs(view, dao, schoolId));

        view.setOnSaveVehicle(vehicle -> runDatabaseTask(
                "shulebase-save-transport-vehicle", "Transport vehicles",
                () -> {
                    vehicle.setSchoolId(schoolId);
                    dao.saveVehicle(vehicle);
                    return dao.findVehicles(schoolId);
                },
                vehicles -> {
                    view.setVehicles(vehicles);
                    loadTransportRoutes(view, dao, schoolId);
                }
        ));
        view.setOnDeleteVehicle(vehicle -> runDatabaseTask(
                "shulebase-delete-transport-vehicle", "Transport vehicles",
                () -> {
                    dao.deleteVehicle(vehicle.getId(), schoolId);
                    return dao.findVehicles(schoolId);
                },
                vehicles -> {
                    view.setVehicles(vehicles);
                    loadTransportRoutes(view, dao, schoolId);
                }
        ));
        view.setOnVehicleStatusChange(vehicle -> runDatabaseTask(
                "shulebase-update-transport-vehicle", "Transport vehicles",
                () -> {
                    vehicle.setSchoolId(schoolId);
                    dao.saveVehicle(vehicle);
                    return dao.findVehicles(schoolId);
                },
                vehicles -> view.setVehicles(vehicles)
        ));

        view.setOnSaveRoute(route -> runDatabaseTask(
                "shulebase-save-transport-route", "Transport routes",
                () -> {
                    dao.saveRoute(route, schoolId);
                    return dao.findRoutes(schoolId);
                },
                routes -> {
                    view.setRoutes(routes);
                    loadTransportAssignments(view, dao, schoolId);
                }
        ));
        view.setOnDeleteRoute(route -> runDatabaseTask(
                "shulebase-delete-transport-route", "Transport routes",
                () -> {
                    dao.deleteRoute(route.getId(), schoolId);
                    return dao.findRoutes(schoolId);
                },
                routes -> {
                    view.setRoutes(routes);
                    loadTransportAssignments(view, dao, schoolId);
                }
        ));
        view.setOnRouteStatusChange(route -> runDatabaseTask(
                "shulebase-update-transport-route", "Transport routes",
                () -> {
                    dao.saveRoute(route, schoolId);
                    return dao.findRoutes(schoolId);
                },
                view::setRoutes
        ));

        view.setOnSaveStop(stop -> runDatabaseTask(
                "shulebase-save-transport-stop", "Transport route stops",
                () -> {
                    dao.saveStop(stop, schoolId);
                    return dao.findStops(schoolId, stop.getRouteId());
                },
                view::setStops
        ));
        view.setOnDeleteStop(stop -> runDatabaseTask(
                "shulebase-delete-transport-stop", "Transport route stops",
                () -> {
                    dao.deleteStop(stop.getId(), schoolId);
                    return dao.findStops(schoolId, stop.getRouteId());
                },
                view::setStops
        ));

        view.setOnSaveAssignment(assignment -> runDatabaseTask(
                "shulebase-save-transport-assignment", "Student transport",
                () -> {
                    assignment.setSchoolId(schoolId);
                    dao.saveAssignment(assignment);
                    return dao.findAssignments(schoolId);
                },
                assignments -> {
                    view.setAssignments(assignments);
                    loadTransportRoutes(view, dao, schoolId);
                }
        ));
        view.setOnDeleteAssignment(assignment -> runDatabaseTask(
                "shulebase-delete-transport-assignment", "Student transport",
                () -> {
                    dao.deleteAssignment(assignment.getId(), schoolId);
                    return dao.findAssignments(schoolId);
                },
                assignments -> {
                    view.setAssignments(assignments);
                    loadTransportRoutes(view, dao, schoolId);
                }
        ));
        view.setOnAssignmentStatusChange(assignment -> runDatabaseTask(
                "shulebase-update-transport-assignment", "Student transport",
                () -> {
                    dao.updateAssignmentStatus(assignment.getId(), schoolId, assignment.isActive());
                    return dao.findAssignments(schoolId);
                },
                assignments -> {
                    view.setAssignments(assignments);
                    loadTransportRoutes(view, dao, schoolId);
                }
        ));

        view.setOnSaveBoardingLog(log -> runDatabaseTask(
                "shulebase-save-transport-boarding-log", "Transport boarding",
                () -> {
                    log.setSchoolId(schoolId);
                    log.setLoggedById(AppSession.getUserId());
                    dao.saveBoardingLog(log);
                    return dao.findBoardingLogs(schoolId);
                },
                view::setBoardingLogs
        ));
        view.setOnDeleteBoardingLog(log -> runDatabaseTask(
                "shulebase-delete-transport-boarding-log", "Transport boarding",
                () -> {
                    dao.deleteBoardingLog(log.getId(), schoolId);
                    return dao.findBoardingLogs(schoolId);
                },
                view::setBoardingLogs
        ));
        view.setOnBoardingStatusChange((log, status) -> runDatabaseTask(
                "shulebase-update-transport-boarding-status", "Transport boarding",
                () -> {
                    log.setSchoolId(schoolId);
                    log.setStatus(status);
                    log.setLoggedById(AppSession.getUserId());
                    dao.saveBoardingLog(log);
                    return dao.findBoardingLogs(schoolId);
                },
                view::setBoardingLogs
        ));

        loadSchoolData("shulebase-transport-students", "Transport students",
                () -> studentDao.findBySchool(schoolId).stream()
                        .map(StudentInfo::getRegistrationNo).toList(),
                view::setAvailableStudents);
        loadTransportVehicles(view, dao, schoolId);
        loadTransportRoutes(view, dao, schoolId);
        loadTransportAssignments(view, dao, schoolId);
        loadTransportBoardingLogs(view, dao, schoolId);
    }

    private void loadTransportVehicles(TransportView view, TransportDao dao, long schoolId) {
        loadSchoolData("shulebase-transport-vehicles", "Transport vehicles",
                () -> dao.findVehicles(schoolId), view::setVehicles);
    }

    private void loadTransportRoutes(TransportView view, TransportDao dao, long schoolId) {
        loadSchoolData("shulebase-transport-routes", "Transport routes",
                () -> dao.findRoutes(schoolId), view::setRoutes);
    }

    private void loadTransportStops(TransportView view, TransportDao dao, long routeId, long schoolId) {
        loadSchoolData("shulebase-transport-stops", "Transport route stops",
                () -> dao.findStops(schoolId, routeId), view::setStops);
    }

    private void loadTransportAssignments(TransportView view, TransportDao dao, long schoolId) {
        loadSchoolData("shulebase-transport-assignments", "Student transport",
                () -> dao.findAssignments(schoolId), view::setAssignments);
    }

    private void loadTransportBoardingLogs(TransportView view, TransportDao dao, long schoolId) {
        loadSchoolData("shulebase-transport-boarding-logs", "Transport boarding",
                () -> dao.findBoardingLogs(schoolId), view::setBoardingLogs);
    }

    private void connectRegistrationSettings(RegistrationSettingsView view) {
        long schoolId = AppSession.getSchoolId();
        RegConfigDao dao = new RegConfigDao();
        loadSchoolData("shulebase-registration-config", "Registration settings",
                () -> dao.findBySchool(schoolId),
                records -> view.setConfigurations(FXCollections.observableArrayList(records.stream()
                        .map(config -> new RegistrationSettingsView.RegistrationConfigRow(
                                config.getId(), config.getTargetType(), config.getRegFormat()))
                        .toList())));
        view.setOnSave(row -> runDatabaseTask(
                "shulebase-save-registration-config", "Registration settings",
                () -> {
                    dao.upsert(schoolId, row.targetType(), row.regFormat());
                    return dao.findBySchool(schoolId);
                },
                records -> view.setConfigurations(FXCollections.observableArrayList(records.stream()
                        .map(config -> new RegistrationSettingsView.RegistrationConfigRow(
                                config.getId(), config.getTargetType(), config.getRegFormat()))
                        .toList()))
        ));
    }

    private void connectGradeStreams(GradeStreamView view) {
        long schoolId = AppSession.getSchoolId();
        GradeStreamConfigDao dao = new GradeStreamConfigDao();
        loadSchoolData("shulebase-grade-stream-config", "Grades & streams",
                () -> dao.findBySchool(schoolId),
                records -> view.setConfigurations(FXCollections.observableArrayList(records.stream()
                        .map(config -> new GradeStreamView.GradeStreamRow(
                                config.getId(), config.getGrade(), config.getStream()))
                        .toList())));
        view.setOnSaveConfig(row -> runDatabaseTask(
                "shulebase-save-grade-stream", "Grades & streams",
                () -> {
                    dao.save(new GradeStreamConfig(row.id(), schoolId, row.gradeName(), row.streamName()));
                    return dao.findBySchool(schoolId);
                },
                records -> view.setConfigurations(FXCollections.observableArrayList(records.stream()
                        .map(config -> new GradeStreamView.GradeStreamRow(
                                config.getId(), config.getGrade(), config.getStream()))
                        .toList()))
        ));
        view.setOnDeleteConfig(row -> runDatabaseTask(
                "shulebase-delete-grade-stream", "Grades & streams",
                () -> {
                    dao.delete(row.id(), schoolId);
                    return dao.findBySchool(schoolId);
                },
                records -> view.setConfigurations(FXCollections.observableArrayList(records.stream()
                        .map(config -> new GradeStreamView.GradeStreamRow(
                                config.getId(), config.getGrade(), config.getStream()))
                        .toList()))
        ));
    }

    private void connectFeeSettings(FeeSettingsView view) {
        long schoolId = AppSession.getSchoolId();
        GradeFeeConfigDao dao = new GradeFeeConfigDao();
        GradeStreamConfigDao gradeDao = new GradeStreamConfigDao();
        loadSchoolData("shulebase-fee-settings", "Fee settings",
                () -> readFeeSettingsState(dao, gradeDao, schoolId),
                state -> applyFeeSettingsState(view, state));

        view.setOnSaveGradeFee(row -> runDatabaseTask(
                "shulebase-save-grade-fee", "Fee settings",
                () -> {
                    dao.save(new GradeFeeConfig(row.id(), schoolId, row.grade(), row.expectedFee(), row.term()));
                    return readFeeSettingsState(dao, gradeDao, schoolId);
                },
                state -> {
                    applyFeeSettingsState(view, state);
                    view.finishEditing();
                }
        ));
        view.setOnDeleteGradeFee(row -> runDatabaseTask(
                "shulebase-delete-grade-fee", "Fee settings",
                () -> {
                    dao.deleteFeeConfig(row.id(), schoolId);
                    return readFeeSettingsState(dao, gradeDao, schoolId);
                },
                state -> applyFeeSettingsState(view, state)
        ));
        view.setOnSaveActivity(row -> runDatabaseTask(
                "shulebase-save-fee-activity", "Fee activities",
                () -> {
                    dao.saveActivity(new FeeActivity(row.id(), schoolId, row.grade(), row.activityName(), row.amount()));
                    return readFeeSettingsState(dao, gradeDao, schoolId);
                },
                state -> {
                    applyFeeSettingsState(view, state);
                    view.finishEditing();
                }
        ));
        view.setOnDeleteActivity(row -> runDatabaseTask(
                "shulebase-delete-fee-activity", "Fee activities",
                () -> {
                    dao.deleteActivity(row.id(), schoolId);
                    return readFeeSettingsState(dao, gradeDao, schoolId);
                },
                state -> applyFeeSettingsState(view, state)
        ));
    }

    private static FeeSettingsState readFeeSettingsState(
            GradeFeeConfigDao dao,
            GradeStreamConfigDao gradeDao,
            long schoolId
    ) throws java.sql.SQLException {
        return new FeeSettingsState(
                dao.findBySchool(schoolId).stream()
                        .map(config -> new FeeSettingsView.GradeFeeRow(
                                config.getId(), config.getGrade(), config.getTerm(), config.getExpectedFee()))
                        .toList(),
                dao.findActivities(schoolId, null).stream()
                        .map(activity -> new FeeSettingsView.ActivityRow(
                                activity.getId(), activity.getGrade(), activity.getActivityName(), activity.getAmount()))
                        .toList(),
                gradeDao.findDistinctGrades(schoolId)
        );
    }

    private static void applyFeeSettingsState(FeeSettingsView view, FeeSettingsState state) {
        view.setGradeFees(FXCollections.observableArrayList(state.gradeFees()));
        view.setActivities(FXCollections.observableArrayList(state.activities()));
        view.setAvailableGrades(FXCollections.observableArrayList(state.grades()));
    }

    private void connectCurriculumSettings(CurriculumSettingsView view) {
        long schoolId = AppSession.getSchoolId();
        LearningAreaDao areaDao = new LearningAreaDao();
        CbcAcademicsDao curriculumDao = new CbcAcademicsDao();
        GradeStreamConfigDao gradeDao = new GradeStreamConfigDao();
        loadSchoolData("shulebase-curriculum-settings", "Curriculum settings",
                () -> readCurriculumState(areaDao, curriculumDao, gradeDao, schoolId),
                state -> applyCurriculumState(view, state));

        view.setOnSaveLearningArea(row -> runDatabaseTask(
                "shulebase-save-learning-area", "Learning areas",
                () -> {
                    LearningArea area = new LearningArea(row.id(), row.name(), row.gradeLevel(), schoolId, row.category());
                    areaDao.save(area);
                    return readCurriculumState(areaDao, curriculumDao, gradeDao, schoolId);
                },
                state -> {
                    applyCurriculumState(view, state);
                    view.finishEditing();
                }
        ));
        view.setOnDeleteLearningArea(row -> runDatabaseTask(
                "shulebase-delete-learning-area", "Learning areas",
                () -> {
                    areaDao.delete(row.id(), schoolId);
                    return readCurriculumState(areaDao, curriculumDao, gradeDao, schoolId);
                },
                state -> applyCurriculumState(view, state)
        ));
        view.setOnSaveStrand(row -> runDatabaseTask(
                "shulebase-save-strand", "Curriculum strands",
                () -> {
                    Strand strand = new Strand();
                    strand.setId(row.id());
                    strand.setSchoolId(schoolId);
                    strand.setGrade(row.grade());
                    strand.setStream(row.stream());
                    strand.setSubject(row.subject());
                    strand.setName(row.name());
                    strand.setDescription(row.description());
                    strand.setCreatedById(AppSession.getUserId());
                    if (row.id() > 0) curriculumDao.updateStrand(strand, schoolId);
                    else curriculumDao.createStrand(strand);
                    return readCurriculumState(areaDao, curriculumDao, gradeDao, schoolId);
                },
                state -> {
                    applyCurriculumState(view, state);
                    view.finishEditing();
                }
        ));
        view.setOnDeleteStrand(row -> runDatabaseTask(
                "shulebase-delete-strand", "Curriculum strands",
                () -> {
                    curriculumDao.deleteStrand(row.id(), schoolId);
                    return readCurriculumState(areaDao, curriculumDao, gradeDao, schoolId);
                },
                state -> applyCurriculumState(view, state)
        ));
        view.setOnSaveSubStrand(row -> runDatabaseTask(
                "shulebase-save-sub-strand", "Curriculum sub-strands",
                () -> {
                    SubStrand subStrand = new SubStrand();
                    subStrand.setId(row.id());
                    subStrand.setStrandId(row.strandId());
                    subStrand.setName(row.name());
                    subStrand.setDescription(row.description());
                    subStrand.setCreatedById(AppSession.getUserId());
                    if (row.id() > 0) curriculumDao.updateSubStrand(subStrand, schoolId);
                    else curriculumDao.createSubStrand(subStrand, schoolId);
                    return readCurriculumState(areaDao, curriculumDao, gradeDao, schoolId);
                },
                state -> {
                    applyCurriculumState(view, state);
                    view.finishEditing();
                }
        ));
        view.setOnDeleteSubStrand(row -> runDatabaseTask(
                "shulebase-delete-sub-strand", "Curriculum sub-strands",
                () -> {
                    curriculumDao.deleteSubStrand(row.id(), schoolId);
                    return readCurriculumState(areaDao, curriculumDao, gradeDao, schoolId);
                },
                state -> applyCurriculumState(view, state)
        ));
    }

    private static CurriculumSettingsState readCurriculumState(
            LearningAreaDao areaDao,
            CbcAcademicsDao curriculumDao,
            GradeStreamConfigDao gradeDao,
            long schoolId
    ) throws java.sql.SQLException {
        java.util.List<CurriculumSettingsView.LearningAreaRow> areas = areaDao.findBySchool(schoolId).stream()
                .map(area -> new CurriculumSettingsView.LearningAreaRow(
                        area.getId(), area.getName(), area.getGradeLevel(), area.getCategory()))
                .toList();
        java.util.List<Strand> strandModels = curriculumDao.findStrands(schoolId, null, null);
        java.util.List<CurriculumSettingsView.StrandRow> strands = strandModels.stream()
                .map(strand -> new CurriculumSettingsView.StrandRow(strand.getId(), strand.getGrade(),
                        strand.getStream(), strand.getSubject(), strand.getName(), strand.getDescription()))
                .toList();
        java.util.List<CurriculumSettingsView.SubStrandRow> subStrands = new java.util.ArrayList<>();
        for (Strand strand : strandModels) {
            for (SubStrand subStrand : curriculumDao.findSubStrands(schoolId, strand.getId())) {
                subStrands.add(new CurriculumSettingsView.SubStrandRow(
                        subStrand.getId(), strand.getId(), curriculumStrandLabel(strand),
                        subStrand.getName(), subStrand.getDescription()));
            }
        }
        return new CurriculumSettingsState(areas, strands, subStrands,
                gradeDao.findDistinctGrades(schoolId), gradeDao.findStreamsForGrade(schoolId, null));
    }

    private static String curriculumStrandLabel(Strand strand) {
        return strand.getGrade() + " " + strand.getStream() + " — "
                + strand.getSubject() + " / " + strand.getName();
    }

    private static void applyCurriculumState(CurriculumSettingsView view, CurriculumSettingsState state) {
        view.setLearningAreas(state.learningAreas());
        view.setStrands(state.strands());
        view.setSubStrands(state.subStrands());
        view.setAvailableGradesAndStreams(state.grades(), state.streams());
    }

    private void connectAnnouncements(AnnouncementsView view) {
        long schoolId = AppSession.getSchoolId();
        AnnouncementDao dao = new AnnouncementDao();
        loadAnnouncements(view, dao, schoolId);
        view.setOnCreate(row -> runDatabaseTask(
                "shulebase-create-announcement", "Announcements",
                () -> {
                    Announcement announcement = new Announcement();
                    announcement.setSchoolId(schoolId);
                    announcement.setCreatedById(AppSession.getUserId());
                    announcement.setTitle(row.title());
                    announcement.setContent(row.content());
                    announcement.setTargetAudience(row.audience());
                    dao.create(announcement);
                    return dao.findBySchool(schoolId);
                },
                records -> {
                    view.setAnnouncements(FXCollections.observableArrayList(records.stream()
                            .map(Main::toAnnouncementRow).toList()));
                    view.resetForm();
                }
        ));
        view.setOnDelete(row -> runDatabaseTask(
                "shulebase-delete-announcement", "Announcements",
                () -> {
                    dao.delete(row.id(), schoolId);
                    return dao.findBySchool(schoolId);
                },
                records -> view.setAnnouncements(FXCollections.observableArrayList(records.stream()
                        .map(Main::toAnnouncementRow).toList()))
        ));
    }

    private void loadAnnouncements(AnnouncementsView view, AnnouncementDao dao, long schoolId) {
        loadSchoolData("shulebase-load-announcements", "Announcements",
                () -> dao.findBySchool(schoolId),
                records -> view.setAnnouncements(FXCollections.observableArrayList(records.stream()
                        .map(Main::toAnnouncementRow).toList())));
    }

    private static AnnouncementsView.AnnouncementRow toAnnouncementRow(Announcement announcement) {
        return new AnnouncementsView.AnnouncementRow(announcement.getId(), announcement.getTitle(),
                announcement.getContent(), announcement.getTargetAudience(), announcement.getCreatedAt());
    }

    private void loadTimetable(
            TimetableView view,
            TimetableDao dao,
            GradeStreamConfigDao gradeDao,
            LearningAreaDao areaDao,
            TeacherInfoDao teacherDao,
            long schoolId
    ) {
        runDatabaseTask("shulebase-load-timetable", "Timetable",
                () -> readTimetableState(dao, gradeDao, areaDao, teacherDao, schoolId),
                state -> applyTimetableState(view, state));
    }

    private static TimetableState readTimetableState(
            TimetableDao dao,
            GradeStreamConfigDao gradeDao,
            LearningAreaDao areaDao,
            TeacherInfoDao teacherDao,
            long schoolId
    ) throws java.sql.SQLException {
        java.util.List<String> grades = gradeDao.findDistinctGrades(schoolId);
        java.util.List<String> streams = gradeDao.findStreamsForGrade(schoolId, null);
        Map<String, Long> areaIds = new LinkedHashMap<>();
        Map<Long, String> areaLabels = new LinkedHashMap<>();
        for (LearningArea area : areaDao.findBySchool(schoolId)) {
            String label = area.getName() + " — " + area.getGradeLevel() + " — " + area.getCategory();
            areaIds.putIfAbsent(label, area.getId());
            areaLabels.putIfAbsent(area.getId(), label);
        }
        Map<String, String> teacherIds = new LinkedHashMap<>();
        Map<String, String> teacherLabels = new LinkedHashMap<>();
        for (TeacherInfo teacher : teacherDao.findBySchool(schoolId)) {
            String label = teacherLabel(teacher);
            teacherIds.put(label, teacher.getRegistrationNo());
            teacherLabels.put(teacher.getRegistrationNo(), label);
        }
        java.util.List<TimetableView.TimetableRow> rows = dao.findEntries(schoolId).stream()
                .map(entry -> toTimetableRow(entry, areaLabels, teacherLabels))
                .toList();
        return new TimetableState(
                grades.stream().distinct().toList(),
                streams.stream().distinct().toList(),
                areaIds,
                teacherIds,
                rows
        );
    }

    private static void applyTimetableState(TimetableView view, TimetableState state) {
        view.setAvailableGradesAndStreams(FXCollections.observableArrayList(state.grades()),
                FXCollections.observableArrayList(state.streams()));
        view.setAvailableLearningAreas(state.learningAreaIds());
        view.setAvailableTeachers(state.teacherIds());
        view.setTimetableRows(FXCollections.observableArrayList(state.rows()));
    }

    private static TimetableSlot findOrCreateTimetableSlot(
            TimetableDao dao,
            TimetableView.TimetableRow row,
            long schoolId
    ) throws java.sql.SQLException {
        String[] times = row.timeSlot().split("\\s*-\\s*", 2);
        if (times.length != 2) throw new IllegalArgumentException("Enter a time range as HH:mm - HH:mm.");
        LocalTime start = LocalTime.parse(times[0]);
        LocalTime end = LocalTime.parse(times[1]);
        if (!end.isAfter(start)) throw new IllegalArgumentException("The timetable end time must be after its start time.");

        java.util.List<TimetableSlot> slots = dao.findSlots(schoolId);
        for (TimetableSlot slot : slots) {
            if (slot.getId() == row.slotId()
                    && slotMatches(slot, row, start, end)) return slot;
        }
        for (TimetableSlot slot : slots) {
            if (slotMatches(slot, row, start, end)) return slot;
        }

        int nextSlotNumber = slots.stream()
                .filter(slot -> row.gradeName().equals(slot.getGrade())
                        && row.streamName().equals(slot.getStream()))
                .mapToInt(TimetableSlot::getSlotNumber)
                .max()
                .orElse(0) + 1;
        TimetableSlot slot = new TimetableSlot();
        slot.setSchoolId(schoolId);
        slot.setGrade(row.gradeName());
        slot.setStream(row.streamName());
        slot.setSlotNumber(nextSlotNumber);
        slot.setLabel(row.periodLabel());
        slot.setStartTime(start);
        slot.setEndTime(end);
        slot.setSlotType("lesson");
        slot.setActive(true);
        return dao.saveSlot(slot);
    }

    private static boolean slotMatches(TimetableSlot slot, TimetableView.TimetableRow row,
                                       LocalTime start, LocalTime end) {
        return row.gradeName().equals(slot.getGrade())
                && row.streamName().equals(slot.getStream())
                && row.periodLabel().equals(slot.getLabel())
                && start.equals(slot.getStartTime())
                && end.equals(slot.getEndTime())
                && slot.isActive();
    }

    private static TimetableView.TimetableRow toTimetableRow(
            TimetableEntry entry,
            Map<Long, String> learningAreaLabels,
            Map<String, String> teacherLabels
    ) {
        return new TimetableView.TimetableRow(
                entry.getId(), entry.getTerm(), entry.getYear(), entry.getDayOfWeek(),
                entry.getSlotLabel(), entry.getTimeRange(), entry.getGrade(), entry.getStream(),
                learningAreaLabels.getOrDefault(entry.getLearningAreaId(), entry.getLearningAreaName()),
                entry.getLearningAreaId(), entry.getSlotId(), entry.getTeacherId(),
                teacherLabels.getOrDefault(entry.getTeacherId(), ""), entry.isPublished());
    }

    private record TimetableState(
            java.util.List<String> grades,
            java.util.List<String> streams,
            Map<String, Long> learningAreaIds,
            Map<String, String> teacherIds,
            java.util.List<TimetableView.TimetableRow> rows
    ) {}

    private boolean requireSelectedTeacher(String module) {
        if (selectedTeacher != null) return true;
        AlertHelper.warn(module, "Select a teacher from Teachers > Directory first.");
        return false;
    }

    private void loadRoleOptions(
            danitech.shulebase.view.teacher.RoleTab view,
            GradeStreamConfigDao gradeDao,
            LearningAreaDao areaDao,
            long schoolId
    ) {
        runDatabaseTask("shulebase-teacher-role-options", "Teacher roles", () -> {
            return new RoleOptions(gradeDao.findDistinctGrades(schoolId),
                    gradeDao.findStreamsForGrade(schoolId, null),
                    areaDao.findBySchool(schoolId).stream().map(LearningArea::getName).toList());
        }, options -> {
            view.setAvailableGradesAndStreams(FXCollections.observableArrayList(options.grades()),
                    FXCollections.observableArrayList(options.streams()));
            view.setAvailableLearningAreas(FXCollections.observableArrayList(options.areas()));
        });
    }

    private void loadTeacherAttendance(
            danitech.shulebase.view.teacher.ProfileTab.TeacherRow teacher,
            danitech.shulebase.view.teacher.AttendanceTab view,
            TeacherAttendanceDao dao,
            long schoolId
    ) {
        runDatabaseTask("shulebase-teacher-attendance", "Teacher attendance",
                () -> dao.findRecords(schoolId, teacher.registration_no(), view.getFromDate(), view.getToDate()),
                records -> refreshTeacherAttendance(teacher, view, records));
    }

    private void refreshTeacherAttendance(
            danitech.shulebase.view.teacher.ProfileTab.TeacherRow teacher,
            danitech.shulebase.view.teacher.AttendanceTab view,
            java.util.List<TeacherAttendanceDao.TeacherAttendanceDetail> records
    ) {
        if (teacher == null || !teacher.equals(selectedTeacher)) return;
        view.setAttendanceRecords(FXCollections.observableArrayList(
                records.stream().map(Main::toTeacherAttendanceRow).toList()));
    }

    private void loadTeacherRoles(
            danitech.shulebase.view.teacher.ProfileTab.TeacherRow teacher,
            danitech.shulebase.view.teacher.RoleTab view,
            TeachersRoleDao dao,
            long schoolId
    ) {
        runDatabaseTask("shulebase-teacher-roles", "Teacher roles",
                () -> dao.findBySchool(schoolId),
                records -> refreshTeacherRoles(view, records));
    }

    private void refreshTeacherRoles(
            danitech.shulebase.view.teacher.RoleTab view,
            java.util.List<TeachersRoleDao.RoleDetail> records
    ) {
        view.setAssignments(FXCollections.observableArrayList(
                records.stream().map(Main::toTeacherRoleRow).toList()));
    }

    private void loadTeacherLeave(
            danitech.shulebase.view.teacher.ProfileTab.TeacherRow teacher,
            danitech.shulebase.view.teacher.LeaveTab view,
            TeacherLeaveDao dao,
            long schoolId
    ) {
        runDatabaseTask("shulebase-teacher-leave", "Teacher leave",
                () -> dao.findBySchool(schoolId, teacher.registration_no()),
                records -> refreshTeacherLeave(teacher, view, records));
    }

    private void refreshTeacherLeave(
            danitech.shulebase.view.teacher.ProfileTab.TeacherRow teacher,
            danitech.shulebase.view.teacher.LeaveTab view,
            java.util.List<TeacherLeaveDao.TeacherLeaveDetail> records
    ) {
        if (teacher == null || !teacher.equals(selectedTeacher)) return;
        view.setLeaveRecords(FXCollections.observableArrayList(
                records.stream().map(Main::toTeacherLeaveRow).toList()));
    }

    private record RoleOptions(
            java.util.List<String> grades,
            java.util.List<String> streams,
            java.util.List<String> areas
    ) {}

    private record ClassOptions(java.util.List<String> grades, java.util.List<String> streams) {}

    private record FeeSettingsState(
            java.util.List<FeeSettingsView.GradeFeeRow> gradeFees,
            java.util.List<FeeSettingsView.ActivityRow> activities,
            java.util.List<String> grades
    ) {}

    private record CurriculumSettingsState(
            java.util.List<CurriculumSettingsView.LearningAreaRow> learningAreas,
            java.util.List<CurriculumSettingsView.StrandRow> strands,
            java.util.List<CurriculumSettingsView.SubStrandRow> subStrands,
            java.util.List<String> grades,
            java.util.List<String> streams
    ) {}

    private <T> void loadSchoolData(String threadName, String title, Callable<T> operation, Consumer<T> onLoaded) {
        runDatabaseTask(threadName, title, operation, onLoaded);
    }

    private <T> void runDatabaseTask(String threadName, String title, Callable<T> operation, Consumer<T> onLoaded) {
        Task<T> task = new Task<>() {
            @Override
            protected T call() throws Exception {
                return operation.call();
            }
        };
        task.setOnSucceeded(event -> onLoaded.accept(task.getValue()));
        task.setOnFailed(event -> {
            Throwable error = task.getException();
            AlertHelper.error(title, error == null || error.getMessage() == null
                    ? "Could not load school data."
                    : error.getMessage());
        });
        Thread thread = new Thread(task, threadName);
        thread.setDaemon(true);
        thread.start();
    }

    private static StudentInfo toStudentInfo(
            danitech.shulebase.view.student.ProfileTab.StudentRow row,
            long schoolId
    ) {
        StudentInfo student = new StudentInfo();
        student.setRegistrationNo(row.registrationNo());
        student.setAssessmentNumber(row.assessmentNumber());
        student.setSchoolId(schoolId);
        student.setFirstName(row.firstName());
        student.setSecondName(row.secondName());
        student.setSurname(row.surname());
        student.setGender(row.gender());
        student.setDateOfBirth(row.dateOfBirth());
        student.setDateOfRegistration(row.dateOfRegistration());
        student.setParentName(row.parentName());
        student.setGrade(row.grade());
        student.setStream(row.stream());
        student.setPhone(row.phone());
        student.setEmail(row.email());
        student.setAddress(row.address());
        student.setClassTeacher(row.classTeacher());
        return student;
    }

    private static danitech.shulebase.view.student.ProfileTab.StudentRow toStudentRow(StudentInfo student) {
        return new danitech.shulebase.view.student.ProfileTab.StudentRow(
                student.getRegistrationNo(), student.getAssessmentNumber(), student.getFirstName(),
                student.getSecondName(), student.getSurname(), student.getGender(), student.getDateOfBirth(),
                student.getDateOfRegistration(), student.getParentName(), student.getGrade(), student.getStream(),
                student.getPhone(), student.getEmail(), student.getAddress(), student.getClassTeacher(), false);
    }

    private static TeacherInfo toTeacherInfo(
            danitech.shulebase.view.teacher.ProfileTab.TeacherRow row,
            long schoolId
    ) {
        TeacherInfo teacher = new TeacherInfo();
        teacher.setRegistrationNo(row.registration_no());
        teacher.setSchoolId(schoolId);
        teacher.setFirstName(row.firstName());
        teacher.setSecondName(row.secondName());
        teacher.setSurname(row.surname());
        teacher.setGender(row.gender());
        teacher.setDateOfRegistration(row.date_of_registration());
        teacher.setPhone(row.phone());
        teacher.setEmail(row.email());
        teacher.setAddress(row.address());
        return teacher;
    }

    private static danitech.shulebase.view.teacher.ProfileTab.TeacherRow toTeacherRow(TeacherInfo teacher) {
        return new danitech.shulebase.view.teacher.ProfileTab.TeacherRow(
                0, teacher.getRegistrationNo(), teacher.getFirstName(), teacher.getSecondName(),
                teacher.getSurname(), teacher.getGender(),
                teacher.getDateOfRegistration(), teacher.getPhone(), teacher.getEmail(), "", "", teacher.getAddress());
    }

    private static String teacherName(danitech.shulebase.view.teacher.ProfileTab.TeacherRow teacher) {
        String firstName = teacher.firstName() == null ? "" : teacher.firstName().trim();
        String secondName = teacher.secondName() == null ? "" : teacher.secondName().trim();
        String surname = teacher.surname() == null ? "" : teacher.surname().trim();
        return (firstName + " " + secondName + " " + surname).trim().replaceAll("\\s+", " ");
    }

    private static String teacherLabel(TeacherInfo teacher) {
        return teacher.getFullName() + " (" + teacher.getRegistrationNo() + ")";
    }

    private static String teacherLabel(danitech.shulebase.view.teacher.ProfileTab.TeacherRow teacher) {
        return teacherName(teacher) + " (" + teacher.registration_no() + ")";
    }

    private static danitech.shulebase.view.teacher.AttendanceTab.TeacherAttendanceRow toTeacherAttendanceRow(
            TeacherAttendanceDao.TeacherAttendanceDetail detail
    ) {
        TeacherAttendance record = detail.attendance();
        return new danitech.shulebase.view.teacher.AttendanceTab.TeacherAttendanceRow(
                Math.toIntExact(record.getId()), record.getRegistrationNo(), detail.teacherName(),
                record.getDateOfAttendance(), record.getTerm(), record.getYear() == null ? 0 : record.getYear(),
                record.getStatus(), record.getTimeIn() == null ? "" : record.getTimeIn().toString());
    }

    private static danitech.shulebase.view.teacher.RoleTab.TeacherRoleRow toTeacherRoleRow(
            TeachersRoleDao.RoleDetail detail
    ) {
        TeachersRole role = detail.role();
        return new danitech.shulebase.view.teacher.RoleTab.TeacherRoleRow(
                Math.toIntExact(role.getId()), role.getRegistrationNo(), detail.teacherName(),
                role.getTypeOfTeacher(), role.getGrade(), role.getStream(), role.getSubject());
    }

    private static TeacherLeave toTeacherLeave(
            danitech.shulebase.view.teacher.LeaveTab.TeacherLeaveRow row,
            long schoolId,
            String teacherId
    ) {
        TeacherLeave leave = new TeacherLeave();
        leave.setId(row.id());
        leave.setSchoolId(schoolId);
        leave.setTeacherId(teacherId);
        leave.setLeaveType(row.leaveType());
        leave.setReason(row.notes());
        leave.setStartDate(row.startDate());
        leave.setEndDate(row.endDate());
        leave.setDuration(Math.toIntExact(row.daysCount()));
        leave.setStatus(row.status());
        leave.setAppliedOn(java.time.LocalDate.now());
        leave.setAdminNote(row.notes());
        return leave;
    }

    private static danitech.shulebase.view.teacher.LeaveTab.TeacherLeaveRow toTeacherLeaveRow(
            TeacherLeaveDao.TeacherLeaveDetail detail
    ) {
        TeacherLeave leave = detail.leave();
        String notes = leave.getAdminNote() == null || leave.getAdminNote().isBlank()
                ? leave.getReason()
                : leave.getAdminNote();
        return new danitech.shulebase.view.teacher.LeaveTab.TeacherLeaveRow(
                Math.toIntExact(leave.getId()), leave.getTeacherId(), detail.teacherName(),
                leave.getLeaveType(), leave.getStartDate(), leave.getEndDate(), leave.getDuration(),
                leave.getStatus(), notes);
    }

    private void refreshDashboard(DashboardView dashboard) {
        long schoolId = AppSession.getSchoolId();
        Integer year = dashboard.getSelectedYear();
        String term = dashboard.getSelectedTerm();
        String grade = dashboard.getSelectedGrade();
        String stream = dashboard.getSelectedStream();
        Task<DashboardDao.DashboardStats> task = new Task<>() {
            @Override
            protected DashboardDao.DashboardStats call() throws Exception {
                return new DashboardDao().loadStats(schoolId, year, term, grade, stream);
            }
        };
        task.setOnSucceeded(event -> {
            DashboardDao.DashboardStats stats = task.getValue();
            dashboard.setLearnerMetrics(stats.totalStudents(), stats.maleStudents(), stats.femaleStudents());
            dashboard.setTeacherMetrics(stats.totalTeachers(), stats.teachersOnLeave(), stats.classTeachersCount());
            dashboard.setFeeMetrics(stats.feeCollected(), stats.feeExpected());
            int attendanceCount = stats.presentToday() + stats.absentToday();
            double presentRate = attendanceCount == 0 ? 0.0 : stats.presentToday() * 100.0 / attendanceCount;
            dashboard.setAttendanceMetrics(presentRate, stats.presentToday(), stats.absentToday());
            dashboard.setClassDistribution(stats.studentsPerGrade(), stats.totalStudents());
            dashboard.setRecentActivities(FXCollections.observableArrayList(
                    stats.recentActivities().stream()
                            .map(item -> new DashboardView.RecentActivityRow(
                                    item.timestamp(), item.category(), item.description(), item.statusOrAmount()))
                            .toList()
            ));
        });
        task.setOnFailed(event -> {
            Throwable error = task.getException();
            AlertHelper.error("Dashboard", error == null || error.getMessage() == null
                    ? "Could not load dashboard data."
                    : error.getMessage());
        });
        Thread thread = new Thread(task, "shulebase-dashboard");
        thread.setDaemon(true);
        thread.start();
    }

    @Override
    public void stop() {
        AppSession.clear();
    }
}
