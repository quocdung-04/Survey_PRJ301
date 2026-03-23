package controler.creator;

import dal.QuestionDAO;
import dal.SurveyDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Option;
import model.Question;
import model.Survey;
import model.User;

import java.io.IOException;
import java.util.List;

public class creatorQuestionController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        User u = (User) session.getAttribute("user");
        if (u == null || (u.getRoleId() != 2 && u.getRoleId() != 3)) {
            response.sendRedirect(request.getContextPath() + "/loginController");
            return;
        }
        String action = request.getParameter("action");
        SurveyDAO surveyDAO = new SurveyDAO();
        QuestionDAO questionDAO = new QuestionDAO();

        if ("add".equals(action)) {
            String surveyIdStr = request.getParameter("surveyId");
            if (surveyIdStr != null) {
                try {
                    int surveyId = Integer.parseInt(surveyIdStr);
                    Survey s = surveyDAO.getById(surveyId);
                    if (s != null && s.getCreatorId() == u.getUserId() && (s.getApprovalStatus() == 0 || u.getRoleId() == 3)) {
                        request.setAttribute("survey", s);
                        List<Question> questions = questionDAO.getBySurveyId(surveyId);
                        request.setAttribute("questions", questions);
                        String editId = request.getParameter("editQuestionId");
                        if (editId != null && !editId.isEmpty()) {
                            try {
                                Question editQ = questionDAO.getById(Integer.parseInt(editId));
                                if (editQ != null && editQ.getSurveyId() == surveyId) {
                                    request.setAttribute("editQuestion", editQ);
                                }
                            } catch (NumberFormatException ignored) {}
                        }
                        request.getRequestDispatcher("/view/creator/creatorQuestionManage.jsp").forward(request, response);
                        return;
                    }
                } catch (NumberFormatException ignored) {}
            }
            response.sendRedirect(request.getContextPath() + "/creatorQuestionController?action=select");
            return;
        }

        if ("delete".equals(action)) {
            String surveyIdStr = request.getParameter("surveyId");
            String questionIdStr = request.getParameter("questionId");
            if (surveyIdStr != null && questionIdStr != null) {
                try {
                    int surveyId = Integer.parseInt(surveyIdStr);
                    int questionId = Integer.parseInt(questionIdStr);
                    Survey s = surveyDAO.getById(surveyId);
                    if (s != null && s.getCreatorId() == u.getUserId() && (s.getApprovalStatus() == 0 || u.getRoleId() == 3)) {
                        questionDAO.delete(questionId, surveyId);
                    }
                    response.sendRedirect(request.getContextPath() + "/creatorQuestionController?action=add&surveyId=" + surveyId);
                    return;
                } catch (NumberFormatException ignored) {}
            }
            response.sendRedirect(request.getContextPath() + "/creatorQuestionController?action=select");
            return;
        }

        List<Survey> surveys = u.getRoleId() == 2
                ? surveyDAO.getByCreatorIdWithApproval(u.getUserId(), 0)
                : surveyDAO.getByCreatorId(u.getUserId());
        request.setAttribute("surveys", surveys);
        request.getRequestDispatcher("/view/creator/creatorQuestionSelectSurvey.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        User u = (User) session.getAttribute("user");
        if (u == null || (u.getRoleId() != 2 && u.getRoleId() != 3)) {
            response.sendRedirect(request.getContextPath() + "/loginController");
            return;
        }
        String action = request.getParameter("action");
        String surveyIdStr = request.getParameter("surveyId");
        if (surveyIdStr == null || surveyIdStr.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/creatorQuestionController?action=select");
            return;
        }
        SurveyDAO surveyDAO = new SurveyDAO();
        Survey s = surveyDAO.getById(Integer.parseInt(surveyIdStr));
        if (s == null || s.getCreatorId() != u.getUserId() || (s.getApprovalStatus() != 0 && u.getRoleId() == 2)) {
            response.sendRedirect(request.getContextPath() + "/creatorQuestionController?action=select");
            return;
        }

        String updateQuestionId = request.getParameter("questionId");
        String content = request.getParameter("content");
        String typeStr = request.getParameter("questionType");
        String requiredStr = request.getParameter("required");
        String[] optionTexts = request.getParameterValues("optionText");

        content = content != null ? content.trim() : "";
        if (content.isEmpty()) {
            request.setAttribute("error", "Nội dung câu hỏi không được trống.");
            forwardManagePage(request, response, s, null);
            return;
        }
        if (content.length() > 500) {
            request.setAttribute("error", "Nội dung câu hỏi không được quá 500 ký tự.");
            forwardManagePage(request, response, s, updateQuestionId);
            return;
        }

        int questionType = 1;
        try {
            questionType = Integer.parseInt(typeStr != null ? typeStr : "1");
        } catch (NumberFormatException e) {
            questionType = 1;
        }
        if (questionType < 1 || questionType > 3) questionType = 1;

        if ((questionType == 1 || questionType == 2) && (optionTexts == null || optionTexts.length == 0)) {
            request.setAttribute("error", "Câu hỏi trắc nghiệm cần ít nhất 1 đáp án.");
            forwardManagePage(request, response, s, updateQuestionId);
            return;
        }
        int validOptionCount = 0;
        if (optionTexts != null) {
            for (String o : optionTexts) {
                if (o != null && !o.trim().isEmpty()) validOptionCount++;
            }
        }
        if ((questionType == 1 || questionType == 2) && validOptionCount == 0) {
            request.setAttribute("error", "Câu hỏi trắc nghiệm cần ít nhất 1 đáp án.");
            forwardManagePage(request, response, s, updateQuestionId);
            return;
        }
        if (optionTexts != null) {
            for (String o : optionTexts) {
                if (o != null && o.trim().length() > 200) {
                    request.setAttribute("error", "Mỗi đáp án không được quá 200 ký tự.");
                    forwardManagePage(request, response, s, updateQuestionId);
                    return;
                }
            }
        }

        QuestionDAO questionDAO = new QuestionDAO();

        if (updateQuestionId != null && !updateQuestionId.isEmpty()) {
            try {
                int qid = Integer.parseInt(updateQuestionId);
                Question existing = questionDAO.getById(qid);
                if (existing != null && existing.getSurveyId() == s.getSurveyId()) {
                    existing.setContent(content);
                    existing.setQuestionType(questionType);
                    existing.setRequired("1".equals(requiredStr));
                    if (questionDAO.update(existing)) {
                        questionDAO.deleteResponseDetailsByQuestionId(qid);
                        questionDAO.deleteOptionsByQuestionId(qid);
                        if ((questionType == 1 || questionType == 2) && optionTexts != null) {
                            int order = 0;
                            for (String opt : optionTexts) {
                                if (opt != null && !opt.trim().isEmpty()) {
                                    Option o = new Option();
                                    o.setQuestionId(qid);
                                    o.setOptionText(opt.trim());
                                    o.setDisplayOrder(order++);
                                    questionDAO.insertOption(o);
                                }
                            }
                        }
                    }
                    response.sendRedirect(request.getContextPath() + "/creatorQuestionController?action=add&surveyId=" + s.getSurveyId());
                    return;
                }
            } catch (NumberFormatException ignored) {}
        }

        Question q = new Question();
        q.setSurveyId(s.getSurveyId());
        q.setContent(content);
        q.setQuestionType(questionType);
        q.setRequired("1".equals(requiredStr));
        q.setDisplayOrder(questionDAO.getMaxDisplayOrder(s.getSurveyId()) + 1);

        int questionId = questionDAO.insert(q);
        if (questionId > 0 && (questionType == 1 || questionType == 2) && optionTexts != null) {
            int order = 0;
            for (String opt : optionTexts) {
                if (opt != null && !opt.trim().isEmpty()) {
                    Option o = new Option();
                    o.setQuestionId(questionId);
                    o.setOptionText(opt.trim());
                    o.setDisplayOrder(order++);
                    questionDAO.insertOption(o);
                }
            }
        }

        response.sendRedirect(request.getContextPath() + "/creatorQuestionController?action=add&surveyId=" + s.getSurveyId());
    }

    private void forwardManagePage(HttpServletRequest request, HttpServletResponse response, Survey s, String editQuestionId) throws ServletException, IOException {
        request.setAttribute("survey", s);
        request.setAttribute("questions", new QuestionDAO().getBySurveyId(s.getSurveyId()));
        if (editQuestionId != null && !editQuestionId.isEmpty()) {
            try {
                Question eq = new QuestionDAO().getById(Integer.parseInt(editQuestionId));
                if (eq != null && eq.getSurveyId() == s.getSurveyId()) {
                    request.setAttribute("editQuestion", eq);
                }
            } catch (NumberFormatException ignored) {}
        }
        request.getRequestDispatcher("/view/creator/creatorQuestionManage.jsp").forward(request, response);
    }
}
