<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<div class="creator-sidebar bg-dark text-white flex-shrink-0 d-flex flex-column" style="width: 260px; border-radius: 0 12px 12px 0;">
    <div class="p-3 border-bottom flex-shrink-0">
        <a href="${pageContext.request.contextPath}/creatorDashboardController" class="text-white text-decoration-none fw-bold">
            <i class="bi bi-clipboard2-data me-2"></i>Hệ thống Quản lý Khảo sát
        </a>
    </div>
    <nav class="nav flex-column p-2 flex-grow-1" style="display: flex; flex-direction: column; min-height: 0;">
        <div>
            <a class="nav-link text-white py-2 ${param.active == 'dashboard' ? 'bg-primary bg-opacity-50 rounded' : ''}" href="${pageContext.request.contextPath}/creatorDashboardController">
                <i class="bi bi-speedometer2 me-2"></i>Dashboard
            </a>
            <a class="nav-link text-white py-2 ${param.active == 'surveys' ? 'bg-primary bg-opacity-50 rounded' : ''}" href="${pageContext.request.contextPath}/creatorSurveyController?action=list">
                <i class="bi bi-list-ul me-2"></i>Quản lý khảo sát
            </a>
            <a class="nav-link text-white py-2 ${param.active == 'questions' ? 'bg-primary bg-opacity-50 rounded' : ''}" href="${pageContext.request.contextPath}/creatorQuestionController?action=select">
                <i class="bi bi-plus-circle-dotted me-2"></i>Thêm câu hỏi khảo sát
            </a>
            <c:if test="${sessionScope.user.roleId == 3}">
                <a class="nav-link text-white py-2 ${param.active == 'approve' ? 'bg-primary bg-opacity-50 rounded' : ''}" href="${pageContext.request.contextPath}/creatorApproveController">
                    <i class="bi bi-check2-square me-2"></i>Duyệt khảo sát
                </a>
            </c:if>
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
