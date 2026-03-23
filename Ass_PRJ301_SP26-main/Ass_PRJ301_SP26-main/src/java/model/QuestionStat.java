package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Thống kê cho 1 câu hỏi trong khảo sát.
 * - type 1,2: optionStats chứa số người chọn mỗi đáp án
 * - type 3: textAnswers chứa danh sách câu trả lời tự luận
 */
public class QuestionStat {
    private int questionId;
    private String questionContent;
    private int questionType;
    private int totalResponses; // tổng số phiên trả lời của survey
    private List<OptionStat> optionStats = new ArrayList<>();
    private List<String> textAnswers = new ArrayList<>();

    public int getQuestionId() {
        return questionId;
    }

    public void setQuestionId(int questionId) {
        this.questionId = questionId;
    }

    public String getQuestionContent() {
        return questionContent;
    }

    public void setQuestionContent(String questionContent) {
        this.questionContent = questionContent;
    }

    public int getQuestionType() {
        return questionType;
    }

    public void setQuestionType(int questionType) {
        this.questionType = questionType;
    }

    public int getTotalResponses() {
        return totalResponses;
    }

    public void setTotalResponses(int totalResponses) {
        this.totalResponses = totalResponses;
    }

    public List<OptionStat> getOptionStats() {
        return optionStats;
    }

    public void setOptionStats(List<OptionStat> optionStats) {
        this.optionStats = optionStats;
    }

    public List<String> getTextAnswers() {
        return textAnswers;
    }

    public void setTextAnswers(List<String> textAnswers) {
        this.textAnswers = textAnswers;
    }

    public static class OptionStat {
        private String optionText;
        private int count;
        private double percent;

        public OptionStat(String optionText, int count, double percent) {
            this.optionText = optionText;
            this.count = count;
            this.percent = percent;
        }

        public String getOptionText() {
            return optionText;
        }

        public int getCount() {
            return count;
        }

        public double getPercent() {
            return percent;
        }
    }
}
