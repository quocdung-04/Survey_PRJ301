package dal;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.Survey;

public class SurveyDAO extends DBcontext {

    public List<Survey> getByCreatorId(int creatorId) {
        return getByCreatorIdWithApproval(creatorId, null);
    }

    public List<Survey> getByCreatorIdWithApproval(int creatorId, Integer approvalStatus) {
        List<Survey> list = new ArrayList<>();
        try {
            StringBuilder sql = new StringBuilder("SELECT s.*, u.full_name as creator_name FROM Survey s "
                    + "LEFT JOIN [User] u ON s.creator_id = u.user_id WHERE s.creator_id = ?");
            if (approvalStatus != null) {
                sql.append(" AND s.approval_status = ?");
            }
            sql.append(" ORDER BY s.created_at DESC");
            PreparedStatement ps = connection.prepareStatement(sql.toString());
            ps.setInt(1, creatorId);
            if (approvalStatus != null) ps.setInt(2, approvalStatus);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapResultSet(rs));
        } catch (Exception ex) {
            Logger.getLogger(SurveyDAO.class.getName()).log(Level.SEVERE, ex.getMessage() != null ? ex.getMessage() : "Error", ex);
        }
        return list;
    }

    public Survey getById(int surveyId) {
        try {
            String sql = "SELECT s.*, u.full_name as creator_name FROM Survey s "
                    + "LEFT JOIN [User] u ON s.creator_id = u.user_id WHERE s.survey_id = ?";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, surveyId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapResultSet(rs);
            }
        } catch (Exception ex) {
            Logger.getLogger(SurveyDAO.class.getName()).log(Level.SEVERE, ex.getMessage() != null ? ex.getMessage() : "Error", ex);
        }
        return null;
    }

    public boolean insert(Survey s) {
        try {
            String sql = "INSERT INTO Survey (title, description, creator_id, is_public, start_date, end_date, status, short_link, approval_status) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, s.getTitle());
            ps.setString(2, s.getDescription());
            ps.setInt(3, s.getCreatorId());
            ps.setBoolean(4, s.isPublic());
            ps.setTimestamp(5, s.getStartDate());
            ps.setTimestamp(6, s.getEndDate());
            ps.setBoolean(7, s.isStatus());
            ps.setString(8, s.getShortLink());
            ps.setInt(9, s.getApprovalStatus());
            int row = ps.executeUpdate();
            return row > 0;
        } catch (Exception ex) {
            Logger.getLogger(SurveyDAO.class.getName()).log(Level.SEVERE, ex.getMessage() != null ? ex.getMessage() : "Error", ex);
        }
        return false;
    }

    public boolean update(Survey s) {
        try {
            String sql = "UPDATE Survey SET title=?, description=?, is_public=?, start_date=?, end_date=?, status=? WHERE survey_id=?";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, s.getTitle());
            ps.setString(2, s.getDescription());
            ps.setBoolean(3, s.isPublic());
            ps.setTimestamp(4, s.getStartDate());
            ps.setTimestamp(5, s.getEndDate());
            ps.setBoolean(6, s.isStatus());
            ps.setInt(7, s.getSurveyId());
            int row = ps.executeUpdate();
            return row > 0;
        } catch (Exception ex) {
            Logger.getLogger(SurveyDAO.class.getName()).log(Level.SEVERE, ex.getMessage() != null ? ex.getMessage() : "Error", ex);
        }
        return false;
    }

    public boolean delete(int surveyId) {
        try {
            String sql = "DELETE FROM Survey WHERE survey_id = ?";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, surveyId);
            int row = ps.executeUpdate();
            return row > 0;
        } catch (Exception ex) {
            Logger.getLogger(SurveyDAO.class.getName()).log(Level.SEVERE, ex.getMessage() != null ? ex.getMessage() : "Error", ex);
        }
        return false;
    }

    public String generateShortLink() {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789";
        StringBuilder sb = new StringBuilder(8);
        java.util.Random r = new java.util.Random();
        for (int i = 0; i < 8; i++) {
            sb.append(chars.charAt(r.nextInt(chars.length())));
        }
        return sb.toString();
    }

    public List<Survey> getRecentSurveys(int limit) {
        List<Survey> list = new ArrayList<>();
        if (connection == null) return list;
        try {
            String sql = "SELECT TOP " + limit + " s.*, u.full_name as creator_name FROM Survey s "
                    + "LEFT JOIN [User] u ON s.creator_id = u.user_id WHERE (s.approval_status = 1 OR s.approval_status IS NULL) AND (s.is_hidden = 0 OR s.is_hidden IS NULL) ORDER BY s.created_at DESC";
            PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (Exception ex) {
            Logger.getLogger(SurveyDAO.class.getName()).log(Level.SEVERE, ex.getMessage() != null ? ex.getMessage() : "Error", ex);
        }
        return list;
    }

    public List<Survey> getFeaturedByCreatorId(int creatorId, int limit) {
        List<Survey> list = new ArrayList<>();
        if (connection == null) return list;
        try {
            String sql = "SELECT TOP " + limit + " s.*, u.full_name as creator_name FROM Survey s "
                    + "LEFT JOIN [User] u ON s.creator_id = u.user_id WHERE s.creator_id = ? AND s.status = 1 AND (s.approval_status = 1 OR s.approval_status IS NULL) ORDER BY s.created_at DESC";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, creatorId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapResultSet(rs));
        } catch (Exception ex) {
            Logger.getLogger(SurveyDAO.class.getName()).log(Level.SEVERE, ex.getMessage() != null ? ex.getMessage() : "Error", ex);
        }
        return list;
    }

    public List<Survey> getFeaturedSurveys(int limit) {
        List<Survey> list = new ArrayList<>();
        if (connection == null) return list;
        try {
            String sql = "SELECT TOP " + limit + " s.*, u.full_name as creator_name FROM Survey s "
                    + "LEFT JOIN [User] u ON s.creator_id = u.user_id WHERE s.status = 1 AND (s.approval_status = 1 OR s.approval_status IS NULL) AND (s.is_hidden = 0 OR s.is_hidden IS NULL) ORDER BY s.created_at DESC";
            PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (Exception ex) {
            Logger.getLogger(SurveyDAO.class.getName()).log(Level.SEVERE, ex.getMessage() != null ? ex.getMessage() : "Error", ex);
        }
        return list;
    }

    public Survey getByShortLink(String shortLink) {
        if (connection == null || shortLink == null || shortLink.isEmpty()) return null;
        try {
            String sql = "SELECT s.*, u.full_name as creator_name FROM Survey s "
                    + "LEFT JOIN [User] u ON s.creator_id = u.user_id WHERE s.short_link = ? AND (s.is_hidden = 0 OR s.is_hidden IS NULL)";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, shortLink);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapResultSet(rs);
            }
        } catch (Exception ex) {
            Logger.getLogger(SurveyDAO.class.getName()).log(Level.SEVERE, ex.getMessage() != null ? ex.getMessage() : "Error", ex);
        }
        return null;
    }

    public int countAll() {
        if (connection == null) return 0;
        try {
            var ps = connection.prepareStatement("SELECT COUNT(*) FROM Survey");
            var rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        } catch (Exception ex) {
            Logger.getLogger(SurveyDAO.class.getName()).log(Level.SEVERE, ex.getMessage(), ex);
        }
        return 0;
    }

    public boolean shortLinkExists(String link) {
        try {
            String sql = "SELECT 1 FROM Survey WHERE short_link = ?";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, link);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (Exception ex) {
            Logger.getLogger(SurveyDAO.class.getName()).log(Level.SEVERE, ex.getMessage() != null ? ex.getMessage() : "Error", ex);
        }
        return false;
    }

    /**
     * Tìm kiếm và lọc danh sách khảo sát.
     * keyword: tìm trong title (null/empty = bỏ qua)
     * statusFilter: "all" | "open" | "closed" (null = all)
     */
    public List<Survey> searchSurveys(String keyword, String statusFilter) {
        List<Survey> list = new ArrayList<>();
        if (connection == null) return list;
        try {
            StringBuilder sql = new StringBuilder("SELECT s.*, u.full_name as creator_name FROM Survey s "
                    + "LEFT JOIN [User] u ON s.creator_id = u.user_id WHERE 1=1");
            List<Object> params = new ArrayList<>();
            if (keyword != null && !keyword.trim().isEmpty()) {
                sql.append(" AND s.title LIKE ?");
                params.add("%" + keyword.trim() + "%");
            }
            if ("open".equalsIgnoreCase(statusFilter)) {
                sql.append(" AND s.status = 1");
            } else if ("closed".equalsIgnoreCase(statusFilter)) {
                sql.append(" AND s.status = 0");
            }
            sql.append(" AND (s.approval_status = 1 OR s.approval_status IS NULL) AND (s.is_hidden = 0 OR s.is_hidden IS NULL)");
            sql.append(" ORDER BY s.created_at DESC");
            PreparedStatement ps = connection.prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (Exception ex) {
            Logger.getLogger(SurveyDAO.class.getName()).log(Level.SEVERE, ex.getMessage() != null ? ex.getMessage() : "Error", ex);
        }
        return list;
    }

    private Survey mapResultSet(ResultSet rs) throws SQLException {
        Survey s = new Survey();
        s.setSurveyId(rs.getInt("survey_id"));
        s.setTitle(rs.getString("title"));
        s.setDescription(rs.getString("description"));
        s.setCreatorId(rs.getInt("creator_id"));
        s.setCreatorName(rs.getString("creator_name"));
        s.setPublic(rs.getBoolean("is_public"));
        s.setStartDate(rs.getTimestamp("start_date"));
        s.setEndDate(rs.getTimestamp("end_date"));
        s.setStatus(rs.getBoolean("status"));
        s.setShortLink(rs.getString("short_link"));
        s.setCreatedAt(rs.getTimestamp("created_at"));
        try {
            s.setApprovalStatus(rs.getInt("approval_status"));
        } catch (SQLException e) { s.setApprovalStatus(1); }
        try {
            s.setRejectionReason(rs.getString("rejection_reason"));
        } catch (SQLException e) { /* column có thể chưa có */ }
        try {
            s.setHidden(rs.getBoolean("is_hidden"));
        } catch (SQLException e) { s.setHidden(false); }
        return s;
    }

    public boolean updateIsHidden(int surveyId, boolean hidden) {
        if (connection == null) return false;
        try {
            String sql = "UPDATE Survey SET is_hidden = ? WHERE survey_id = ?";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setBoolean(1, hidden);
            ps.setInt(2, surveyId);
            return ps.executeUpdate() > 0;
        } catch (Exception ex) {
            Logger.getLogger(SurveyDAO.class.getName()).log(Level.SEVERE, ex.getMessage(), ex);
        }
        return false;
    }

    /** Lấy tất cả survey (cho Creator xem thống kê toàn bộ). */
    public List<Survey> getAllSurveys() {
        List<Survey> list = new ArrayList<>();
        if (connection == null) return list;
        try {
            String sql = "SELECT s.*, u.full_name as creator_name FROM Survey s "
                    + "LEFT JOIN [User] u ON s.creator_id = u.user_id ORDER BY s.created_at DESC";
            PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapResultSet(rs));
        } catch (Exception ex) {
            Logger.getLogger(SurveyDAO.class.getName()).log(Level.SEVERE, ex.getMessage() != null ? ex.getMessage() : "Error", ex);
        }
        return list;
    }

    /** Lấy danh sách survey chờ duyệt (cho Creator). */
    public List<Survey> getPendingSurveys() {
        List<Survey> list = new ArrayList<>();
        if (connection == null) return list;
        try {
            String sql = "SELECT s.*, u.full_name as creator_name FROM Survey s "
                    + "LEFT JOIN [User] u ON s.creator_id = u.user_id WHERE s.approval_status = 0 ORDER BY s.created_at DESC";
            PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapResultSet(rs));
        } catch (Exception ex) {
            Logger.getLogger(SurveyDAO.class.getName()).log(Level.SEVERE, ex.getMessage() != null ? ex.getMessage() : "Error", ex);
        }
        return list;
    }

    /** Cập nhật trạng thái duyệt. */
    public boolean updateApprovalStatus(int surveyId, int approvalStatus, String rejectionReason) {
        if (connection == null) return false;
        try {
            String sql = "UPDATE Survey SET approval_status = ?, rejection_reason = ? WHERE survey_id = ?";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, approvalStatus);
            ps.setString(2, rejectionReason);
            ps.setInt(3, surveyId);
            return ps.executeUpdate() > 0;
        } catch (Exception ex) {
            Logger.getLogger(SurveyDAO.class.getName()).log(Level.SEVERE, ex.getMessage() != null ? ex.getMessage() : "Error", ex);
        }
        return false;
    }
}
