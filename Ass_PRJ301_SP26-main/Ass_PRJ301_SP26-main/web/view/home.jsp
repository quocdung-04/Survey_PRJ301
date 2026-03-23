<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Trang chủ - Hệ thống Khảo sát</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        .hero-section { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; padding: 3rem 0; border-radius: 0.5rem; margin-bottom: 2rem; }
        .survey-card { transition: transform 0.2s, box-shadow 0.2s; }
        .survey-card:hover { transform: translateY(-2px); box-shadow: 0 4px 15px rgba(0,0,0,0.1); }
        .section-title { border-left: 4px solid #667eea; padding-left: 0.75rem; margin-bottom: 1.5rem; }
    </style>
</head>
<body class="d-flex flex-column min-vh-100">
    <jsp:include page="common/header.jsp"/>
    <div class="flex-grow-1">
    <div class="container mt-4">
        <div class="hero-section text-center">
            <h1 class="display-5 mb-3">Hệ thống Quản lý Khảo sát</h1>
            <p class="lead mb-4">Tạo khảo sát, thu thập ý kiến và xem thống kê kết quả một cách dễ dàng</p>
            <c:choose>
                <c:when test="${sessionScope.user != null}">
                    <p class="mb-2">Xin chào <strong>${sessionScope.user.fullName}</strong> (${sessionScope.user.roleName})</p>
                    <div>
                        <c:if test="${sessionScope.user.roleId == 2 || sessionScope.user.roleId == 3}">
                            <a href="${pageContext.request.contextPath}/creatorDashboardController" class="btn btn-light btn-lg me-2">Tạo khảo sát</a>
                        </c:if>
                        <a href="${pageContext.request.contextPath}/surveyListController" class="btn btn-light btn-lg me-2">Xem danh sách khảo sát</a>
                        <a href="${pageContext.request.contextPath}/userResponseHistoryController" class="btn btn-outline-light btn-lg me-2">Lịch sử đã điền</a>
                        <c:if test="${sessionScope.user.roleId == 2}">
                            <a href="${pageContext.request.contextPath}/profileController" class="btn btn-outline-light btn-lg me-2">Cập nhật thông tin</a>
                        </c:if>
                        <c:if test="${sessionScope.user.roleId == 1}">
                            <a href="${pageContext.request.contextPath}/adminController" class="btn btn-light btn-lg">Quản trị</a>
                        </c:if>
                    </div>
                </c:when>
                <c:otherwise>
                    <a href="${pageContext.request.contextPath}/loginController" class="btn btn-light btn-lg me-2">Đăng nhập</a>
                    <a href="${pageContext.request.contextPath}/signupController" class="btn btn-outline-light btn-lg">Đăng ký</a>
                </c:otherwise>
            </c:choose>
        </div>

        <h5 class="section-title">Khảo sát mới gần đây</h5>
        <div class="row row-cols-1 row-cols-md-2 row-cols-lg-3 g-4 mb-5">
            <c:forEach var="s" items="${requestScope.recentSurveys}">
                <div class="col">
                    <div class="card survey-card h-100">
                        <div class="card-body">
                            <div class="d-flex justify-content-between align-items-start mb-2">
                                <h6 class="card-title text-truncate mb-0 flex-grow-1 me-2">${s.title}</h6>
                                <a href="${pageContext.request.contextPath}/surveyDetailController?id=${s.surveyId}&from=home" class="btn btn-sm btn-outline-primary flex-shrink-0">Chi tiết</a>
                            </div>
                            <p class="card-text small text-muted">${s.creatorName != null ? s.creatorName : 'N/A'}</p>
                            <div class="d-flex justify-content-between align-items-center">
                                <span class="badge ${s.status ? 'bg-success' : 'bg-secondary'}">${s.status ? 'Đang mở' : 'Đã đóng'}</span>
                                <small class="text-muted"><fmt:formatDate value="${s.createdAt}" pattern="dd/MM/yyyy"/></small>
                            </div>
                        </div>
                    </div>
                </div>
            </c:forEach>
            <c:if test="${empty requestScope.recentSurveys}">
                <div class="col-12">
                    <p class="text-muted text-center py-4">Chưa có khảo sát nào. <a href="${pageContext.request.contextPath}/signupController">Đăng ký</a> để tạo khảo sát!</p>
                </div>
            </c:if>
        </div>

        <h5 class="section-title">Khảo sát nổi bật</h5>
        <div class="row row-cols-1 row-cols-md-2 row-cols-lg-3 g-4 mb-5">
            <c:forEach var="s" items="${requestScope.featuredSurveys}">
                <div class="col">
                    <div class="card survey-card h-100 border-primary">
                        <div class="card-body">
                            <div class="d-flex justify-content-between align-items-start mb-2">
                                <h6 class="card-title text-truncate mb-0 flex-grow-1 me-2">${s.title}</h6>
                                <a href="${pageContext.request.contextPath}/surveyDetailController?id=${s.surveyId}&from=home" class="btn btn-sm btn-outline-primary flex-shrink-0">Chi tiết</a>
                            </div>
                            <p class="card-text small text-muted">${s.creatorName != null ? s.creatorName : 'N/A'}</p>
                            <div class="d-flex justify-content-between align-items-center">
                                <span class="badge bg-primary">Đang mở</span>
                                <small class="text-muted">
                                    <c:choose>
                                        <c:when test="${s.endDate != null}"><fmt:formatDate value="${s.endDate}" pattern="dd/MM/yyyy"/></c:when>
                                        <c:otherwise>-</c:otherwise>
                                    </c:choose>
                                </small>
                            </div>
                        </div>
                    </div>
                </div>
            </c:forEach>
            <c:if test="${empty requestScope.featuredSurveys}">
                <div class="col-12">
                    <p class="text-muted text-center py-4">Chưa có khảo sát đang mở.</p>
                </div>
            </c:if>
        </div>
    </div>
    </div>
    <jsp:include page="common/footer.jsp"/>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
