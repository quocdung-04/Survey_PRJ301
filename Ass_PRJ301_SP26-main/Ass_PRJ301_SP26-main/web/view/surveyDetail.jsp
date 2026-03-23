<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Chi tiết khảo sát - ${requestScope.survey.title}</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="d-flex flex-column min-vh-100">
    <jsp:include page="common/header.jsp"/>
    <main class="flex-grow-1">
    <div class="container mt-4 flex-grow-1">
        <c:if test="${requestScope.survey != null}">
            <div class="card">
                <div class="card-body">
                    <h4 class="card-title">${requestScope.survey.title}</h4>
                    <p class="text-muted">${requestScope.survey.creatorName != null ? 'Bởi: ' : ''}${requestScope.survey.creatorName}</p>
                    <c:if test="${requestScope.survey.description != null && !requestScope.survey.description.isEmpty()}">
                        <p class="card-text">${requestScope.survey.description}</p>
                    </c:if>
                    <div class="mt-3">
                        <span class="badge ${requestScope.survey.status ? 'bg-success' : 'bg-secondary'}">
                            ${requestScope.survey.status ? 'Đang mở' : 'Đã đóng'}
                        </span>
                        <span class="badge ${requestScope.survey['public'] ? 'bg-info' : 'bg-warning'} ms-1">
                            ${requestScope.survey['public'] ? 'Công khai' : 'Chỉ thành viên'}
                        </span>
                    </div>
                    <div class="mt-2 small text-muted">
                        Bắt đầu: <c:choose><c:when test="${requestScope.survey.startDate != null}"><fmt:formatDate value="${requestScope.survey.startDate}" pattern="dd/MM/yyyy HH:mm"/></c:when><c:otherwise>-</c:otherwise></c:choose>
                        | Kết thúc: <c:choose><c:when test="${requestScope.survey.endDate != null}"><fmt:formatDate value="${requestScope.survey.endDate}" pattern="dd/MM/yyyy HH:mm"/></c:when><c:otherwise>-</c:otherwise></c:choose>
                    </div>
                    <c:if test="${requestScope.error != null}">
                        <div class="alert alert-warning mt-3">${requestScope.error}</div>
                    </c:if>
                    <c:if test="${param.reportError == '1'}">
                        <div class="alert alert-warning mt-3">Vui lòng nhập lý do báo cáo.</div>
                    </c:if>
                    <c:if test="${param.reportError == '2'}">
                        <div class="alert alert-info mt-3">Bạn đã báo cáo khảo sát này, vui lòng chờ xử lý.</div>
                    </c:if>
                    <c:if test="${param.reportError == '3'}">
                        <div class="alert alert-danger mt-3">Gửi báo cáo thất bại. Vui lòng thử lại.</div>
                    </c:if>
                    <c:if test="${param.reportSuccess == '1'}">
                        <div class="alert alert-success mt-3">Đã gửi báo cáo thành công. Cảm ơn bạn đã đóng góp!</div>
                    </c:if>
                    <div class="mt-3">
                        <c:if test="${sessionScope.user != null && requestScope.survey.status && (requestScope.survey.approvalStatus == 1 || requestScope.survey.approvalStatus == null)}">
                            <a href="${pageContext.request.contextPath}/surveyFillController?id=${requestScope.survey.surveyId}&from=${requestScope.returnTo != null ? requestScope.returnTo : 'list'}" class="btn btn-primary">Bắt đầu điền khảo sát</a>
                        </c:if>
                        <c:if test="${sessionScope.user == null && requestScope.survey.status}">
                            <a href="${pageContext.request.contextPath}/loginController" class="btn btn-primary">Đăng nhập để điền khảo sát</a>
                        </c:if>
                        <c:choose>
                            <c:when test="${requestScope.returnTo == 'dashboard'}">
                                <a href="${pageContext.request.contextPath}/creatorSurveyController?action=list" class="btn btn-outline-secondary btn-sm ms-2">Quay lại danh sách</a>
                            </c:when>
                            <c:otherwise>
                                <a href="${pageContext.request.contextPath}/${requestScope.returnTo == 'home' ? 'indexController' : 'surveyListController'}" class="btn btn-outline-secondary btn-sm ms-2">Quay lại danh sách</a>
                            </c:otherwise>
                        </c:choose>
                        <c:if test="${sessionScope.user != null && !requestScope.hasReported}">
                            <button type="button" class="btn btn-outline-danger btn-sm ms-2" data-bs-toggle="modal" data-bs-target="#reportModal">Báo cáo vi phạm</button>
                        </c:if>
                    </div>
                </div>
            </div>
        </c:if>
    </div>

    <div class="modal fade" id="reportModal" tabindex="-1">
        <div class="modal-dialog">
            <div class="modal-content">
                <form method="post" action="${pageContext.request.contextPath}/reportSurveyController">
                    <div class="modal-header">
                        <h5 class="modal-title">Báo cáo khảo sát vi phạm</h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                    </div>
                    <div class="modal-body">
                        <input type="hidden" name="surveyId" value="${requestScope.survey.surveyId}">
                        <label class="form-label">Lý do báo cáo <span class="text-danger">*</span></label>
                        <textarea name="reason" class="form-control" rows="4" required placeholder="Mô tả chi tiết lý do bạn cho rằng khảo sát này vi phạm..."></textarea>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Hủy</button>
                        <button type="submit" class="btn btn-danger">Gửi báo cáo</button>
                    </div>
                </form>
            </div>
        </div>
    </div>
    </main>
    <jsp:include page="common/footer.jsp"/>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
