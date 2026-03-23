package controller;

import dal.ReportDAO;
import dal.SurveyDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Survey;
import model.User;

import java.io.IOException;

public class SurveyDetailController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String idStr = request.getParameter("id");
        if (idStr == null || idStr.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/surveyListController");
            return;
        }
        try {
            int id = Integer.parseInt(idStr);
            SurveyDAO dao = new SurveyDAO();
            Survey s = dao.getById(id);
            if (s == null) {
                response.sendRedirect(request.getContextPath() + "/surveyListController");
                return;
            }
            request.setAttribute("survey", s);
            String from = request.getParameter("from");
            request.setAttribute("returnTo", from != null ? from : "list");
            request.setAttribute("reportError", request.getParameter("reportError"));
            request.setAttribute("reportSuccess", request.getParameter("reportSuccess"));
            User u = (User) request.getSession().getAttribute("user");
            if (u != null) {
                ReportDAO reportDAO = new ReportDAO();
                request.setAttribute("hasReported", reportDAO.hasUserReportedSurvey(id, u.getUserId()));
            }
            request.getRequestDispatcher("/view/surveyDetail.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/surveyListController");
        }
    }
}
