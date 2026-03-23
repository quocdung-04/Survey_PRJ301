<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Cập nhật thông tin - Hệ thống Khảo sát</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="d-flex flex-column min-vh-100">
    <jsp:include page="common/header.jsp"/>
    <div class="flex-grow-1">
    <div class="container mt-4">
        <div class="row justify-content-center">
            <div class="col-lg-6">
                <h4 class="mb-4">Thông tin cá nhân</h4>
                <c:if test="${requestScope.error != null}"><div class="alert alert-danger">${requestScope.error}</div></c:if>
                <c:if test="${requestScope.success != null}"><div class="alert alert-success">${requestScope.success}</div></c:if>
                <form action="${pageContext.request.contextPath}/profileController" method="post">
                    <div class="mb-3">
                        <label class="form-label">Email <span class="text-danger">*</span></label>
                        <input type="text" class="form-control" value="${requestScope.user.email}" disabled>
                    </div>
                    <div class="mb-3">
                        <label for="fullName" class="form-label">Họ và tên <span class="text-danger">*</span></label>
                        <input type="text" class="form-control" id="fullName" name="fullName" required value="${requestScope.user.fullName}">
                    </div>
                    <div class="mb-3">
                        <label for="phone" class="form-label">Số điện thoại</label>
                        <input type="text" class="form-control" id="phone" name="phone" value="${requestScope.user.phone != null ? requestScope.user.phone : ''}">
                    </div>
                    <button type="submit" class="btn btn-primary">Cập nhật</button>
                    <a href="${pageContext.request.contextPath}/indexController" class="btn btn-secondary">Về trang chủ</a>
                </form>
            </div>
        </div>
    </div>
    </div>
    <jsp:include page="common/footer.jsp"/>
</body>
</html>
