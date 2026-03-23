package controler.creator;

import dal.QuestionDAO;
import dal.SurveyDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Question;
import model.Survey;
import model.User;

import java.io.IOException;
import java.util.List;

public class creatorApproveController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        User u = (User) session.getAttribute("user");
        if (u == null || u.getRoleId() != 3) {
            response.sendRedirect(request.getContextPath() + "/loginController");
            return;
        }
        SurveyDAO surveyDAO = new SurveyDAO();
        String action = request.getParameter("action");

        if ("view".equals(action)) {
            String idStr = request.getParameter("id");
            if (idStr != null) {
                try {
                    int id = Integer.parseInt(idStr);
                    Survey s = surveyDAO.getById(id);
                    if (s != null && s.getApprovalStatus() == 0) {
                        QuestionDAO questionDAO = new QuestionDAO();
                        List<Question> questions = questionDAO.getBySurveyId(id);
                        request.setAttribute("survey", s);
                        request.setAttribute("questions", questions);
                        request.getRequestDispatcher("/view/creator/creatorApproveView.jsp").forward(request, response);
                        return;
                    }
                } catch (NumberFormatException ignored) {}
            }
        }

        List<Survey> pending = surveyDAO.getPendingSurveys();
        request.setAttribute("pendingSurveys", pending);
        request.getRequestDispatcher("/view/creator/creatorApproveList.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        User u = (User) session.getAttribute("user");
        if (u == null || u.getRoleId() != 3) {
            response.sendRedirect(request.getContextPath() + "/loginController");
            return;
        }
        String action = request.getParameter("action");
        String surveyIdStr = request.getParameter("surveyId");
        String reason = request.getParameter("reason");
        if (surveyIdStr == null || surveyIdStr.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/creatorApproveController");
            return;
        }
        try {
            int surveyId = Integer.parseInt(surveyIdStr);
            SurveyDAO surveyDAO = new SurveyDAO();
            Survey s = surveyDAO.getById(surveyId);
            if (s == null || s.getApprovalStatus() != 0) {
                response.sendRedirect(request.getContextPath() + "/creatorApproveController");
                return;
            }
            if ("approve".equals(action)) {
                surveyDAO.updateApprovalStatus(surveyId, 1, null);
            } else if ("reject".equals(action)) {
                surveyDAO.updateApprovalStatus(surveyId, 2, reason != null ? reason.trim() : "");
            }
        } catch (NumberFormatException ignored) {}
        response.sendRedirect(request.getContextPath() + "/creatorApproveController");
    }
}
