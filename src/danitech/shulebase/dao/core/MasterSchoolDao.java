package danitech.shulebase.dao.core;

import danitech.shulebase.config.Database;
import danitech.shulebase.model.core.MasterSchool;
import danitech.shulebase.util.DateHelper;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for {@link MasterSchool} ({@code school_info}).
 */
public class MasterSchoolDao {
    public List<MasterSchool> findAll() throws SQLException {
        String sql = "SELECT id, school_name, po_box, address, contact, email_address, logo_path, " +
                "created_at, motto, vision, status FROM " + MasterSchool.TABLE_NAME + " ORDER BY id";
        List<MasterSchool> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public MasterSchool findById(long id) throws SQLException {
        String sql = "SELECT id, school_name, po_box, address, contact, email_address, logo_path, " +
                "created_at, motto, vision, status FROM " + MasterSchool.TABLE_NAME + " WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public MasterSchool findFirst() throws SQLException {
        String sql = "SELECT id, school_name, po_box, address, contact, email_address, logo_path, " +
                "created_at, motto, vision, status FROM " + MasterSchool.TABLE_NAME + " ORDER BY id LIMIT 1";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? mapRow(rs) : null;
        }
    }

    public MasterSchool save(MasterSchool school) throws SQLException {
        if (school.getId() > 0) {
            String sql = "UPDATE " + MasterSchool.TABLE_NAME +
                    " SET school_name = ?, po_box = ?, address = ?, contact = ?, email_address = ?, " +
                    "motto = ?, vision = ?, status = ? WHERE id = ?";
            try (Connection conn = Database.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, school.getSchoolName());
                ps.setString(2, school.getPoBox());
                ps.setString(3, school.getAddress());
                ps.setString(4, school.getContact());
                ps.setString(5, school.getEmailAddress());
                ps.setString(6, school.getMotto());
                ps.setString(7, school.getVision());
                ps.setString(8, school.getStatus());
                ps.setLong(9, school.getId());
                ps.executeUpdate();
            }
            return school;
        } else {
            String sql = "INSERT INTO " + MasterSchool.TABLE_NAME +
                    " (school_name, po_box, address, contact, email_address, logo_path, created_at, motto, vision, status) " +
                    "VALUES (?, ?, ?, ?, ?, ?, NOW(), ?, ?, ?)";
            try (Connection conn = Database.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, school.getSchoolName());
                ps.setString(2, school.getPoBox());
                ps.setString(3, school.getAddress());
                ps.setString(4, school.getContact());
                ps.setString(5, school.getEmailAddress());
                ps.setString(6, school.getLogoPath() != null ? school.getLogoPath() : "");
                ps.setString(7, school.getMotto());
                ps.setString(8, school.getVision());
                ps.setString(9, school.getStatus() != null ? school.getStatus() : "Approved");
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) school.setId(keys.getLong(1));
                }
            }
            return school;
        }
    }

    private MasterSchool mapRow(ResultSet rs) throws SQLException {
        MasterSchool s = new MasterSchool();
        s.setId(rs.getLong("id"));
        s.setSchoolName(rs.getString("school_name"));
        s.setPoBox(rs.getString("po_box"));
        s.setAddress(rs.getString("address"));
        s.setContact(rs.getString("contact"));
        s.setEmailAddress(rs.getString("email_address"));
        s.setLogoPath(rs.getString("logo_path"));
        s.setCreatedAt(DateHelper.getLocalDateTime(rs, "created_at"));
        s.setMotto(rs.getString("motto"));
        s.setVision(rs.getString("vision"));
        s.setStatus(rs.getString("status"));
        return s;
    }
}
