<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Quản lý báo cáo - Admin</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
</head>
<body class="d-flex flex-column min-vh-100">
    <div class="d-flex flex-grow-1" style="min-height: 0;">
        <jsp:include page="adminSidebar.jsp">
            <jsp:param name="active" value="reports"/>
        </jsp:include>
        <main class="flex-grow-1 p-4 bg-light">
            <h4 class="mb-4">Quản lý báo cáo vi phạm</h4>
            <c:if test="${sessionScope.adminReportMsg != null}">
                <div class="alert alert-info alert-dismissible fade show" role="alert">${sessionScope.adminReportMsg}
                    <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                </div>
                <c:remove var="adminReportMsg" scope="session"/>
            </c:if>

            <div class="mb-3">
                <a href="${pageContext.request.contextPath}/adminReportController" class="btn btn-sm ${param.status == null || param.status == '' ? 'btn-primary' : 'btn-outline-primary'}">Tất cả</a>
                <a href="${pageContext.request.contextPath}/adminReportController?status=0" class="btn btn-sm ${param.status == '0' ? 'btn-warning' : 'btn-outline-warning'}">Chờ xử lý</a>
                <a href="${pageContext.request.contextPath}/adminReportController?status=1" class="btn btn-sm ${param.status == '1' ? 'btn-success' : 'btn-outline-success'}">Đã duyệt</a>
                <a href="${pageContext.request.contextPath}/adminReportController?status=2" class="btn btn-sm ${param.status == '2' ? 'btn-secondary' : 'btn-outline-secondary'}">Đã từ chối</a>
            </div>

            <div class="card shadow-sm">
                <div class="table-responsive">
                    <table class="table table-hover mb-0">
                        <thead class="table-light">
                            <tr>
                                <th>ID</th>
                                <th>Khảo sát</th>
                                <th>Người báo cáo</th>
                                <th>Lý do</th>
                                <th>Trạng thái</th>
                                <th>Ngày tạo</th>
                                <th>Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="r" items="${requestScope.reports}">
                                <tr>
                                    <td>${r.reportId}</td>
                                    <td>
                                        <a href="${pageContext.request.contextPath}/surveyDetailController?id=${r.surveyId}" target="_blank">${r.surveyTitle}</a>
                                    </td>
                                    <td>${r.reporterName}</td>
                                    <td><span class="text-break">${r.reason}</span></td>
                                    <td>
                                        <span class="badge ${r.status == 0 ? 'bg-warning' : r.status == 1 ? 'bg-success' : 'bg-secondary'}">
                                            ${r.status == 0 ? 'Chờ xử lý' : r.status == 1 ? 'Đã duyệt' : 'Đã từ chối'}
                                        </span>
                                    </td>
                                    <td><fmt:formatDate value="${r.createdAt}" pattern="dd/MM/yyyy HH:mm"/></td>
                                    <td>
                                        <c:if test="${r.status == 0}">
                                            <form method="post" action="${pageContext.request.contextPath}/adminReportController" class="d-inline">
                                                <input type="hidden" name="action" value="approve">
                                                <input type="hidden" name="reportId" value="${r.reportId}">
                                                <button type="submit" class="btn btn-success btn-sm">Duyệt</button>
                                            </form>
                                            <form method="post" action="${pageContext.request.contextPath}/adminReportController" class="d-inline">
                                                <input type="hidden" name="action" value="reject">
                                                <input type="hidden" name="reportId" value="${r.reportId}">
                                                <button type="submit" class="btn btn-secondary btn-sm">Từ chối</button>
                                            </form>
                                            <form method="post" action="${pageContext.request.contextPath}/adminReportController" class="d-inline">
                                                <input type="hidden" name="action" value="hideSurvey">
                                                <input type="hidden" name="reportId" value="${r.reportId}">
                                                <button type="submit" class="btn btn-warning btn-sm" title="Ẩn khảo sát">Ẩn survey</button>
                                            </form>
                                        </c:if>
                                        <c:if test="${r.surveyHidden}">
                                            <form method="post" action="${pageContext.request.contextPath}/adminReportController" class="d-inline">
                                                <input type="hidden" name="action" value="unhideSurvey">
                                                <input type="hidden" name="reportId" value="${r.reportId}">
                                                <button type="submit" class="btn btn-info btn-sm">Hiện lại</button>
                                            </form>
                                        </c:if>
                                        <c:if test="${r.status != 0 && !r.surveyHidden}">
                                            <span class="text-muted small">-</span>
                                        </c:if>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>
        </main>
    </div>
    <jsp:include page="../common/footer.jsp"/>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
