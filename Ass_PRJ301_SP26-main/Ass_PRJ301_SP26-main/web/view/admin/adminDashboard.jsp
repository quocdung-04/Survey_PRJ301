<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Dashboard</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <style>
        .admin-sidebar .nav-link:hover { background: rgba(255,255,255,0.1); border-radius: 4px; }
        .stat-card { border-radius: 8px; transition: transform 0.2s; }
        .stat-card:hover { transform: translateY(-2px); }
        .main-content { min-height: calc(100vh - 60px); }
    </style>
</head>
<body class="d-flex flex-column min-vh-100">
    <div class="d-flex flex-grow-1" style="min-height: 0;">
        <jsp:include page="adminSidebar.jsp">
            <jsp:param name="active" value="dashboard"/>
        </jsp:include>
        <main class="flex-grow-1 main-content p-4 bg-light">
            <h4 class="mb-4">Xin chào, ${sessionScope.user.fullName}</h4>
            <div class="row g-3 mb-4">
                <div class="col-md-3">
                    <div class="card stat-card border-0 shadow-sm bg-primary text-white">
                        <div class="card-body">
                            <div class="d-flex justify-content-between align-items-center">
                                <div>
                                    <h6 class="text-white-50 mb-1">Tổng người dùng</h6>
                                    <h3 class="mb-0">${requestScope.userCount}</h3>
                                </div>
                                <i class="bi bi-people fs-1 opacity-50"></i>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="col-md-3">
                    <div class="card stat-card border-0 shadow-sm bg-success text-white">
                        <div class="card-body">
                            <div class="d-flex justify-content-between align-items-center">
                                <div>
                                    <h6 class="text-white-50 mb-1">Tổng khảo sát</h6>
                                    <h3 class="mb-0">${requestScope.surveyCount}</h3>
                                </div>
                                <i class="bi bi-clipboard2-data fs-1 opacity-50"></i>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="col-md-3">
                    <div class="card stat-card border-0 shadow-sm bg-info text-white">
                        <div class="card-body">
                            <div class="d-flex justify-content-between align-items-center">
                                <div>
                                    <h6 class="text-white-50 mb-1">Tổng lượt phản hồi</h6>
                                    <h3 class="mb-0">${requestScope.responseCount}</h3>
                                </div>
                                <i class="bi bi-chat-square-text fs-1 opacity-50"></i>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="col-md-3">
                    <a href="${pageContext.request.contextPath}/adminReportController?status=0" class="text-decoration-none">
                        <div class="card stat-card border-0 shadow-sm ${requestScope.pendingReportCount > 0 ? 'bg-warning' : 'bg-secondary'} text-white">
                            <div class="card-body">
                                <div class="d-flex justify-content-between align-items-center">
                                    <div>
                                        <h6 class="text-white-50 mb-1">Báo cáo chờ xử lý</h6>
                                        <h3 class="mb-0">${requestScope.pendingReportCount}</h3>
                                    </div>
                                    <i class="bi bi-flag fs-1 opacity-50"></i>
                                </div>
                            </div>
                        </div>
                    </a>
                </div>
            </div>
            <div class="row g-3">
                <div class="col-md-6">
                    <div class="card shadow-sm h-100">
                        <div class="card-body">
                            <div class="d-flex justify-content-between align-items-center mb-3">
                                <h5 class="card-title mb-0"><i class="bi bi-people me-2"></i>Quản lý người dùng</h5>
                                <a href="${pageContext.request.contextPath}/adminUserController" class="btn btn-outline-primary btn-sm">Xem tất cả</a>
                            </div>
                            <div class="table-responsive">
                                <table class="table table-sm table-hover mb-0">
                                    <thead>
                                        <tr><th>Email</th><th>Vai trò</th><th>Trạng thái</th></tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach var="u" items="${requestScope.recentUsers}">
                                            <tr>
                                                <td class="text-truncate" style="max-width: 120px;" title="${u.email}">${u.email}</td>
                                                <td><span class="badge ${u.roleId == 1 ? 'bg-danger' : u.roleId == 3 ? 'bg-primary' : 'bg-secondary'}">${u.roleName}</span></td>
                                                <td><span class="badge ${u.active ? 'bg-success' : 'bg-warning'}">${u.active ? 'Hoạt động' : 'Khóa'}</span></td>
                                            </tr>
                                        </c:forEach>
                                        <c:if test="${empty requestScope.recentUsers}">
                                            <tr><td colspan="3" class="text-center text-muted small">Chưa có người dùng</td></tr>
                                        </c:if>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="col-md-6">
                    <div class="card shadow-sm h-100">
                        <div class="card-body">
                            <div class="d-flex justify-content-between align-items-center mb-3">
                                <h5 class="card-title mb-0"><i class="bi bi-flag me-2"></i>Quản lý báo cáo</h5>
                                <a href="${pageContext.request.contextPath}/adminReportController" class="btn btn-outline-primary btn-sm">Xem tất cả</a>
                            </div>
                            <div class="table-responsive">
                                <table class="table table-sm table-hover mb-0">
                                    <thead>
                                        <tr><th>Khảo sát</th><th>Trạng thái</th><th>Ngày</th></tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach var="r" items="${requestScope.recentReports}">
                                            <tr>
                                                <td class="text-truncate" style="max-width: 140px;" title="${r.surveyTitle}">${r.surveyTitle}</td>
                                                <td><span class="badge ${r.status == 0 ? 'bg-warning' : r.status == 1 ? 'bg-success' : 'bg-secondary'}">${r.status == 0 ? 'Chờ' : r.status == 1 ? 'Duyệt' : 'Từ chối'}</span></td>
                                                <td class="small"><fmt:formatDate value="${r.createdAt}" pattern="dd/MM/yyyy"/></td>
                                            </tr>
                                        </c:forEach>
                                        <c:if test="${empty requestScope.recentReports}">
                                            <tr><td colspan="3" class="text-center text-muted small">Chưa có báo cáo</td></tr>
                                        </c:if>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </main>
    </div>
    <jsp:include page="../common/footer.jsp"/>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
