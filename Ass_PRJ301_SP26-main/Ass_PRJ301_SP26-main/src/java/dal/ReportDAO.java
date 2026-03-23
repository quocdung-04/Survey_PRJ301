package dal;

import model.Report;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ReportDAO extends DBcontext {

    public int insert(Report r) {
        if (connection == null) return -1;
        try {
            String sql = "INSERT INTO [Report] (survey_id, user_id, reason, status) VALUES (?, ?, ?, 0)";
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, r.getSurveyId());
            ps.setInt(2, r.getUserId());
            ps.setString(3, r.getReason());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        } catch (Exception ex) {
            Logger.getLogger(ReportDAO.class.getName()).log(Level.SEVERE, ex.getMessage(), ex);
        }
        return -1;
    }

    public List<Report> getPendingReports() {
        return getReportsByStatus(0);
    }

    public List<Report> getReportsByStatus(int status) {
        List<Report> list = new ArrayList<>();
        if (connection == null) return list;
        try {
            String sql = "SELECT r.*, s.title as survey_title, u.full_name as reporter_name, ISNULL(s.is_hidden,0) as survey_hidden " +
                    "FROM [Report] r INNER JOIN Survey s ON r.survey_id = s.survey_id " +
                    "INNER JOIN [User] u ON r.user_id = u.user_id WHERE r.status = ? ORDER BY r.created_at DESC";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, status);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapReport(rs));
        } catch (Exception ex) {
            Logger.getLogger(ReportDAO.class.getName()).log(Level.SEVERE, ex.getMessage(), ex);
        }
        return list;
    }

    public List<Report> getRecentReports(int limit) {
        List<Report> list = new ArrayList<>();
        if (connection == null) return list;
        try {
            String sql = "SELECT TOP " + limit + " r.*, s.title as survey_title, u.full_name as reporter_name, ISNULL(s.is_hidden,0) as survey_hidden " +
                    "FROM [Report] r INNER JOIN Survey s ON r.survey_id = s.survey_id " +
                    "INNER JOIN [User] u ON r.user_id = u.user_id ORDER BY r.created_at DESC";
            PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapReport(rs));
        } catch (Exception ex) {
            Logger.getLogger(ReportDAO.class.getName()).log(Level.SEVERE, ex.getMessage(), ex);
        }
        return list;
    }

    public List<Report> getAllReports() {
        List<Report> list = new ArrayList<>();
        if (connection == null) return list;
        try {
            String sql = "SELECT r.*, s.title as survey_title, u.full_name as reporter_name, ISNULL(s.is_hidden,0) as survey_hidden " +
                    "FROM [Report] r INNER JOIN Survey s ON r.survey_id = s.survey_id " +
                    "INNER JOIN [User] u ON r.user_id = u.user_id ORDER BY r.created_at DESC";
            PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapReport(rs));
        } catch (Exception ex) {
            Logger.getLogger(ReportDAO.class.getName()).log(Level.SEVERE, ex.getMessage(), ex);
        }
        return list;
    }

    public Report getById(int reportId) {
        if (connection == null) return null;
        try {
            String sql = "SELECT r.*, s.title as survey_title, u.full_name as reporter_name, ISNULL(s.is_hidden,0) as survey_hidden " +
                    "FROM [Report] r INNER JOIN Survey s ON r.survey_id = s.survey_id " +
                    "INNER JOIN [User] u ON r.user_id = u.user_id WHERE r.report_id = ?";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, reportId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapReport(rs);
        } catch (Exception ex) {
            Logger.getLogger(ReportDAO.class.getName()).log(Level.SEVERE, ex.getMessage(), ex);
        }
        return null;
    }

    public boolean updateStatus(int reportId, int status, int adminId) {
        if (connection == null) return false;
        try {
            String sql = "UPDATE [Report] SET status = ?, admin_id = ?, processed_at = GETDATE() WHERE report_id = ?";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, status);
            ps.setInt(2, adminId);
            ps.setInt(3, reportId);
            return ps.executeUpdate() > 0;
        } catch (Exception ex) {
            Logger.getLogger(ReportDAO.class.getName()).log(Level.SEVERE, ex.getMessage(), ex);
        }
        return false;
    }

    public int countPending() {
        if (connection == null) return 0;
        try {
            String sql = "SELECT COUNT(*) FROM [Report] WHERE status = 0";
            PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (Exception ex) {
            Logger.getLogger(ReportDAO.class.getName()).log(Level.SEVERE, ex.getMessage(), ex);
        }
        return 0;
    }

    public boolean hasUserReportedSurvey(int surveyId, int userId) {
        if (connection == null) return false;
        try {
            String sql = "SELECT 1 FROM [Report] WHERE survey_id = ? AND user_id = ? AND status = 0";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, surveyId);
            ps.setInt(2, userId);
            return ps.executeQuery().next();
        } catch (Exception ex) {
            Logger.getLogger(ReportDAO.class.getName()).log(Level.SEVERE, ex.getMessage(), ex);
        }
        return false;
    }

    private Report mapReport(ResultSet rs) throws java.sql.SQLException {
        Report r = new Report();
        r.setReportId(rs.getInt("report_id"));
        r.setSurveyId(rs.getInt("survey_id"));
        r.setUserId(rs.getInt("user_id"));
        r.setReason(rs.getString("reason"));
        r.setStatus(rs.getInt("status"));
        r.setAdminId(rs.getObject("admin_id") != null ? rs.getInt("admin_id") : null);
        r.setProcessedAt(rs.getTimestamp("processed_at"));
        r.setCreatedAt(rs.getTimestamp("created_at"));
        r.setSurveyTitle(rs.getString("survey_title"));
        r.setReporterName(rs.getString("reporter_name"));
        try { r.setSurveyHidden(rs.getBoolean("survey_hidden")); } catch (Exception e) {}
        return r;
    }
}
