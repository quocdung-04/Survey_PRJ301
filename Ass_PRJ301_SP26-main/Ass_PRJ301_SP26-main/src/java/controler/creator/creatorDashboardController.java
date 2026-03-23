package controler.creator;

import dal.ResponseDAO;
import dal.SurveyDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Survey;
import model.User;

import java.io.IOException;
import java.util.List;

public class creatorDashboardController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        User u = (User) session.getAttribute("user");
        if (u == null || (u.getRoleId() != 2 && u.getRoleId() != 3)) {
            response.sendRedirect(request.getContextPath() + "/loginController");
            return;
        }
        SurveyDAO surveyDAO = new SurveyDAO();
        ResponseDAO responseDAO = new ResponseDAO();
        List<Survey> surveys = u.getRoleId() == 3 ? surveyDAO.getAllSurveys() : surveyDAO.getByCreatorId(u.getUserId());
        int surveyCount = surveys.size();
        int responseCount = u.getRoleId() == 3 ? responseDAO.countAll() : responseDAO.countResponsesByCreatorId(u.getUserId());
        List<Survey> featured = u.getRoleId() == 3 ? surveyDAO.getFeaturedSurveys(5) : surveyDAO.getFeaturedByCreatorId(u.getUserId(), 5);
        request.setAttribute("surveys", surveys);
        request.setAttribute("surveyCount", surveyCount);
        request.setAttribute("responseCount", responseCount);
        request.setAttribute("featuredSurveys", featured);
        request.getRequestDispatcher("/view/creator/creatorDashboard.jsp").forward(request, response);
    }
}
