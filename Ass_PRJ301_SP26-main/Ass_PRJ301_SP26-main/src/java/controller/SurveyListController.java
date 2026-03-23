package controller;

import dal.SurveyDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Survey;

import java.io.IOException;
import java.util.List;

public class SurveyListController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String keyword = request.getParameter("keyword");
        String statusFilter = request.getParameter("status");
        SurveyDAO dao = new SurveyDAO();
        List<Survey> surveys = dao.searchSurveys(keyword, statusFilter);
        request.setAttribute("surveys", surveys);
        request.setAttribute("keyword", keyword != null ? keyword : "");
        request.setAttribute("statusFilter", statusFilter != null ? statusFilter : "all");
        request.getRequestDispatcher("/view/surveyList.jsp").forward(request, response);
    }
}
