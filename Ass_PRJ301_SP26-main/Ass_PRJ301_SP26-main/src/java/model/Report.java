package model;

import java.sql.Timestamp;

public class Report {
    private int reportId;
    private int surveyId;
    private int userId;
    private String reason;
    private int status; // 0=Chờ xử lý, 1=Đã duyệt, 2=Từ chối
    private Integer adminId;
    private Timestamp processedAt;
    private Timestamp createdAt;
    private String surveyTitle;
    private String reporterName;
    private boolean surveyHidden;

    public int getReportId() { return reportId; }
    public void setReportId(int reportId) { this.reportId = reportId; }
    public int getSurveyId() { return surveyId; }
    public void setSurveyId(int surveyId) { this.surveyId = surveyId; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }
    public Integer getAdminId() { return adminId; }
    public void setAdminId(Integer adminId) { this.adminId = adminId; }
    public Timestamp getProcessedAt() { return processedAt; }
    public void setProcessedAt(Timestamp processedAt) { this.processedAt = processedAt; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    public String getSurveyTitle() { return surveyTitle; }
    public void setSurveyTitle(String surveyTitle) { this.surveyTitle = surveyTitle; }
    public String getReporterName() { return reporterName; }
    public void setReporterName(String reporterName) { this.reporterName = reporterName; }
    public boolean isSurveyHidden() { return surveyHidden; }
    public void setSurveyHidden(boolean surveyHidden) { this.surveyHidden = surveyHidden; }
}
