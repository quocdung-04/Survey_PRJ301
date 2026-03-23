<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dashboard - Survey Creator</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <style>
        .creator-sidebar .nav-link:hover { background: rgba(255,255,255,0.1); border-radius: 4px; }
        .stat-card { border-radius: 8px; transition: transform 0.2s; }
        .stat-card:hover { transform: translateY(-2px); }
        .main-content { min-height: calc(100vh - 60px); }
    </style>
</head>
<body class="d-flex flex-column min-vh-100">
    <div class="d-flex flex-grow-1" style="min-height: 0;">
        <jsp:include page="creatorSidebar.jsp">
            <jsp:param name="active" value="dashboard"/>
        </jsp:include>
        <main class="flex-grow-1 main-content p-4 bg-light">
            <h4 class="mb-4">Xin chào, ${sessionScope.user.fullName}</h4>
            <div class="row g-3 mb-4">
                <div class="col-md-4">
                    <div class="card stat-card border-0 shadow-sm bg-primary text-white">
                        <div class="card-body">
                            <div class="d-flex justify-content-between align-items-center">
                                <div>
                                    <h6 class="text-white-50 mb-1">Tổng số khảo sát</h6>
                                    <h3 class="mb-0">${requestScope.surveyCount}</h3>
                                </div>
                                <i class="bi bi-clipboard2-data fs-1 opacity-50"></i>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="card stat-card border-0 shadow-sm bg-success text-white">
                        <div class="card-body">
                            <div class="d-flex justify-content-between align-items-center">
                                <div>
                                    <h6 class="text-white-50 mb-1">Lượt tham gia điền</h6>
                                    <h3 class="mb-0">${requestScope.responseCount}</h3>
                                </div>
                                <i class="bi bi-people fs-1 opacity-50"></i>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="card stat-card border-0 shadow-sm bg-info text-white">
                        <div class="card-body">
                            <div class="d-flex justify-content-between align-items-center">
                                <div>
                                    <h6 class="text-white-50 mb-1">Khảo sát đang mở</h6>
                                    <h3 class="mb-0">${requestScope.featuredSurveys.size()}</h3>
                                </div>
                                <i class="bi bi-check2-circle fs-1 opacity-50"></i>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
            <h5 class="mb-3">Khảo sát đang mở</h5>
            <div class="row g-3 mb-4">
                <c:forEach var="s" items="${requestScope.featuredSurveys}">
                    <div class="col-md-6 col-lg-4">
                        <div class="card h-100">
                            <div class="card-body">
                                <h6 class="card-title text-truncate">${s.title}</h6>
                                <p class="small text-muted mb-2">Bắt đầu: <fmt:formatDate value="${s.startDate}" pattern="dd/MM/yyyy"/> | Kết thúc: <fmt:formatDate value="${s.endDate}" pattern="dd/MM/yyyy"/></p>
                                <div class="d-flex gap-1 flex-wrap">
                                    <a href="${pageContext.request.contextPath}/creatorSurveyController?action=stats&id=${s.surveyId}" class="btn btn-sm btn-outline-info"><i class="bi bi-bar-chart"></i> Thống kê</a>
                                    <a href="${pageContext.request.contextPath}/creatorSurveyController?action=view&id=${s.surveyId}" class="btn btn-sm btn-outline-primary"><i class="bi bi-eye"></i></a>
                                    <a href="${pageContext.request.contextPath}/creatorSurveyController?action=edit&id=${s.surveyId}" class="btn btn-sm btn-outline-secondary">Sửa</a>
                                    <c:if test="${s.shortLink != null}">
                                        <a href="${pageContext.request.contextPath}/s/${s.shortLink}" target="_blank" class="btn btn-sm btn-outline-success">Link</a>
                                    </c:if>
                                </div>
                            </div>
                        </div>
                    </div>
                </c:forEach>
                <c:if test="${empty requestScope.featuredSurveys}">
                    <div class="col-12"><p class="text-muted">Chưa có khảo sát đang mở.</p></div>
                </c:if>
            </div>
            <h5 class="mb-3" id="surveys">Tất cả khảo sát</h5>
            <p class="text-muted small mb-2">Để thao tác (xem chi tiết, sửa, xóa, thêm mới), vui lòng vào <a href="${pageContext.request.contextPath}/creatorSurveyController?action=list">Quản lý khảo sát</a>.</p>
            <div class="card shadow-sm">
                <div class="card-body">
                    <div class="table-responsive">
                        <table class="table table-hover">
                            <thead>
                                <tr>
                                    <th>Tiêu đề</th>
                                    <th>Trạng thái</th>
                                    <th>Ngày bắt đầu</th>
                                    <th>Ngày kết thúc</th>
                                    <th>Link rút gọn</th>
                                    <th>Thao tác</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="s" items="${requestScope.surveys}">
                                    <tr>
                                        <td>${s.title}</td>
                                        <td><span class="badge ${s.status ? 'bg-success' : 'bg-secondary'}">${s.status ? 'Đang mở' : 'Đã đóng'}</span></td>
                                        <td><fmt:formatDate value="${s.startDate}" pattern="dd/MM/yyyy"/></td>
                                        <td><fmt:formatDate value="${s.endDate}" pattern="dd/MM/yyyy"/></td>
                                        <td><c:if test="${s.shortLink != null}"><span class="text-muted small">${s.shortLink}</span></c:if></td>
                                        <td><a href="${pageContext.request.contextPath}/creatorSurveyController?action=stats&id=${s.surveyId}" class="btn btn-sm btn-outline-info">Thống kê</a></td>
                                    </tr>
                                </c:forEach>
                                <c:if test="${empty requestScope.surveys}">
                                    <tr><td colspan="6" class="text-center text-muted">Chưa có khảo sát.</td></tr>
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
