package controler.admin;

import dal.ReportDAO;
import dal.SurveyDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Report;
import model.User;

import java.io.IOException;
import java.util.List;

/**
 * Admin quản lý báo cáo: duyệt/từ chối, ẩn survey.
 */
public class AdminReportController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        User admin = (User) session.getAttribute("user");
        if (admin == null || admin.getRoleId() != 1) {
            response.sendRedirect(request.getContextPath() + "/loginController");
            return;
        }

        String statusStr = request.getParameter("status");
        ReportDAO dao = new ReportDAO();
        List<Report> reports;
        if (statusStr != null && !statusStr.isEmpty()) {
            try {
                int status = Integer.parseInt(statusStr);
                reports = dao.getReportsByStatus(status);
            } catch (NumberFormatException e) {
                reports = dao.getAllReports();
            }
        } else {
            reports = dao.getAllReports();
        }

        request.setAttribute("reports", reports);
        request.setAttribute("statusFilter", statusStr);
        request.getRequestDispatcher("/view/admin/adminReportList.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        User admin = (User) session.getAttribute("user");
        if (admin == null || admin.getRoleId() != 1) {
            response.sendRedirect(request.getContextPath() + "/loginController");
            return;
        }

        String action = request.getParameter("action");
        String reportIdStr = request.getParameter("reportId");
        if (action == null || reportIdStr == null || reportIdStr.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/adminReportController");
            return;
        }

        try {
            int reportId = Integer.parseInt(reportIdStr);
            ReportDAO reportDAO = new ReportDAO();
            Report r = reportDAO.getById(reportId);
            if (r == null) {
                response.sendRedirect(request.getContextPath() + "/adminReportController");
                return;
            }

            if ("approve".equals(action)) {
                if (r.getStatus() == 0) {
                    reportDAO.updateStatus(reportId, 1, admin.getUserId());
                    session.setAttribute("adminReportMsg", "Đã duyệt báo cáo.");
                }
            } else if ("reject".equals(action)) {
                if (r.getStatus() == 0) {
                    reportDAO.updateStatus(reportId, 2, admin.getUserId());
                    session.setAttribute("adminReportMsg", "Đã từ chối báo cáo.");
                }
            } else if ("hideSurvey".equals(action)) {
                SurveyDAO surveyDAO = new SurveyDAO();
                if (surveyDAO.updateIsHidden(r.getSurveyId(), true)) {
                    if (r.getStatus() == 0) {
                        reportDAO.updateStatus(reportId, 1, admin.getUserId());
                    }
                    session.setAttribute("adminReportMsg", "Đã ẩn khảo sát và cập nhật báo cáo.");
                } else {
                    session.setAttribute("adminReportMsg", "Ẩn khảo sát thất bại.");
                }
            } else if ("unhideSurvey".equals(action)) {
                SurveyDAO surveyDAO = new SurveyDAO();
                if (surveyDAO.updateIsHidden(r.getSurveyId(), false)) {
                    session.setAttribute("adminReportMsg", "Đã hiển thị lại khảo sát.");
                } else {
                    session.setAttribute("adminReportMsg", "Cập nhật thất bại.");
                }
            }
        } catch (NumberFormatException ignored) {}
        response.sendRedirect(request.getContextPath() + "/adminReportController");
    }
}
