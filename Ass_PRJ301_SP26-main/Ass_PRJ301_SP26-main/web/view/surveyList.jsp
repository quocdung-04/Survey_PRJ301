<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Danh sách khảo sát</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        .survey-card { transition: transform 0.2s; }
        .survey-card:hover { transform: translateY(-2px); }
    </style>
</head>
<body class="d-flex flex-column min-vh-100">
    <jsp:include page="common/header.jsp"/>
    <main class="flex-grow-1">
        <div class="container mt-4 mb-4">
            <h4 class="mb-4">Danh sách khảo sát</h4>

            <form action="${pageContext.request.contextPath}/surveyListController" method="get" class="row g-2 mb-4">
                <div class="col-md-5">
                    <input type="text" name="keyword" class="form-control" placeholder="Tìm theo tiêu đề..." value="${requestScope.keyword}">
                </div>
                <div class="col-md-4">
                    <select name="status" class="form-select">
                        <option value="all" ${requestScope.statusFilter == 'all' ? 'selected' : ''}>Tất cả trạng thái</option>
                        <option value="open" ${requestScope.statusFilter == 'open' ? 'selected' : ''}>Đang mở</option>
                        <option value="closed" ${requestScope.statusFilter == 'closed' ? 'selected' : ''}>Đã đóng</option>
                    </select>
                </div>
                <div class="col-md-3">
                    <button type="submit" class="btn btn-primary">Tìm kiếm</button>
                    <a href="${pageContext.request.contextPath}/surveyListController" class="btn btn-outline-secondary">Xóa bộ lọc</a>
                </div>
            </form>

            <div class="row row-cols-1 row-cols-md-2 row-cols-lg-3 g-4">
                <c:forEach var="s" items="${requestScope.surveys}">
                    <div class="col">
                        <div class="card survey-card h-100">
                            <div class="card-body">
                                <h6 class="card-title">${s.title}</h6>
                                <p class="card-text small text-muted">${s.creatorName != null ? s.creatorName : 'N/A'}</p>
                                <div class="d-flex justify-content-between align-items-center mb-2">
                                    <span class="badge ${s.status ? 'bg-success' : 'bg-secondary'}">${s.status ? 'Đang mở' : 'Đã đóng'}</span>
                                    <small class="text-muted"><fmt:formatDate value="${s.createdAt}" pattern="dd/MM/yyyy"/></small>
                                </div>
                                <a href="${pageContext.request.contextPath}/surveyDetailController?id=${s.surveyId}&from=list" class="btn btn-sm btn-primary">Xem chi tiết</a>
                            </div>
                        </div>
                    </div>
                </c:forEach>
            </div>
            <c:if test="${empty requestScope.surveys}">
                <p class="text-muted text-center py-4">Không tìm thấy khảo sát nào.</p>
            </c:if>
        </div>
    </main>
    <jsp:include page="common/footer.jsp"/>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
