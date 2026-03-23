<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<div class="admin-sidebar bg-dark text-white flex-shrink-0 d-flex flex-column" style="width: 260px; border-radius: 0 12px 12px 0;">
    <div class="p-3 border-bottom flex-shrink-0">
        <a href="${pageContext.request.contextPath}/adminController" class="text-white text-decoration-none fw-bold">
            <i class="bi bi-shield-lock me-2"></i>Admin
        </a>
    </div>
    <nav class="nav flex-column p-2 flex-grow-1" style="display: flex; flex-direction: column; min-height: 0;">
        <div>
            <a class="nav-link text-white py-2 ${param.active == 'dashboard' ? 'bg-primary bg-opacity-50 rounded' : ''}" href="${pageContext.request.contextPath}/adminController">
                <i class="bi bi-speedometer2 me-2"></i>Dashboard
            </a>
            <a class="nav-link text-white py-2 ${param.active == 'users' ? 'bg-primary bg-opacity-50 rounded' : ''}" href="${pageContext.request.contextPath}/adminUserController">
                <i class="bi bi-people me-2"></i>Quản lý người dùng
            </a>
            <a class="nav-link text-white py-2 ${param.active == 'reports' ? 'bg-primary bg-opacity-50 rounded' : ''}" href="${pageContext.request.contextPath}/adminReportController">
                <i class="bi bi-flag me-2"></i>Quản lý báo cáo
            </a>
        </div>
        <div style="margin-top: auto; margin-bottom: 24px;">
            <hr class="text-white-50 my-2">
            <a class="nav-link text-white-50 py-2 small" href="${pageContext.request.contextPath}/indexController">
                <i class="bi bi-house me-2"></i>Về trang chủ
            </a>
            <a class="nav-link text-white-50 py-2 small" href="${pageContext.request.contextPath}/profileController">
                <i class="bi bi-person me-2"></i>Cập nhật thông tin
            </a>
            <a class="nav-link text-white-50 py-2 small" href="${pageContext.request.contextPath}/changePasswordController">
                <i class="bi bi-key me-2"></i>Đổi mật khẩu
            </a>
            <a class="nav-link text-white-50 py-2 small" href="${pageContext.request.contextPath}/logoutController">
                <i class="bi bi-box-arrow-right me-2"></i>Đăng xuất
            </a>
        </div>
    </nav>
</div>
