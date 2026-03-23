package dal;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.User;

public class UserDAO extends DBcontext {

    public User login(String email, String password) {
        if (connection == null) return null;
        try {
            String sql = "SELECT u.user_id, u.email, u.password, u.full_name, u.phone, u.is_active, u.role_id, r.role_name "
                    + "FROM [User] u JOIN [Role] r ON u.role_id = r.role_id WHERE u.email = ? AND u.password = ?";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, email);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapResultSet(rs);
            }
        } catch (Exception ex) {
            Logger.getLogger(UserDAO.class.getName()).log(Level.SEVERE, ex.getMessage() != null ? ex.getMessage() : "Error", ex);
        }
        return null;
    }

    public User getById(int userId) {
        try {
            String sql = "SELECT u.*, r.role_name FROM [User] u JOIN [Role] r ON u.role_id = r.role_id WHERE u.user_id = ?";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapResultSet(rs);
            }
        } catch (Exception ex) {
            Logger.getLogger(UserDAO.class.getName()).log(Level.SEVERE, ex.getMessage() != null ? ex.getMessage() : "Error", ex);
        }
        return null;
    }

    public User getByEmail(String email) {
        try {
            String sql = "SELECT u.*, r.role_name FROM [User] u JOIN [Role] r ON u.role_id = r.role_id WHERE u.email = ?";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapResultSet(rs);
            }
        } catch (Exception ex) {
            Logger.getLogger(UserDAO.class.getName()).log(Level.SEVERE, ex.getMessage() != null ? ex.getMessage() : "Error", ex);
        }
        return null;
    }

    public boolean register(User u) {
        if (connection == null) return false;
        try {
            String sql = "INSERT INTO [User] (email, password, full_name, phone, role_id) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, u.getEmail());
            ps.setString(2, u.getPassword());
            ps.setString(3, u.getFullName());
            ps.setString(4, u.getPhone());
            ps.setInt(5, u.getRoleId());
            int row = ps.executeUpdate();
            return row > 0;
        } catch (Exception ex) {
            Logger.getLogger(UserDAO.class.getName()).log(Level.SEVERE, ex.getMessage() != null ? ex.getMessage() : "Error", ex);
        }
        return false;
    }

    public boolean updateProfile(int userId, String fullName, String phone) {
        try {
            String sql = "UPDATE [User] SET full_name = ?, phone = ? WHERE user_id = ?";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, fullName);
            ps.setString(2, phone != null ? phone : "");
            ps.setInt(3, userId);
            int row = ps.executeUpdate();
            return row > 0;
        } catch (Exception ex) {
            Logger.getLogger(UserDAO.class.getName()).log(Level.SEVERE, ex.getMessage() != null ? ex.getMessage() : "Error", ex);
        }
        return false;
    }

    public boolean updatePassword(int userId, String newPassword) {
        try {
            String sql = "UPDATE [User] SET password = ? WHERE user_id = ?";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, newPassword);
            ps.setInt(2, userId);
            int row = ps.executeUpdate();
            return row > 0;
        } catch (Exception ex) {
            Logger.getLogger(UserDAO.class.getName()).log(Level.SEVERE, ex.getMessage() != null ? ex.getMessage() : "Error", ex);
        }
        return false;
    }

    public boolean emailExists(String email) {
        return getByEmail(email) != null;
    }

    public int countAll() {
        if (connection == null) return 0;
        try {
            var ps = connection.prepareStatement("SELECT COUNT(*) FROM [User]");
            var rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        } catch (Exception ex) {
            Logger.getLogger(UserDAO.class.getName()).log(Level.SEVERE, ex.getMessage(), ex);
        }
        return 0;
    }

    public List<User> getRecentUsers(int limit) {
        List<User> list = new ArrayList<>();
        if (connection == null) return list;
        try {
            String sql = "SELECT TOP " + limit + " u.*, r.role_name FROM [User] u JOIN [Role] r ON u.role_id = r.role_id ORDER BY u.user_id DESC";
            PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapResultSet(rs));
        } catch (Exception ex) {
            Logger.getLogger(UserDAO.class.getName()).log(Level.SEVERE, ex.getMessage(), ex);
        }
        return list;
    }

    public List<User> searchUsers(String keyword, Integer roleFilter, Boolean activeFilter) {
        List<User> list = new ArrayList<>();
        if (connection == null) return list;
        try {
            StringBuilder sql = new StringBuilder("SELECT u.*, r.role_name FROM [User] u JOIN [Role] r ON u.role_id = r.role_id WHERE 1=1");
            List<Object> params = new ArrayList<>();
            if (keyword != null && !keyword.trim().isEmpty()) {
                sql.append(" AND (u.email LIKE ? OR u.full_name LIKE ?)");
                String k = "%" + keyword.trim() + "%";
                params.add(k);
                params.add(k);
            }
            if (roleFilter != null) {
                sql.append(" AND u.role_id = ?");
                params.add(roleFilter);
            }
            if (activeFilter != null) {
                sql.append(" AND u.is_active = ?");
                params.add(activeFilter);
            }
            sql.append(" ORDER BY u.user_id ASC");
            PreparedStatement ps = connection.prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapResultSet(rs));
        } catch (Exception ex) {
            Logger.getLogger(UserDAO.class.getName()).log(Level.SEVERE, ex.getMessage(), ex);
        }
        return list;
    }

    public boolean updateRole(int userId, int roleId) {
        if (connection == null) return false;
        try {
            String sql = "UPDATE [User] SET role_id = ? WHERE user_id = ?";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, roleId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (Exception ex) {
            Logger.getLogger(UserDAO.class.getName()).log(Level.SEVERE, ex.getMessage(), ex);
        }
        return false;
    }

    public boolean updateActive(int userId, boolean active) {
        if (connection == null) return false;
        try {
            String sql = "UPDATE [User] SET is_active = ? WHERE user_id = ?";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setBoolean(1, active);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (Exception ex) {
            Logger.getLogger(UserDAO.class.getName()).log(Level.SEVERE, ex.getMessage(), ex);
        }
        return false;
    }

    private User mapResultSet(ResultSet rs) throws SQLException {
        User u = new User();
        u.setUserId(rs.getInt("user_id"));
        u.setEmail(rs.getString("email"));
        u.setPassword(rs.getString("password"));
        u.setFullName(rs.getString("full_name"));
        u.setPhone(rs.getString("phone"));
        u.setActive(rs.getBoolean("is_active"));
        u.setRoleId(rs.getInt("role_id"));
        u.setRoleName(rs.getString("role_name"));
        try { u.setCreatedAt(rs.getTimestamp("created_at")); } catch (SQLException ignore) {}
        return u;
    }
}
