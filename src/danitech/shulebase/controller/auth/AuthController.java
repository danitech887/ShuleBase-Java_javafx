package danitech.shulebase.controller.auth;

import danitech.shulebase.dao.core.UsersDao;
import danitech.shulebase.model.core.Users;

import java.sql.SQLException;

public class AuthController {
    private final UsersDao usersDao;

    public AuthController() {
        this(new UsersDao());
    }

    public AuthController(UsersDao usersDao) {
        this.usersDao = usersDao;
    }

    public Users authenticate(String username, String password) throws SQLException {
        return usersDao.authenticate(username, password);
    }

    public static boolean isSchoolAdmin(Users user) {
        if (user == null || user.isSuperuser() || user.getSchoolId() <= 0 || user.getRole() == null) {
            return false;
        }
        String role = user.getRole().trim().toLowerCase().replaceAll("[^a-z0-9]+", "_");
        return role.equals("admin")
                || role.equals("school_admin")
                || role.equals("administrator")
                || role.equals("school_administrator");
    }
}
