<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Xem chi tiết - Duyệt khảo sát</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        .creator-sidebar .nav-link:hover { background: rgba(255,255,255,0.1); border-radius: 4px; }
        .main-content { min-height: calc(100vh - 60px); }
    </style>
</head>
<body class="d-flex flex-column min-vh-100">
    <div class="d-flex flex-grow-1" style="min-height: 0;">
        <jsp:include page="creatorSidebar.jsp">
            <jsp:param name="active" value="approve"/>
        </jsp:include>
        <main class="flex-grow-1 main-content p-4 bg-light">
            <div class="d-flex justify-content-between align-items-center mb-4">
                <h4>Chi tiết khảo sát chờ duyệt</h4>
                <a href="${pageContext.request.contextPath}/creatorApproveController" class="btn btn-outline-secondary btn-sm">Quay lại</a>
            </div>
            <c:if test="${requestScope.survey != null}">
                <div class="card mb-4">
                    <div class="card-body">
                        <h5>${requestScope.survey.title}</h5>
                        <p class="text-muted">Người tạo: ${requestScope.survey.creatorName}</p>
                        <p class="card-text">${requestScope.survey.description}</p>
                        <p class="small">Bắt đầu: <fmt:formatDate value="${requestScope.survey.startDate}" pattern="dd/MM/yyyy"/> | Kết thúc: <fmt:formatDate value="${requestScope.survey.endDate}" pattern="dd/MM/yyyy"/></p>
                    </div>
                </div>
                <h5 class="mb-3">Các câu hỏi</h5>
                <c:forEach var="q" items="${requestScope.questions}" varStatus="st">
                    <div class="card mb-2">
                        <div class="card-body py-2">
                            <strong>Câu ${st.index + 1}:</strong> ${q.content}
                            <span class="badge bg-secondary ms-2">
                                <c:choose>
                                    <c:when test="${q.questionType == 1}">Trắc nghiệm 1 đáp án</c:when>
                                    <c:when test="${q.questionType == 2}">Trắc nghiệm nhiều đáp án</c:when>
                                    <c:otherwise>Tự luận</c:otherwise>
                                </c:choose>
                            </span>
                            <c:if test="${!empty q.options}">
                                <ul class="list-unstyled small mt-1 mb-0">
                                    <c:forEach var="opt" items="${q.options}"><li>- ${opt.optionText}</li></c:forEach>
                                </ul>
                            </c:if>
                        </div>
                    </div>
                </c:forEach>
                <div class="card mt-4">
                    <div class="card-body">
                        <h6>Duyệt hoặc từ chối</h6>
                        <form action="${pageContext.request.contextPath}/creatorApproveController" method="post" class="row g-2">
                            <input type="hidden" name="surveyId" value="${requestScope.survey.surveyId}">
                            <div class="col-12">
                                <label class="form-label">Lý do (bắt buộc khi từ chối)</label>
                                <textarea name="reason" class="form-control" rows="2" placeholder="Nhập lý do từ chối..."></textarea>
                            </div>
                            <div class="col-12">
                                <button type="submit" name="action" value="approve" class="btn btn-success">Duyệt</button>
                                <button type="submit" name="action" value="reject" class="btn btn-danger" onclick="return document.querySelector('[name=reason]').value.trim() || confirm('Bạn chưa nhập lý do. Vẫn từ chối?');">Từ chối</button>
                            </div>
                        </form>
                    </div>
                </div>
            </c:if>
        </main>
    </div>
    <jsp:include page="../common/footer.jsp"/>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
