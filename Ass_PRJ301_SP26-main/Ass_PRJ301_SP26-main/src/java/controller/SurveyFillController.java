package controller;

import dal.QuestionDAO;
import dal.ResponseDAO;
import dal.SurveyDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Option;
import model.Question;
import model.Response;
import model.ResponseDetail;
import model.Survey;
import model.User;

import java.io.IOException;
import java.util.List;

public class SurveyFillController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        User u = (User) session.getAttribute("user");
        if (u == null) {
            response.sendRedirect(request.getContextPath() + "/loginController");
            return;
        }
        String idStr = request.getParameter("id");
        if (idStr == null || idStr.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/surveyListController");
            return;
        }
        try {
            int surveyId = Integer.parseInt(idStr);
            SurveyDAO surveyDAO = new SurveyDAO();
            Survey s = surveyDAO.getById(surveyId);
            if (s == null) {
                response.sendRedirect(request.getContextPath() + "/surveyListController");
                return;
            }
            String from = request.getParameter("from");
            String returnTo = from != null ? from : "list";
            if (!s.isStatus()) {
                request.setAttribute("error", "Khảo sát đã đóng, không thể điền.");
                request.setAttribute("survey", s);
                request.setAttribute("returnTo", returnTo);
                request.getRequestDispatcher("/view/surveyDetail.jsp").forward(request, response);
                return;
            }
            ResponseDAO responseDAO = new ResponseDAO();
            if (responseDAO.hasUserFilledSurvey(surveyId, u.getUserId())) {
                request.setAttribute("error", "Bạn đã điền khảo sát này rồi.");
                request.setAttribute("survey", s);
                request.setAttribute("returnTo", returnTo);
                request.getRequestDispatcher("/view/surveyDetail.jsp").forward(request, response);
                return;
            }
            QuestionDAO questionDAO = new QuestionDAO();
            List<Question> questions = questionDAO.getBySurveyId(surveyId);
            if (questions.isEmpty()) {
                request.setAttribute("error", "Khảo sát chưa có câu hỏi.");
                request.setAttribute("survey", s);
                request.setAttribute("returnTo", returnTo);
                request.getRequestDispatcher("/view/surveyDetail.jsp").forward(request, response);
                return;
            }
            request.setAttribute("survey", s);
            request.setAttribute("questions", questions);
            request.getRequestDispatcher("/view/surveyFill.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/surveyListController");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        User u = (User) session.getAttribute("user");
        if (u == null) {
            response.sendRedirect(request.getContextPath() + "/loginController");
            return;
        }
        String surveyIdStr = request.getParameter("surveyId");
        if (surveyIdStr == null || surveyIdStr.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/surveyListController");
            return;
        }
        try {
            int surveyId = Integer.parseInt(surveyIdStr);
            SurveyDAO surveyDAO = new SurveyDAO();
            Survey s = surveyDAO.getById(surveyId);
            if (s == null || !s.isStatus()) {
                response.sendRedirect(request.getContextPath() + "/surveyListController");
                return;
            }
            ResponseDAO responseDAO = new ResponseDAO();
            if (responseDAO.hasUserFilledSurvey(surveyId, u.getUserId())) {
                response.sendRedirect(request.getContextPath() + "/surveyDetailController?id=" + surveyId);
                return;
            }
            Response resp = new Response();
            resp.setSurveyId(surveyId);
            resp.setUserId(u.getUserId());
            int responseId = responseDAO.insertResponse(resp);
            if (responseId <= 0) {
                request.setAttribute("error", "Lỗi lưu phản hồi.");
                request.setAttribute("survey", s);
                request.setAttribute("questions", new QuestionDAO().getBySurveyId(surveyId));
                request.getRequestDispatcher("/view/surveyFill.jsp").forward(request, response);
                return;
            }
            QuestionDAO questionDAO = new QuestionDAO();
            List<Question> questions = questionDAO.getBySurveyId(surveyId);
            for (Question q : questions) {
                if (q.getQuestionType() == 1 || q.getQuestionType() == 2) {
                    String[] optionIds = request.getParameterValues("q_" + q.getQuestionId());
                    if (optionIds != null) {
                        for (String optIdStr : optionIds) {
                            try {
                                int optId = Integer.parseInt(optIdStr);
                                ResponseDetail rd = new ResponseDetail();
                                rd.setResponseId(responseId);
                                rd.setQuestionId(q.getQuestionId());
                                rd.setOptionId(optId);
                                responseDAO.insertResponseDetail(rd);
                            } catch (NumberFormatException ignored) {}
                        }
                    }
                } else {
                    String answerText = request.getParameter("q_" + q.getQuestionId());
                    if (answerText != null) {
                        ResponseDetail rd = new ResponseDetail();
                        rd.setResponseId(responseId);
                        rd.setQuestionId(q.getQuestionId());
                        rd.setAnswerText(answerText.trim());
                        responseDAO.insertResponseDetail(rd);
                    }
                }
            }
            response.sendRedirect(request.getContextPath() + "/userResponseHistoryController?success=1");
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/surveyListController");
        }
    }
}
