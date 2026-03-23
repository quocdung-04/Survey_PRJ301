package dal;

import model.Option;
import model.Question;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class QuestionDAO extends DBcontext {

    public List<Question> getBySurveyId(int surveyId) {
        List<Question> list = new ArrayList<>();
        if (connection == null) return list;
        try {
            String sql = "SELECT * FROM Question WHERE survey_id = ? ORDER BY display_order, question_id";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, surveyId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Question q = mapQuestion(rs);
                q.setOptions(getOptionsByQuestionId(q.getQuestionId()));
                list.add(q);
            }
        } catch (Exception ex) {
            Logger.getLogger(QuestionDAO.class.getName()).log(Level.SEVERE, ex.getMessage(), ex);
        }
        return list;
    }

    private List<Option> getOptionsByQuestionId(int questionId) {
        List<Option> list = new ArrayList<>();
        try {
            String sql = "SELECT * FROM [Option] WHERE question_id = ? ORDER BY display_order";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, questionId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Option o = new Option();
                o.setOptionId(rs.getInt("option_id"));
                o.setQuestionId(rs.getInt("question_id"));
                o.setOptionText(rs.getString("option_text"));
                o.setDisplayOrder(rs.getInt("display_order"));
                list.add(o);
            }
        } catch (Exception ex) {
            Logger.getLogger(QuestionDAO.class.getName()).log(Level.SEVERE, ex.getMessage(), ex);
        }
        return list;
    }

    public int insert(Question q) {
        if (connection == null) return -1;
        try {
            String sql = "INSERT INTO Question (survey_id, content, question_type, display_order, is_required) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, q.getSurveyId());
            ps.setString(2, q.getContent());
            ps.setInt(3, q.getQuestionType());
            ps.setInt(4, q.getDisplayOrder());
            ps.setBoolean(5, q.isRequired());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        } catch (Exception ex) {
            Logger.getLogger(QuestionDAO.class.getName()).log(Level.SEVERE, ex.getMessage(), ex);
        }
        return -1;
    }

    public boolean insertOption(Option o) {
        if (connection == null) return false;
        try {
            String sql = "INSERT INTO [Option] (question_id, option_text, display_order) VALUES (?, ?, ?)";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, o.getQuestionId());
            ps.setString(2, o.getOptionText());
            ps.setInt(3, o.getDisplayOrder());
            return ps.executeUpdate() > 0;
        } catch (Exception ex) {
            Logger.getLogger(QuestionDAO.class.getName()).log(Level.SEVERE, ex.getMessage(), ex);
        }
        return false;
    }

    private Question mapQuestion(ResultSet rs) throws java.sql.SQLException {
        Question q = new Question();
        q.setQuestionId(rs.getInt("question_id"));
        q.setSurveyId(rs.getInt("survey_id"));
        q.setContent(rs.getString("content"));
        q.setQuestionType(rs.getInt("question_type"));
        q.setDisplayOrder(rs.getInt("display_order"));
        q.setRequired(rs.getBoolean("is_required"));
        return q;
    }

    public int getMaxDisplayOrder(int surveyId) {
        if (connection == null) return 0;
        try {
            String sql = "SELECT ISNULL(MAX(display_order), 0) FROM Question WHERE survey_id = ?";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, surveyId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (Exception ex) {
            Logger.getLogger(QuestionDAO.class.getName()).log(Level.SEVERE, ex.getMessage(), ex);
        }
        return 0;
    }

    public Question getById(int questionId) {
        if (connection == null) return null;
        try {
            String sql = "SELECT * FROM Question WHERE question_id = ?";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, questionId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Question q = mapQuestion(rs);
                q.setOptions(getOptionsByQuestionId(q.getQuestionId()));
                return q;
            }
        } catch (Exception ex) {
            Logger.getLogger(QuestionDAO.class.getName()).log(Level.SEVERE, ex.getMessage(), ex);
        }
        return null;
    }

    public boolean update(Question q) {
        if (connection == null) return false;
        try {
            String sql = "UPDATE Question SET content=?, question_type=?, is_required=?, display_order=? WHERE question_id=? AND survey_id=?";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, q.getContent());
            ps.setInt(2, q.getQuestionType());
            ps.setBoolean(3, q.isRequired());
            ps.setInt(4, q.getDisplayOrder());
            ps.setInt(5, q.getQuestionId());
            ps.setInt(6, q.getSurveyId());
            return ps.executeUpdate() > 0;
        } catch (Exception ex) {
            Logger.getLogger(QuestionDAO.class.getName()).log(Level.SEVERE, ex.getMessage(), ex);
        }
        return false;
    }

    public boolean deleteOption(int optionId) {
        if (connection == null) return false;
        try {
            String sql = "DELETE FROM [Option] WHERE option_id = ?";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, optionId);
            return ps.executeUpdate() > 0;
        } catch (Exception ex) {
            Logger.getLogger(QuestionDAO.class.getName()).log(Level.SEVERE, ex.getMessage(), ex);
        }
        return false;
    }

    public boolean deleteOptionsByQuestionId(int questionId) {
        if (connection == null) return false;
        try {
            String sql = "DELETE FROM [Option] WHERE question_id = ?";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, questionId);
            ps.executeUpdate();
            return true;
        } catch (Exception ex) {
            Logger.getLogger(QuestionDAO.class.getName()).log(Level.SEVERE, ex.getMessage(), ex);
        }
        return false;
    }

    public boolean deleteResponseDetailsByQuestionId(int questionId) {
        if (connection == null) return false;
        try {
            String sql = "DELETE FROM ResponseDetail WHERE question_id = ?";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, questionId);
            ps.executeUpdate();
            return true;
        } catch (Exception ex) {
            Logger.getLogger(QuestionDAO.class.getName()).log(Level.SEVERE, ex.getMessage(), ex);
        }
        return false;
    }

    public boolean delete(int questionId, int surveyId) {
        if (connection == null) return false;
        try {
            deleteResponseDetailsByQuestionId(questionId);
            deleteOptionsByQuestionId(questionId);
            String sql = "DELETE FROM Question WHERE question_id = ? AND survey_id = ?";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, questionId);
            ps.setInt(2, surveyId);
            return ps.executeUpdate() > 0;
        } catch (Exception ex) {
            Logger.getLogger(QuestionDAO.class.getName()).log(Level.SEVERE, ex.getMessage(), ex);
        }
        return false;
    }
}
