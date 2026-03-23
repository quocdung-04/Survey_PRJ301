package controller;

import dal.ReportDAO;
import dal.SurveyDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Survey;
import model.User;

import java.io.IOException;

/**
 * Xử lý link rút gọn /s/{shortLink}
 */
public class ShortLinkController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null || pathInfo.length() <= 1) {
            response.sendRedirect(request.getContextPath() + "/indexController");
            return;
        }
        String shortLink = pathInfo.substring(1).trim();
        if (shortLink.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/indexController");
            return;
        }

        SurveyDAO dao = new SurveyDAO();
        Survey s = dao.getByShortLink(shortLink);

        if (s == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Khảo sát không tồn tại.");
            return;
        }

        request.setAttribute("survey", s);
        request.setAttribute("returnTo", "list");
        User u = (User) request.getSession().getAttribute("user");
        if (u != null) {
            ReportDAO reportDAO = new ReportDAO();
            request.setAttribute("hasReported", reportDAO.hasUserReportedSurvey(s.getSurveyId(), u.getUserId()));
        }
        request.getRequestDispatcher("/view/surveyDetail.jsp").forward(request, response);
    }
}
