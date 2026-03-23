<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Đăng ký - Hệ thống Khảo sát</title>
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
                        <h4 class="card-title mb-4">Đăng ký tài khoản</h4>
                        <c:if test="${requestScope.error != null}">
                            <div class="alert alert-danger">${requestScope.error}</div>
                        </c:if>
                        <form action="${pageContext.request.contextPath}/signupController" method="post">
                            <div class="mb-3">
                                <label for="email" class="form-label">Email</label>
                                <input type="email" class="form-control" id="email" name="email" required value="${requestScope.email != null ? requestScope.email : param.email}" placeholder="user@gmail.com">
                            </div>
                            <div class="mb-3">
                                <label for="fullName" class="form-label">Họ tên</label>
                                <input type="text" class="form-control" id="fullName" name="fullName" required value="${requestScope.fullName != null ? requestScope.fullName : param.fullName}" placeholder="Nguyễn Văn A (không chứa số)">
                            </div>
                            <div class="mb-3">
                                <label for="phone" class="form-label">Số điện thoại</label>
                                <input type="text" class="form-control" id="phone" name="phone" value="${requestScope.phone != null ? requestScope.phone : param.phone}" placeholder="0912345678 (10-11 số)">
                            </div>
                            <div class="mb-3">
                                <label for="password" class="form-label">Mật khẩu</label>
                                <input type="password" class="form-control" id="password" name="password" required>
                            </div>
                            <div class="mb-3">
                                <label for="confirm" class="form-label">Xác nhận mật khẩu</label>
                                <input type="password" class="form-control" id="confirm" name="confirm" required>
                            </div>
                            <button type="submit" class="btn btn-primary w-100">Đăng ký</button>
                        </form>
                        <p class="mt-3 text-center">Đã có tài khoản? <a href="${pageContext.request.contextPath}/loginController">Đăng nhập</a></p>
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
