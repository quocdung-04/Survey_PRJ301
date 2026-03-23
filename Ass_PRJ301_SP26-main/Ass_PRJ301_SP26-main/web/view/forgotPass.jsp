<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Quên mật khẩu - Hệ thống Khảo sát</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>.auth-card { max-width: 450px; margin: 0 auto; }</style>
</head>
<body class="d-flex flex-column min-vh-100">
    <jsp:include page="common/header.jsp"/>
    <div class="flex-grow-1">
    <div class="container mt-5">
        <div class="row">
            <div class="col">
                <div class="card shadow auth-card">
                    <div class="card-body p-4">
                        <h4 class="card-title mb-4">Quên mật khẩu</h4>
                        <c:if test="${requestScope.error != null}">
                            <div class="alert alert-danger">${requestScope.error}</div>
                        </c:if>
                        <p class="text-muted">Nhập email đăng ký. Hệ thống sẽ gửi mật khẩu mới (8 ký tự) qua email.</p>
                        <form action="${pageContext.request.contextPath}/forgotPassController" method="post">
                            <div class="mb-3">
                                <label for="email" class="form-label">Email</label>
                                <input type="email" class="form-control" id="email" name="email" required
                                       value="${param.email != null ? param.email : requestScope.email}" placeholder="user@gmail.com">
                            </div>
                            <button type="submit" class="btn btn-primary w-100">Gửi mật khẩu mới</button>
                        </form>
                        <p class="mt-3 text-center"><a href="${pageContext.request.contextPath}/loginController">Quay lại đăng nhập</a></p>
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
