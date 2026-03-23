package model;

/**
 * Lưu chi tiết từng câu trả lời (động).
 * answer_text: option_id (trắc nghiệm) hoặc text (tự luận)
 */
public class ResponseDetail {
    private int detailId;
    private int responseId;
    private int questionId;
    private String answerText;
    private Integer optionId;

    public ResponseDetail() {
    }

    public int getDetailId() {
        return detailId;
    }

    public void setDetailId(int detailId) {
        this.detailId = detailId;
    }

    public int getResponseId() {
        return responseId;
    }

    public void setResponseId(int responseId) {
        this.responseId = responseId;
    }

    public int getQuestionId() {
        return questionId;
    }

    public void setQuestionId(int questionId) {
        this.questionId = questionId;
    }

    public String getAnswerText() {
        return answerText;
    }

    public void setAnswerText(String answerText) {
        this.answerText = answerText;
    }

    public Integer getOptionId() {
        return optionId;
    }

    public void setOptionId(Integer optionId) {
        this.optionId = optionId;
    }
}
