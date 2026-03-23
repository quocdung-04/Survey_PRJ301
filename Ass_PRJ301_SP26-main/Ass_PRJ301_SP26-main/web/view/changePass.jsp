<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Đổi mật khẩu - Hệ thống Khảo sát</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>.auth-card { max-width: 400px; margin: 0 auto; }</style>
</head>
<body class="d-flex flex-column min-vh-100">
    <jsp:include page="common/header.jsp"/>
    <div class="flex-grow-1">
    <div class="container mt-5">
        <div class="row">
            <div class="col">
                <div class="card shadow auth-card">
                    <div class="card-body p-4">
                        <h4 class="card-title mb-4">Đổi mật khẩu</h4>
                        <c:if test="${requestScope.error != null}">
                            <div class="alert alert-danger">${requestScope.error}</div>
                        </c:if>
                        <c:if test="${requestScope.success != null}">
                            <div class="alert alert-success">${requestScope.success}</div>
                        </c:if>
                        <form action="${pageContext.request.contextPath}/changePasswordController" method="post">
                            <div class="mb-3">
                                <label for="oldPassword" class="form-label">Mật khẩu hiện tại</label>
                                <input type="password" class="form-control" id="oldPassword" name="oldPassword" required>
                            </div>
                            <div class="mb-3">
                                <label for="newPassword" class="form-label">Mật khẩu mới</label>
                                <input type="password" class="form-control" id="newPassword" name="newPassword" required>
                            </div>
                            <div class="mb-3">
                                <label for="confirmPassword" class="form-label">Xác nhận mật khẩu mới</label>
                                <input type="password" class="form-control" id="confirmPassword" name="confirmPassword" required>
                            </div>
                            <button type="submit" class="btn btn-primary w-100">Đổi mật khẩu</button>
                        </form>
                    </div>
                </div>
            </div>
        </div>
    </div>
    </div>
    <jsp:include page="common/footer.jsp"/>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
