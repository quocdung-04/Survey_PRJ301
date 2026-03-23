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
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import model.QuestionStat;

public class creatorSurveyController extends HttpServlet {

    private static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        User u = (User) session.getAttribute("user");
        if (u == null || (u.getRoleId() != 2 && u.getRoleId() != 3)) {
            response.sendRedirect(request.getContextPath() + "/loginController");
            return;
        }
        String action = request.getParameter("action");
        SurveyDAO dao = new SurveyDAO();

        if ("stats".equals(action)) {
            String idStr = request.getParameter("id");
            if (idStr != null) {
                try {
                    int id = Integer.parseInt(idStr);
                    Survey s = dao.getById(id);
                    boolean canView = s != null && (s.getCreatorId() == u.getUserId() || u.getRoleId() == 3);
                    if (canView) {
                        ResponseDAO responseDAO = new ResponseDAO();
                        int totalResponses = responseDAO.countBySurveyId(id);
                        List<QuestionStat> questionStats = responseDAO.getQuestionStatsBySurveyId(id);
                        request.setAttribute("survey", s);
                        request.setAttribute("totalResponses", totalResponses);
                        request.setAttribute("questionStats", questionStats);
                        request.getRequestDispatcher("/view/creator/creatorSurveyStats.jsp").forward(request, response);
                        return;
                    }
                } catch (NumberFormatException ignored) {}
            }
            response.sendRedirect(request.getContextPath() + "/creatorDashboardController");
            return;
        }
        if ("view".equals(action)) {
            String idStr = request.getParameter("id");
            if (idStr != null) {
                try {
                    int id = Integer.parseInt(idStr);
                    Survey s = dao.getById(id);
                    if (s != null && (s.getCreatorId() == u.getUserId() || u.getRoleId() == 3)) {
                        request.setAttribute("survey", s);
                        request.setAttribute("returnTo", "dashboard");
                        request.getRequestDispatcher("/view/surveyDetail.jsp").forward(request, response);
                        return;
                    }
                } catch (NumberFormatException ignored) {}
            }
            response.sendRedirect(request.getContextPath() + "/creatorDashboardController");
            return;
        }
        if ("edit".equals(action)) {
            String idStr = request.getParameter("id");
            if (idStr != null) {
                int id = Integer.parseInt(idStr);
                Survey s = dao.getById(id);
                if (s != null && s.getCreatorId() == u.getUserId() && s.getApprovalStatus() == 0) {
                    request.setAttribute("survey", s);
                    request.setAttribute("startDate", s.getStartDate() != null ? sdf.format(s.getStartDate()) : "");
                    request.setAttribute("endDate", s.getEndDate() != null ? sdf.format(s.getEndDate()) : "");
                }
            }
            request.getRequestDispatcher("/view/creator/creatorSurveyForm.jsp").forward(request, response);
            return;
        }
        if ("delete".equals(action)) {
            String idStr = request.getParameter("id");
            if (idStr != null) {
                int id = Integer.parseInt(idStr);
                Survey s = dao.getById(id);
                if (s != null && s.getCreatorId() == u.getUserId() && s.getApprovalStatus() == 0) {
                    dao.delete(id);
                }
            }
            response.sendRedirect(request.getContextPath() + "/creatorSurveyController?action=list");
            return;
        }
        if ("list".equals(action)) {
            java.util.List<Survey> list = u.getRoleId() == 3 ? dao.getAllSurveys() : dao.getByCreatorId(u.getUserId());
            request.setAttribute("surveys", list);
            request.getRequestDispatcher("/view/creator/creatorSurveyList.jsp").forward(request, response);
            return;
        }
        request.getRequestDispatcher("/view/creator/creatorSurveyForm.jsp").forward(request, response);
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
        String title = request.getParameter("title");
        String description = request.getParameter("description");
        String isPublicStr = request.getParameter("isPublic");
        String startDateStr = request.getParameter("startDate");
        String endDateStr = request.getParameter("endDate");
        String statusStr = request.getParameter("status");

