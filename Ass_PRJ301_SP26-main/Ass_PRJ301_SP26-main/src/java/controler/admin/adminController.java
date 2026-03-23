package controler.admin;

import dal.ReportDAO;
import dal.ResponseDAO;
import dal.SurveyDAO;
import dal.UserDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.User;

import java.io.IOException;

public class adminController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        User u = (User) session.getAttribute("user");
        if (u == null || u.getRoleId() != 1) {
            response.sendRedirect(request.getContextPath() + "/loginController");
            return;
        }
        UserDAO userDAO = new UserDAO();
        SurveyDAO surveyDAO = new SurveyDAO();
        ResponseDAO responseDAO = new ResponseDAO();
        ReportDAO reportDAO = new ReportDAO();
        request.setAttribute("userCount", userDAO.countAll());
        request.setAttribute("surveyCount", surveyDAO.countAll());
        request.setAttribute("responseCount", responseDAO.countAll());
        request.setAttribute("pendingReportCount", reportDAO.countPending());
        request.setAttribute("recentUsers", userDAO.getRecentUsers(5));
        request.setAttribute("recentReports", reportDAO.getRecentReports(5));
        request.getRequestDispatcher("/view/admin/adminDashboard.jsp").forward(request, response);
    }
}
