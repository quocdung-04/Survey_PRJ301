package dal;

import model.QuestionStat;
import model.Response;
import model.ResponseDetail;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ResponseDAO extends DBcontext {

    /**
     * Đếm tổng số lượt tham gia điền khảo sát của các survey do creator tạo.
     */
    public int countResponsesByCreatorId(int creatorId) {
        if (connection == null) return 0;
        try {
            String sql = "SELECT COUNT(*) FROM [Response] r INNER JOIN Survey s ON r.survey_id = s.survey_id WHERE s.creator_id = ?";
            var ps = connection.prepareStatement(sql);
            ps.setInt(1, creatorId);
            var rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (Exception ex) {
            Logger.getLogger(ResponseDAO.class.getName()).log(Level.SEVERE, ex.getMessage(), ex);
        }
        return 0;
    }

    /**
     * Đếm số lượt phản hồi của một survey.
     */
    public int countAll() {
        if (connection == null) return 0;
        try {
            var ps = connection.prepareStatement("SELECT COUNT(*) FROM [Response]");
            var rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        } catch (Exception ex) {
            Logger.getLogger(ResponseDAO.class.getName()).log(Level.SEVERE, ex.getMessage(), ex);
        }
        return 0;
    }

    public int countBySurveyId(int surveyId) {
        if (connection == null) return 0;
        try {
            String sql = "SELECT COUNT(*) FROM [Response] WHERE survey_id = ?";
            var ps = connection.prepareStatement(sql);
            ps.setInt(1, surveyId);
            var rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (Exception ex) {
            Logger.getLogger(ResponseDAO.class.getName()).log(Level.SEVERE, ex.getMessage(), ex);
        }
        return 0;
    }

    /**
     * Lấy thống kê chi tiết từng câu hỏi của survey.
     * Trắc nghiệm: số người chọn mỗi đáp án + phần trăm.
     * Tự luận: danh sách câu trả lời.
     */
    public List<QuestionStat> getQuestionStatsBySurveyId(int surveyId) {
        List<QuestionStat> result = new ArrayList<>();
        if (connection == null) return result;
        int totalResponses = countBySurveyId(surveyId);

        List<QuestionStat> questions = getQuestionListForSurvey(surveyId);
        for (QuestionStat qs : questions) {
            qs.setTotalResponses(totalResponses);
            if (qs.getQuestionType() == 1 || qs.getQuestionType() == 2) {
                List<QuestionStat.OptionStat> optionStats = getOptionStats(surveyId, qs.getQuestionId(), totalResponses);
                qs.setOptionStats(optionStats);
            } else {
                List<String> textAnswers = getTextAnswers(surveyId, qs.getQuestionId());
                qs.setTextAnswers(textAnswers);
            }
            result.add(qs);
        }
        return result;
    }

    private List<QuestionStat> getQuestionListForSurvey(int surveyId) {
        List<QuestionStat> list = new ArrayList<>();
        try {
            String sql = "SELECT question_id, content, question_type FROM Question WHERE survey_id = ? ORDER BY display_order, question_id";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, surveyId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                QuestionStat qs = new QuestionStat();
                qs.setQuestionId(rs.getInt("question_id"));
                qs.setQuestionContent(rs.getString("content"));
                qs.setQuestionType(rs.getInt("question_type"));
                list.add(qs);
            }
        } catch (Exception ex) {
            Logger.getLogger(ResponseDAO.class.getName()).log(Level.SEVERE, ex.getMessage(), ex);
        }
        return list;
    }

    private List<QuestionStat.OptionStat> getOptionStats(int surveyId, int questionId, int totalResponses) {
        List<QuestionStat.OptionStat> list = new ArrayList<>();
        try {
            String sql = "SELECT o.option_text, COUNT(rd.detail_id) as cnt "
                    + "FROM ResponseDetail rd "
                    + "INNER JOIN [Option] o ON rd.option_id = o.option_id "
                    + "INNER JOIN [Response] r ON rd.response_id = r.response_id "
                    + "WHERE r.survey_id = ? AND rd.question_id = ? AND rd.option_id IS NOT NULL "
                    + "GROUP BY o.option_id, o.option_text, o.display_order ORDER BY o.display_order";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, surveyId);
            ps.setInt(2, questionId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int count = rs.getInt("cnt");
                double percent = totalResponses > 0 ? (count * 100.0 / totalResponses) : 0;
                list.add(new QuestionStat.OptionStat(rs.getString("option_text"), count, percent));
            }
        } catch (Exception ex) {
            Logger.getLogger(ResponseDAO.class.getName()).log(Level.SEVERE, ex.getMessage(), ex);
        }
        return list;
    }

    private List<String> getTextAnswers(int surveyId, int questionId) {
        List<String> list = new ArrayList<>();
        try {
            String sql = "SELECT rd.answer_text FROM ResponseDetail rd "
                    + "INNER JOIN [Response] r ON rd.response_id = r.response_id "
                    + "WHERE r.survey_id = ? AND rd.question_id = ? AND rd.answer_text IS NOT NULL AND rd.answer_text != ''";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, surveyId);
            ps.setInt(2, questionId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String text = rs.getString("answer_text");
                if (text != null && !text.trim().isEmpty()) {
                    list.add(text.trim());
                }
            }
        } catch (Exception ex) {
            Logger.getLogger(ResponseDAO.class.getName()).log(Level.SEVERE, ex.getMessage(), ex);
        }
        return list;
    }

    /**
     * Kiểm tra user đã điền survey chưa (1 user 1 lần/survey).
     */
    public boolean hasUserFilledSurvey(int surveyId, Integer userId) {
        if (connection == null) return false;
        try {
            String sql = "SELECT 1 FROM [Response] WHERE survey_id = ? AND user_id = ?";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, surveyId);
            ps.setObject(2, userId);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (Exception ex) {
            Logger.getLogger(ResponseDAO.class.getName()).log(Level.SEVERE, ex.getMessage(), ex);
        }
        return false;
    }

    /**
     * Thêm phiên trả lời và trả về response_id.
     */
    public int insertResponse(Response r) {
        if (connection == null) return -1;
        try {
            String sql = "INSERT INTO [Response] (survey_id, user_id, submitted_at) VALUES (?, ?, GETDATE())";
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, r.getSurveyId());
            ps.setObject(2, r.getUserId());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        } catch (Exception ex) {
            Logger.getLogger(ResponseDAO.class.getName()).log(Level.SEVERE, ex.getMessage(), ex);
        }
        return -1;
    }

    /**
     * Thêm chi tiết câu trả lời.
     */
    public boolean insertResponseDetail(ResponseDetail rd) {
        if (connection == null) return false;
        try {
            String sql = "INSERT INTO ResponseDetail (response_id, question_id, answer_text, option_id) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, rd.getResponseId());
            ps.setInt(2, rd.getQuestionId());
            ps.setString(3, rd.getAnswerText());
            ps.setObject(4, rd.getOptionId());
            return ps.executeUpdate() > 0;
        } catch (Exception ex) {
            Logger.getLogger(ResponseDAO.class.getName()).log(Level.SEVERE, ex.getMessage(), ex);
        }
        return false;
    }

    /**
     * Lấy danh sách Response của user (để hiển thị lịch sử).
     */
    public List<Response> getByUserId(int userId) {
        List<Response> list = new ArrayList<>();
        if (connection == null) return list;
        try {
            String sql = "SELECT r.*, s.title as survey_title FROM [Response] r "
                    + "INNER JOIN Survey s ON r.survey_id = s.survey_id "
                    + "WHERE r.user_id = ? ORDER BY r.submitted_at DESC";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Response resp = new Response();
                resp.setResponseId(rs.getInt("response_id"));
                resp.setSurveyId(rs.getInt("survey_id"));
                resp.setUserId(rs.getInt("user_id"));
                resp.setSubmittedAt(rs.getTimestamp("submitted_at"));
                resp.setSurveyTitle(rs.getString("survey_title"));
                list.add(resp);
            }
        } catch (Exception ex) {
            Logger.getLogger(ResponseDAO.class.getName()).log(Level.SEVERE, ex.getMessage(), ex);
        }
        return list;
    }
}
