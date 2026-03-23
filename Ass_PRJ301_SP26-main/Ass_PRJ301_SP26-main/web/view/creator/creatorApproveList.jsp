<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Duyệt khảo sát</title>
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
            <jsp:param name="active" value="approve"/>
        </jsp:include>
        <main class="flex-grow-1 main-content p-4 bg-light">
            <h4 class="mb-4">Khảo sát chờ duyệt</h4>
            <div class="card shadow-sm">
                <div class="card-body">
                    <div class="table-responsive">
                        <table class="table table-hover">
                            <thead>
                                <tr>
                                    <th>Tiêu đề</th>
                                    <th>Người tạo</th>
                                    <th>Ngày tạo</th>
                                    <th>Thao tác</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="s" items="${requestScope.pendingSurveys}">
                                    <tr>
                                        <td>${s.title}</td>
                                        <td>${s.creatorName}</td>
                                        <td><fmt:formatDate value="${s.createdAt}" pattern="dd/MM/yyyy HH:mm"/></td>
                                        <td>
                                            <a href="${pageContext.request.contextPath}/creatorApproveController?action=view&id=${s.surveyId}" class="btn btn-sm btn-outline-primary">Xem chi tiết</a>
                                        </td>
                                    </tr>
                                </c:forEach>
                                <c:if test="${empty requestScope.pendingSurveys}">
                                    <tr><td colspan="4" class="text-center text-muted py-4">Không có khảo sát chờ duyệt.</td></tr>
                                </c:if>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </main>
    </div>
    <jsp:include page="../common/footer.jsp"/>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
