<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Quản lý người dùng - Admin</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
</head>
<body class="d-flex flex-column min-vh-100">
    <div class="d-flex flex-grow-1" style="min-height: 0;">
        <jsp:include page="adminSidebar.jsp">
            <jsp:param name="active" value="users"/>
        </jsp:include>
        <main class="flex-grow-1 p-4 bg-light">
            <h4 class="mb-4">Quản lý người dùng</h4>
            <c:if test="${sessionScope.adminUserMsg != null}">
                <div class="alert alert-info alert-dismissible fade show" role="alert">${sessionScope.adminUserMsg}
                    <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                </div>
                <c:remove var="adminUserMsg" scope="session"/>
            </c:if>

            <form method="get" action="${pageContext.request.contextPath}/adminUserController" class="row g-2 mb-4">
                <div class="col-md-4">
                    <input type="text" name="keyword" class="form-control" placeholder="Tìm email, tên..." value="${param.keyword}">
                </div>
                <div class="col-md-2">
                    <select name="role" class="form-select">
                        <option value="">Tất cả vai trò</option>
                        <option value="1" ${param.role == '1' ? 'selected' : ''}>Admin</option>
                        <option value="2" ${param.role == '2' ? 'selected' : ''}>User</option>
                        <option value="3" ${param.role == '3' ? 'selected' : ''}>Creator</option>
                    </select>
                </div>
                <div class="col-md-2">
                    <select name="active" class="form-select">
                        <option value="">Trạng thái</option>
                        <option value="1" ${param.active == '1' ? 'selected' : ''}>Hoạt động</option>
                        <option value="0" ${param.active == '0' ? 'selected' : ''}>Đã khóa</option>
                    </select>
                </div>
                <div class="col-md-2">
                    <button type="submit" class="btn btn-primary w-100"><i class="bi bi-search me-1"></i>Lọc</button>
                </div>
            </form>

            <div class="card shadow-sm">
                <div class="table-responsive">
                    <table class="table table-hover mb-0">
                        <thead class="table-light">
                            <tr>
                                <th>ID</th>
                                <th>Email</th>
                                <th>Họ tên</th>
                                <th>Vai trò</th>
                                <th>Trạng thái</th>
                                <th>Ngày tạo</th>
                                <th>Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="u" items="${requestScope.users}">
                                <tr>
                                    <td>${u.userId}</td>
                                    <td>${u.email}</td>
                                    <td>${u.fullName}</td>
                                    <td><span class="badge ${u.roleId == 1 ? 'bg-danger' : u.roleId == 3 ? 'bg-primary' : 'bg-secondary'}">${u.roleName}</span></td>
                                    <td><span class="badge ${u.active ? 'bg-success' : 'bg-warning'}">${u.active ? 'Hoạt động' : 'Đã khóa'}</span></td>
                                    <td><fmt:formatDate value="${u.createdAt}" pattern="dd/MM/yyyy"/></td>
                                    <td>
                                        <div class="d-flex gap-1 flex-wrap">
                                            <button type="button" class="btn btn-sm btn-outline-secondary btn-view-user" title="Xem chi tiết" data-bs-toggle="modal" data-bs-target="#userDetailModal" data-user-id="${u.userId}" data-user-email="${u.email}" data-user-name="${u.fullName}" data-user-role="${u.roleName}" data-user-active="${u.active}" data-user-phone="${u.phone != null ? u.phone : ''}" data-user-created="<fmt:formatDate value='${u.createdAt}' pattern='dd/MM/yyyy'/>">
                                                <i class="bi bi-eye text-secondary"></i>
                                            </button>
                                            <c:if test="${u.userId != sessionScope.user.userId && u.roleId != 1}">
                                                <c:if test="${u.roleId == 2}">
                                                    <form method="post" action="${pageContext.request.contextPath}/adminUserController" class="d-inline">
                                                        <input type="hidden" name="action" value="updateRole">
                                                        <input type="hidden" name="userId" value="${u.userId}">
                                                        <input type="hidden" name="roleId" value="3">
                                                        <button type="submit" class="btn btn-outline-primary btn-sm" title="Nâng lên Creator">↑ Creator</button>
                                                    </form>
                                                </c:if>
                                                <c:if test="${u.roleId == 3}">
                                                    <form method="post" action="${pageContext.request.contextPath}/adminUserController" class="d-inline">
                                                        <input type="hidden" name="action" value="updateRole">
                                                        <input type="hidden" name="userId" value="${u.userId}">
                                                        <input type="hidden" name="roleId" value="2">
                                                        <button type="submit" class="btn btn-outline-secondary btn-sm" title="Hạ xuống User">↓ User</button>
                                                    </form>
                                                </c:if>
                                                <form method="post" action="${pageContext.request.contextPath}/adminUserController" class="d-inline">
                                                    <input type="hidden" name="action" value="toggleActive">
                                                    <input type="hidden" name="userId" value="${u.userId}">
                                                    <button type="submit" class="btn btn-sm ${u.active ? 'btn-outline-danger' : 'btn-outline-success'}" title="${u.active ? 'Khóa tài khoản' : 'Mở khóa'}">${u.active ? 'Khóa' : 'Mở'}</button>
                                                </form>
                                            </c:if>
                                            <c:if test="${u.roleId == 1}">
                                                <span class="text-muted small">-</span>
                                            </c:if>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>
        </main>
    </div>
    <div class="modal fade" id="userDetailModal" tabindex="-1">
        <div class="modal-dialog">
            <div class="modal-content">
                <div class="modal-header">
                    <h5 class="modal-title">Chi tiết người dùng</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                </div>
                <div class="modal-body">
                    <p class="mb-1"><strong>ID:</strong> <span id="modalUserId"></span></p>
                    <p class="mb-1"><strong>Email:</strong> <span id="modalUserEmail"></span></p>
                    <p class="mb-1"><strong>Họ tên:</strong> <span id="modalUserName"></span></p>
                    <p class="mb-1"><strong>Số điện thoại:</strong> <span id="modalUserPhone"></span></p>
                    <p class="mb-1"><strong>Vai trò:</strong> <span id="modalUserRole"></span></p>
                    <p class="mb-1"><strong>Trạng thái:</strong> <span id="modalUserActive"></span></p>
                    <p class="mb-0"><strong>Ngày tạo:</strong> <span id="modalUserCreated"></span></p>
                </div>
            </div>
        </div>
    </div>
    <jsp:include page="../common/footer.jsp"/>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        document.querySelectorAll('.btn-view-user').forEach(function(btn) {
            btn.addEventListener('click', function() {
                document.getElementById('modalUserId').textContent = this.dataset.userId || '';
                document.getElementById('modalUserEmail').textContent = this.dataset.userEmail || '';
                document.getElementById('modalUserName').textContent = this.dataset.userName || '-';
                document.getElementById('modalUserPhone').textContent = this.dataset.userPhone || '-';
                document.getElementById('modalUserRole').textContent = this.dataset.userRole || '';
                document.getElementById('modalUserActive').textContent = this.dataset.userActive === 'true' ? 'Hoạt động' : 'Đã khóa';
                document.getElementById('modalUserCreated').textContent = this.dataset.userCreated || '-';
            });
        });
    </script>
</body>
</html>
