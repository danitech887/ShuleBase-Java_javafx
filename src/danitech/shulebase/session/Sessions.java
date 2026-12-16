package danitech.shulebase.session;

import java.time.LocalDate;

/**
 * Holds active school and authenticated user session state across ShuleBase views,
 * controllers, and PostgreSQL DAOs.
 */
public final class Sessions {
    public static final long DEFAULT_SCHOOL_ID = 2L;

    private static volatile long schoolId = DEFAULT_SCHOOL_ID;
    private static volatile String schoolName = "";
    private static volatile String schoolCode = "";

    private static volatile long userId = 0L;
    private static volatile String username = "";
    private static volatile String role = "";
    private static volatile String registrationNo = "";

    private static volatile int academicYear = LocalDate.now().getYear();
    private static volatile String activeTerm = "Term 1";

    private Sessions() {
        // Prevent instantiation
    }

    /**
     * Populates session details after successful authentication / school selection.
     */
    public static synchronized void startLoginSession(
            long idOfSchool,
            String nameOfSchool,
            long loggedInUserId,
            String loggedInUsername,
            String userRole,
            String regNo) {
        schoolId = idOfSchool > 0 ? idOfSchool : DEFAULT_SCHOOL_ID;
        schoolName = nameOfSchool != null ? nameOfSchool.trim() : "";
        userId = loggedInUserId;
        username = loggedInUsername != null ? loggedInUsername.trim() : "";
        role = userRole != null ? userRole.trim() : "";
        registrationNo = regNo != null ? regNo.trim() : "";
    }

    /**
     * Sets active school context directly (useful before login lookup or during setup).
     */
    public static synchronized void setSchoolContext(long idOfSchool, String nameOfSchool) {
        schoolId = idOfSchool > 0 ? idOfSchool : DEFAULT_SCHOOL_ID;
        schoolName = nameOfSchool != null ? nameOfSchool.trim() : "";
    }

    public static synchronized void setAcademicPeriod(int year, String term) {
        if (year > 0) {
            academicYear = year;
        }
        if (term != null && !term.isBlank()) {
            activeTerm = term.trim();
        }
    }

    public static boolean isLoggedIn() {
        return schoolId > 0 && username != null && !username.isBlank();
    }

    public static boolean hasSchoolContext() {
        return schoolId > 0;
    }

    /**
     * Clears authenticated user session data on logout and resets schoolId to default (2L).
     */
    public static synchronized void clearSession() {
        schoolId = DEFAULT_SCHOOL_ID;
        schoolName = "";
        schoolCode = "";
        userId = 0L;
        username = "";
        role = "";
        registrationNo = "";
    }

    public static long getSchoolId() {
        return schoolId > 0 ? schoolId : DEFAULT_SCHOOL_ID;
    }

    public static void setSchoolId(long idOfSchool) {
        schoolId = idOfSchool > 0 ? idOfSchool : DEFAULT_SCHOOL_ID;
    }

    public static String getSchoolName() {
        return schoolName;
    }

    public static void setSchoolName(String nameOfSchool) {
        schoolName = nameOfSchool != null ? nameOfSchool.trim() : "";
    }

    public static String getSchoolCode() {
        return schoolCode;
    }

    public static void setSchoolCode(String code) {
        schoolCode = code != null ? code.trim() : "";
    }

    public static long getUserId() {
        return userId;
    }

    public static void setUserId(long idOfUser) {
        userId = idOfUser;
    }

    public static String getUsername() {
        return username;
    }

    public static void setUsername(String nameOfUser) {
        username = nameOfUser != null ? nameOfUser.trim() : "";
    }

    public static String getRole() {
        return role;
    }

    public static void setRole(String userRole) {
        role = userRole != null ? userRole.trim() : "";
    }

    public static String getRegistrationNo() {
        return registrationNo;
    }

    public static void setRegistrationNo(String regNo) {
        registrationNo = regNo != null ? regNo.trim() : "";
    }

    public static int getAcademicYear() {
        return academicYear;
    }

    public static String getActiveTerm() {
        return activeTerm;
    }
}