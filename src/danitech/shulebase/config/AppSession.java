package danitech.shulebase.config;

import danitech.shulebase.model.core.MasterSchool;
import danitech.shulebase.model.core.Users;

/**
 * Holds the authenticated user and active MasterSchool context for the desktop session.
 */
public final class AppSession {
    private static Users currentUser;
    private static MasterSchool currentSchool;

    private AppSession() {}

    public static Users getCurrentUser() {
        return currentUser;
    }

    public static void setCurrentUser(Users user) {
        currentUser = user;
    }

    public static MasterSchool getCurrentSchool() {
        return currentSchool;
    }

    public static void setCurrentSchool(MasterSchool school) {
        currentSchool = school;
    }

    public static long getSchoolId() {
        if (currentSchool != null && currentSchool.getId() > 0) {
            return currentSchool.getId();
        }
        if (currentUser != null && currentUser.getSchoolId() > 0) {
            return currentUser.getSchoolId();
        }
        throw new IllegalStateException("No authenticated school is active.");
    }

    public static String getSchoolName() {
        if (currentSchool != null && currentSchool.getSchoolName() != null) {
            return currentSchool.getSchoolName();
        }
        if (currentUser != null && currentUser.getSchoolName() != null) {
            return currentUser.getSchoolName();
        }
        return "ShuleBase";
    }

    public static Long getUserId() {
        return currentUser != null && currentUser.getId() > 0 ? currentUser.getId() : null;
    }

    public static String getUsername() {
        return currentUser != null ? currentUser.getUsername() : "admin";
    }

    public static void clear() {
        currentUser = null;
        currentSchool = null;
    }
}
