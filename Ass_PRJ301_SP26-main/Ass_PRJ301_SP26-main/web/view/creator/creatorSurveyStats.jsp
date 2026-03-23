<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Thống kê - ${requestScope.survey.title}</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <style>
        .creator-sidebar .nav-link:hover { background: rgba(255,255,255,0.1); border-radius: 4px; }
        .main-content { min-height: calc(100vh - 60px); }
        .stat-box { border: 1px solid #dee2e6; border-radius: 6px; padding: 1rem; margin-bottom: 1rem; background: #fff; }
        .stat-box .q-title { font-weight: 600; color: #333; margin-bottom: 0.5rem; }
        .stat-item { padding: 0.25rem 0; border-bottom: 1px dotted #eee; }
        .stat-item:last-child { border-bottom: none; }
    </style>
</head>
<body class="d-flex flex-column min-vh-100">
    <div class="d-flex flex-grow-1" style="min-height: 0;">
        <jsp:include page="creatorSidebar.jsp">
            <jsp:param name="active" value="surveys"/>
        </jsp:include>
        <main class="flex-grow-1 main-content p-4 bg-light">
            <div class="d-flex justify-content-between align-items-center mb-4">
                <div>
                    <h4>Thống kê khảo sát</h4>
                    <p class="text-muted mb-0">${requestScope.survey.title}</p>
                </div>
                <a href="${pageContext.request.contextPath}/creatorSurveyController?action=list" class="btn btn-outline-secondary btn-sm">Quay lại danh sách</a>
            </div>

            <div class="card shadow-sm mb-4">
                <div class="card-body">
                    <h5 class="card-title mb-3">Tổng quan</h5>
                    <p class="mb-0"><strong>Số lượt người tham gia điền khảo sát:</strong> ${requestScope.totalResponses} người</p>
                    <c:if test="${requestScope.totalResponses == 0}">
                        <p class="text-muted small mt-2 mb-0">Chưa có ai tham gia điền khảo sát. Chia sẻ link để thu thập phản hồi.</p>
                    </c:if>
                </div>
            </div>

            <h5 class="mb-3">Chi tiết từng câu hỏi</h5>
            <c:forEach var="qs" items="${requestScope.questionStats}" varStatus="st">
                <div class="stat-box">
                    <div class="q-title">Câu ${st.index + 1}: ${qs.questionContent}</div>
                    <small class="text-muted">
                        <c:choose>
                            <c:when test="${qs.questionType == 1}">(Trắc nghiệm 1 đáp án)</c:when>
                            <c:when test="${qs.questionType == 2}">(Trắc nghiệm nhiều đáp án)</c:when>
                            <c:otherwise>(Tự luận ngắn)</c:otherwise>
                        </c:choose>
                    </small>

                    <c:choose>
                        <c:when test="${qs.questionType == 1 || qs.questionType == 2}">
                            <c:if test="${empty qs.optionStats}">
                                <p class="text-muted small mb-0 mt-2">Chưa có câu trả lời.</p>
                            </c:if>
                            <c:forEach var="opt" items="${qs.optionStats}">
                                <div class="stat-item">
                                    <strong>${opt.optionText}:</strong>
                                    <fmt:formatNumber value="${opt.percent}" maxFractionDigits="1"/>% người chọn (${opt.count} người)
                                </div>
                            </c:forEach>
                        </c:when>
                        <c:otherwise>
                            <c:if test="${empty qs.textAnswers}">
                                <p class="text-muted small mb-0 mt-2">Chưa có câu trả lời.</p>
                            </c:if>
                            <c:if test="${!empty qs.textAnswers}">
                                <p class="mb-1 mt-2"><strong>Tổng số câu trả lời:</strong> ${qs.textAnswers.size()} người</p>
                                <ul class="list-unstyled mb-0 small">
                                    <c:forEach var="ans" items="${qs.textAnswers}" varStatus="ansSt">
                                        <li>${ansSt.index + 1}. ${ans}</li>
                                    </c:forEach>
                                </ul>
                            </c:if>
                        </c:otherwise>
                    </c:choose>
                </div>
            </c:forEach>

            <c:if test="${empty requestScope.questionStats}">
                <p class="text-muted">Khảo sát này chưa có câu hỏi.</p>
            </c:if>
        </main>
    </div>
    <jsp:include page="../common/footer.jsp"/>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
