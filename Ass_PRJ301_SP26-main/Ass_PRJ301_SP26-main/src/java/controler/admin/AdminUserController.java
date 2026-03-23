package controler.admin;

import dal.UserDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.User;

import java.io.IOException;
import java.util.List;

/**
 * Admin quản lý người dùng: list, search/filter, đổi role, khóa/mở tài khoản.
 */
public class AdminUserController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        User admin = (User) session.getAttribute("user");
        if (admin == null || admin.getRoleId() != 1) {
            response.sendRedirect(request.getContextPath() + "/loginController");
            return;
        }

        String keyword = request.getParameter("keyword");
        String roleStr = request.getParameter("role");
        String activeStr = request.getParameter("active");
        Integer roleFilter = null;
        Boolean activeFilter = null;
        if (roleStr != null && !roleStr.isEmpty()) {
            try { roleFilter = Integer.parseInt(roleStr); } catch (NumberFormatException ignored) {}
        }
        if (activeStr != null && !activeStr.isEmpty()) {
            if ("1".equals(activeStr)) activeFilter = true;
            else if ("0".equals(activeStr)) activeFilter = false;
        }

        UserDAO dao = new UserDAO();
        List<User> users = dao.searchUsers(keyword, roleFilter, activeFilter);
        request.setAttribute("users", users);
        request.setAttribute("keyword", keyword);
        request.setAttribute("roleFilter", roleFilter);
        request.setAttribute("activeFilter", activeFilter);
        request.getRequestDispatcher("/view/admin/adminUserList.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        User admin = (User) session.getAttribute("user");
        if (admin == null || admin.getRoleId() != 1) {
            response.sendRedirect(request.getContextPath() + "/loginController");
            return;
        }

        String action = request.getParameter("action");
        String userIdStr = request.getParameter("userId");
        if (action == null || userIdStr == null || userIdStr.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/adminUserController");
            return;
        }

        try {
            int targetUserId = Integer.parseInt(userIdStr);
            if (targetUserId == admin.getUserId()) {
                session.setAttribute("adminUserMsg", "Không thể thay đổi tài khoản của chính bạn.");
                response.sendRedirect(request.getContextPath() + "/adminUserController");
                return;
            }

            UserDAO dao = new UserDAO();
            User target = dao.getById(targetUserId);
            if (target == null) {
                response.sendRedirect(request.getContextPath() + "/adminUserController");
                return;
            }

            if ("updateRole".equals(action)) {
                String roleStr = request.getParameter("roleId");
                if (roleStr != null) {
                    int roleId = Integer.parseInt(roleStr);
                    if (roleId == 2 || roleId == 3) {
                        if (target.getRoleId() == 1) {
                            session.setAttribute("adminUserMsg", "Không thể thay đổi quyền tài khoản Admin.");
                        } else if (dao.updateRole(targetUserId, roleId)) {
                            session.setAttribute("adminUserMsg", "Đã cập nhật quyền thành công.");
                        } else {
                            session.setAttribute("adminUserMsg", "Cập nhật thất bại.");
                        }
                    }
                }
            } else if ("toggleActive".equals(action)) {
                if (target.getRoleId() == 1) {
                    session.setAttribute("adminUserMsg", "Không thể khóa tài khoản Admin.");
                } else if (dao.updateActive(targetUserId, !target.isActive())) {
                    session.setAttribute("adminUserMsg", target.isActive() ? "Đã khóa tài khoản." : "Đã mở khóa tài khoản.");
                } else {
                    session.setAttribute("adminUserMsg", "Cập nhật thất bại.");
                }
            }
        } catch (NumberFormatException ignored) {}
        response.sendRedirect(request.getContextPath() + "/adminUserController");
    }
}
