<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${requestScope.survey != null ? 'Sửa' : 'Thêm'} khảo sát</title>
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
            <div class="card shadow-sm">
                <div class="card-body">
                    <h4 class="mb-4">${requestScope.survey != null ? 'Sửa khảo sát' : 'Thêm khảo sát mới'}</h4>
                    <c:if test="${requestScope.error != null}"><div class="alert alert-danger">${requestScope.error}</div></c:if>
                    <form action="${pageContext.request.contextPath}/creatorSurveyController" method="post">
                        <input type="hidden" name="action" value="${requestScope.survey != null ? 'edit' : 'create'}">
                        <c:if test="${requestScope.survey != null}">
                            <input type="hidden" name="surveyId" value="${requestScope.survey.surveyId}">
                        </c:if>
                        <div class="mb-3">
                            <label for="title" class="form-label">Tiêu đề <span class="text-danger">*</span></label>
                            <input type="text" class="form-control" id="title" name="title" required value="${requestScope.survey != null ? requestScope.survey.title : (requestScope.title != null ? requestScope.title : '')}">
                        </div>
                        <div class="mb-3">
                            <label for="description" class="form-label">Mô tả</label>
                            <textarea class="form-control" id="description" name="description" rows="3">${requestScope.survey != null ? requestScope.survey.description : (requestScope.description != null ? requestScope.description : '')}</textarea>
                        </div>
                        <div class="row">
                            <div class="col-md-6 mb-3">
                                <label for="startDate" class="form-label">Ngày bắt đầu</label>
                                <input type="datetime-local" class="form-control" id="startDate" name="startDate" value="${requestScope.startDate != null ? requestScope.startDate : ''}">
                            </div>
                            <div class="col-md-6 mb-3">
                                <label for="endDate" class="form-label">Ngày kết thúc</label>
                                <input type="datetime-local" class="form-control" id="endDate" name="endDate" value="${requestScope.endDate != null ? requestScope.endDate : ''}">
                            </div>
                        </div>
                        <div class="mb-3">
                            <div class="form-check">
                                <input type="checkbox" class="form-check-input" id="isPublic" name="isPublic" value="1" ${empty requestScope.survey ? (requestScope.isPublic != false ? 'checked' : '') : (requestScope.survey['public'] ? 'checked' : '')}>
                                <label class="form-check-label" for="isPublic">Công khai (ai cũng có thể điền)</label>
                            </div>
                        </div>
                        <div class="mb-3">
                            <div class="form-check">
                                <input type="checkbox" class="form-check-input" id="status" name="status" value="1" ${empty requestScope.survey ? (requestScope.status != false ? 'checked' : '') : (requestScope.survey.status ? 'checked' : '')}>
                                <label class="form-check-label" for="status">Đang mở (cho phép trả lời)</label>
                            </div>
                        </div>
                        <div class="mb-3">
                            <button type="submit" class="btn btn-primary">${requestScope.survey != null ? 'Cập nhật' : 'Thêm khảo sát'}</button>
                            <a href="${pageContext.request.contextPath}/creatorSurveyController?action=list" class="btn btn-secondary">Hủy</a>
                        </div>
                    </form>
                </div>
            </div>
        </main>
    </div>
    <jsp:include page="../common/footer.jsp"/>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
