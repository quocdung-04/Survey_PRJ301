package controller;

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

/**
 * User gửi báo cáo khảo sát vi phạm kèm lý do.
 */
public class ReportSurveyController extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        User u = (User) session.getAttribute("user");
        if (u == null) {
            response.sendRedirect(request.getContextPath() + "/loginController");
            return;
        }

        String surveyIdStr = request.getParameter("surveyId");
        String reason = request.getParameter("reason");
        if (surveyIdStr == null || surveyIdStr.isEmpty() || reason == null || reason.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/surveyListController?reportError=1");
            return;
        }

        try {
            int surveyId = Integer.parseInt(surveyIdStr);
            SurveyDAO surveyDAO = new SurveyDAO();
            if (surveyDAO.getById(surveyId) == null) {
                response.sendRedirect(request.getContextPath() + "/surveyListController");
                return;
            }

            ReportDAO reportDAO = new ReportDAO();
            if (reportDAO.hasUserReportedSurvey(surveyId, u.getUserId())) {
                response.sendRedirect(request.getContextPath() + "/surveyDetailController?id=" + surveyId + "&reportError=2");
                return;
            }

            Report r = new Report();
            r.setSurveyId(surveyId);
            r.setUserId(u.getUserId());
            r.setReason(reason.trim());
            if (reportDAO.insert(r) > 0) {
                response.sendRedirect(request.getContextPath() + "/surveyDetailController?id=" + surveyId + "&reportSuccess=1");
            } else {
                response.sendRedirect(request.getContextPath() + "/surveyDetailController?id=" + surveyId + "&reportError=3");
            }
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/surveyListController");
        }
    }
}
