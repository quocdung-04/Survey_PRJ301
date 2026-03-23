<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Quản lý khảo sát</title>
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
            <jsp:param name="active" value="surveys"/>
        </jsp:include>
        <main class="flex-grow-1 main-content p-4 bg-light">
            <div class="d-flex justify-content-between align-items-center mb-4">
                <h4>Quản lý khảo sát</h4>
                <a href="${pageContext.request.contextPath}/creatorSurveyController?action=create" class="btn btn-primary"><i class="bi bi-plus-circle me-1"></i>Thêm khảo sát</a>
            </div>
            <div class="card shadow-sm">
                <div class="card-body">
                    <div class="table-responsive">
                        <table class="table table-hover">
                            <thead>
                                <tr>
                                    <th>Tiêu đề</th>
                                    <c:if test="${sessionScope.user.roleId == 3}"><th>Người tạo</th></c:if>
                                    <th>Duyệt</th>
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
                                        <td><a href="${pageContext.request.contextPath}/creatorSurveyController?action=view&id=${s.surveyId}" class="text-decoration-none">${s.title}</a></td>
                                        <c:if test="${sessionScope.user.roleId == 3}">
                                            <td>${s.creatorName != null ? s.creatorName : '-'}</td>
                                        </c:if>
                                        <td>
                                            <c:choose>
                                                <c:when test="${s.approvalStatus == 0}"><span class="badge bg-warning">Chờ duyệt</span></c:when>
                                                <c:when test="${s.approvalStatus == 1}"><span class="badge bg-success">Đã duyệt</span></c:when>
                                                <c:when test="${s.approvalStatus == 2}">
                                                    <span class="badge bg-danger">Từ chối</span>
                                                    <c:if test="${s.rejectionReason != null && !s.rejectionReason.isEmpty()}">
                                                        <br><small class="text-danger">Lý do: ${s.rejectionReason}</small>
                                                    </c:if>
                                                </c:when>
                                                <c:otherwise><span class="badge bg-success">Đã duyệt</span></c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td><span class="badge ${s.status ? 'bg-success' : 'bg-secondary'}">${s.status ? 'Đang mở' : 'Đã đóng'}</span></td>
                                        <td><fmt:formatDate value="${s.startDate}" pattern="dd/MM/yyyy"/></td>
                                        <td><fmt:formatDate value="${s.endDate}" pattern="dd/MM/yyyy"/></td>
                                        <td><c:if test="${s.shortLink != null}"><a href="${pageContext.request.contextPath}/s/${s.shortLink}" target="_blank" class="text-primary small">${s.shortLink}</a></c:if></td>
                                        <td>
                                            <a href="${pageContext.request.contextPath}/creatorSurveyController?action=stats&id=${s.surveyId}" class="btn btn-sm btn-outline-info" title="Xem thống kê"><i class="bi bi-bar-chart"></i> Thống kê</a>
                                            <a href="${pageContext.request.contextPath}/creatorSurveyController?action=view&id=${s.surveyId}" class="btn btn-sm btn-outline-secondary" title="Xem chi tiết"><i class="bi bi-eye"></i></a>
                                            <c:if test="${s.creatorId == sessionScope.user.userId && (s.approvalStatus == 0 || sessionScope.user.roleId == 3)}">
                                                <a href="${pageContext.request.contextPath}/creatorSurveyController?action=edit&id=${s.surveyId}" class="btn btn-sm btn-outline-primary">Sửa</a>
                                                <a href="${pageContext.request.contextPath}/creatorSurveyController?action=delete&id=${s.surveyId}" class="btn btn-sm btn-outline-danger" onclick="return confirm('Xóa khảo sát này?');">Xóa</a>
                                            </c:if>
                                        </td>
                                    </tr>
                                </c:forEach>
                                <c:if test="${empty requestScope.surveys}">
                                    <tr><td colspan="${sessionScope.user.roleId == 3 ? 8 : 7}" class="text-center text-muted py-4">Chưa có khảo sát. <a href="${pageContext.request.contextPath}/creatorSurveyController?action=create">Thêm khảo sát mới</a></td></tr>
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
