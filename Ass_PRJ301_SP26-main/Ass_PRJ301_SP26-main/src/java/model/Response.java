package model;

import java.sql.Timestamp;

/**
 * 1 phiên trả lời = 1 lần người dùng nhấn Gửi khảo sát
 */
public class Response {
    private int responseId;
    private int surveyId;
    private Integer userId;
    private Timestamp submittedAt;
    private String surveyTitle; // dùng khi join Survey để hiển thị lịch sử

    public Response() {
    }

    public int getResponseId() {
        return responseId;
    }

    public void setResponseId(int responseId) {
        this.responseId = responseId;
    }

    public int getSurveyId() {
        return surveyId;
    }

    public void setSurveyId(int surveyId) {
        this.surveyId = surveyId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Timestamp getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(Timestamp submittedAt) {
        this.submittedAt = submittedAt;
    }

    public String getSurveyTitle() {
        return surveyTitle;
    }

    public void setSurveyTitle(String surveyTitle) {
        this.surveyTitle = surveyTitle;
    }
}
