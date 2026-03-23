<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Chọn khảo sát - Thêm câu hỏi</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <style>
        .creator-sidebar .nav-link:hover { background: rgba(255,255,255,0.1); border-radius: 4px; }
        .main-content { min-height: calc(100vh - 60px); }
    </style>
</head>
<body class="d-flex flex-column min-vh-100">
    <div class="d-flex flex-grow-1" style="min-height: 0;">
        <jsp:include page="creatorSidebar.jsp">
            <jsp:param name="active" value="questions"/>
        </jsp:include>
        <main class="flex-grow-1 main-content p-4 bg-light">
            <h4 class="mb-4">Thêm câu hỏi cho khảo sát</h4>
            <p class="text-muted mb-4">Chọn khảo sát bạn muốn thêm câu hỏi:</p>
            <c:if test="${sessionScope.user.roleId == 2}">
                <p class="text-info small mb-3">Chỉ hiển thị khảo sát chờ duyệt. Khảo sát đã duyệt hoặc bị từ chối không thể thêm/sửa câu hỏi.</p>
            </c:if>
            <div class="row g-3">
                <c:forEach var="s" items="${requestScope.surveys}">
                    <div class="col-md-6 col-lg-4">
                        <div class="card h-100">
                            <div class="card-body">
                                <h6 class="card-title">${s.title}</h6>
                                <p class="small text-muted mb-2">
                                    <span class="badge ${s.status ? 'bg-success' : 'bg-secondary'}">${s.status ? 'Đang mở' : 'Đã đóng'}</span>
                                    <fmt:formatDate value="${s.startDate}" pattern="dd/MM/yyyy"/> - <fmt:formatDate value="${s.endDate}" pattern="dd/MM/yyyy"/>
                                </p>
                                <a href="${pageContext.request.contextPath}/creatorQuestionController?action=add&surveyId=${s.surveyId}" class="btn btn-primary btn-sm">
                                    <i class="bi bi-plus-circle me-1"></i>Thêm câu hỏi
                                </a>
                            </div>
                        </div>
                    </div>
                </c:forEach>
                <c:if test="${empty requestScope.surveys}">
                    <div class="col-12">
                        <p class="text-muted">Chưa có khảo sát nào. <a href="${pageContext.request.contextPath}/creatorSurveyController?action=create">Tạo khảo sát</a> trước.</p>
                    </div>
                </c:if>
            </div>
        </main>
    </div>
    <jsp:include page="../common/footer.jsp"/>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