        StringBuilder err = new StringBuilder();
        if (title == null || title.trim().isEmpty()) {
            err.append("Tiêu đề không được trống. ");
        }
        Timestamp startTs = parseTimestamp(startDateStr);
        Timestamp endTs = parseTimestamp(endDateStr);
        LocalDateTime now = LocalDateTime.now();
        Date todayStart = Date.from(now.toLocalDate().atStartOfDay(ZoneId.systemDefault()).toInstant());
        if (startTs != null && startTs.before(todayStart)) {
            err.append("Ngày bắt đầu phải từ hôm nay trở đi. ");
        }
        if (startTs != null && endTs != null && !endTs.after(startTs)) {
            err.append("Ngày kết thúc phải sau ngày bắt đầu. ");
        }
        if (err.length() > 0) {
            String surveyIdStr = request.getParameter("surveyId");
            forwardFormWithError(request, response, title, description, isPublicStr, statusStr, startDateStr, endDateStr, surveyIdStr, err.toString().trim());
            return;
        }

        Survey s = new Survey();
        s.setTitle(title.trim());
        s.setDescription(description != null ? description.trim() : "");
        s.setCreatorId(u.getUserId());
        s.setPublic("1".equals(isPublicStr));
        s.setStatus(!"0".equals(statusStr));
        s.setStartDate(parseTimestamp(startDateStr));
        s.setEndDate(parseTimestamp(endDateStr));
        s.setApprovalStatus(u.getRoleId() == 3 ? 1 : 0);
        SurveyDAO dao = new SurveyDAO();

        if ("edit".equals(action)) {
            String idStr = request.getParameter("surveyId");
            if (idStr != null && !idStr.isEmpty()) {
                int id = Integer.parseInt(idStr);
                Survey exist = dao.getById(id);
                if (exist != null && exist.getCreatorId() == u.getUserId() && exist.getApprovalStatus() == 0) {
                    s.setSurveyId(id);
                    if (dao.update(s)) {
                        response.sendRedirect(request.getContextPath() + "/creatorSurveyController?action=list");
                        return;
                    }
                }
            }
            request.setAttribute("error", "Lỗi cập nhật.");
            request.setAttribute("survey", s);
            request.getRequestDispatcher("/view/creator/creatorSurveyForm.jsp").forward(request, response);
            return;
        }

        String shortLink = dao.generateShortLink();
        while (dao.shortLinkExists(shortLink)) {
            shortLink = dao.generateShortLink();
        }
        s.setShortLink(shortLink);

        if (dao.insert(s)) {
            response.sendRedirect(request.getContextPath() + "/creatorSurveyController?action=list");
        } else {
            request.setAttribute("error", "Lỗi thêm khảo sát.");
            request.setAttribute("survey", s);
            request.getRequestDispatcher("/view/creator/creatorSurveyForm.jsp").forward(request, response);
        }
    }

    private void forwardFormWithError(HttpServletRequest request, HttpServletResponse response,
            String title, String desc, String isPublic, String status, String startDate, String endDate, String surveyIdStr, String error) throws ServletException, IOException {
        request.setAttribute("error", error);
        request.setAttribute("title", title != null ? title : "");
        request.setAttribute("description", desc != null ? desc : "");
        request.setAttribute("startDate", startDate != null ? startDate : "");
        request.setAttribute("endDate", endDate != null ? endDate : "");
        request.setAttribute("isPublic", "1".equals(isPublic));
        request.setAttribute("status", !"0".equals(status));
        if (surveyIdStr != null && !surveyIdStr.isEmpty()) {
            try {
                Survey partial = new Survey();
                partial.setSurveyId(Integer.parseInt(surveyIdStr));
                partial.setTitle(title != null ? title : "");
                partial.setDescription(desc != null ? desc : "");
                partial.setPublic("1".equals(isPublic));
                partial.setStatus(!"0".equals(status));
                request.setAttribute("survey", partial);
            } catch (NumberFormatException ignored) {}
        }
        request.getRequestDispatcher("/view/creator/creatorSurveyForm.jsp").forward(request, response);
    }

    private Timestamp parseTimestamp(String str) {
        if (str == null || str.trim().isEmpty()) return null;
        try {
            return new Timestamp(sdf.parse(str).getTime());
        } catch (Exception e) {
            return null;
        }
    }
}
