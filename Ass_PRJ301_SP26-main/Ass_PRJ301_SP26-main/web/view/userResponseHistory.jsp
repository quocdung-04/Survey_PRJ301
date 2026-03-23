<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Lịch sử khảo sát đã điền</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="d-flex flex-column min-vh-100">
    <jsp:include page="common/header.jsp"/>
    <main class="flex-grow-1">
        <div class="container mt-4 mb-4">
            <h4 class="mb-4">Lịch sử khảo sát đã điền</h4>
            <c:if test="${requestScope.success != null}">
                <div class="alert alert-success">Bạn đã gửi khảo sát thành công!</div>
            </c:if>
            <div class="card">
                <div class="card-body">
                    <div class="table-responsive">
                        <table class="table table-hover">
                            <thead>
                                <tr>
                                    <th>Khảo sát</th>
                                    <th>Ngày điền</th>
                                    <th>Thao tác</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="r" items="${requestScope.responses}">
                                    <tr>
                                        <td>${r.surveyTitle}</td>
                                        <td><fmt:formatDate value="${r.submittedAt}" pattern="dd/MM/yyyy HH:mm"/></td>
                                        <td><a href="${pageContext.request.contextPath}/surveyDetailController?id=${r.surveyId}&from=list" class="btn btn-sm btn-outline-primary">Xem chi tiết</a></td>
                                    </tr>
                                </c:forEach>
                                <c:if test="${empty requestScope.responses}">
                                    <tr><td colspan="3" class="text-center text-muted py-4">Bạn chưa điền khảo sát nào.</td></tr>
                                </c:if>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
            <a href="${pageContext.request.contextPath}/surveyListController" class="btn btn-outline-primary mt-2">Xem danh sách khảo sát</a>
        </div>
    </main>
    <jsp:include page="common/footer.jsp"/>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
