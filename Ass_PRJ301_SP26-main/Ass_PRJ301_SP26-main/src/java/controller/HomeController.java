package controller;

import dal.SurveyDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class HomeController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        SurveyDAO surveyDAO = new SurveyDAO();
        request.setAttribute("recentSurveys", surveyDAO.getRecentSurveys(6));
        request.setAttribute("featuredSurveys", surveyDAO.getFeaturedSurveys(6));
        request.getRequestDispatcher("view/home.jsp").forward(request, response);
    }
}
