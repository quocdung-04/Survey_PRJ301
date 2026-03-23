package controller;

import dal.UserDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.User;

import java.io.IOException;

public class changePasswordController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        if (session.getAttribute("user") == null) {
            response.sendRedirect("loginController");
            return;
        }
        request.getRequestDispatcher("view/changePass.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        User u = (User) session.getAttribute("user");
        if (u == null) {
            response.sendRedirect("loginController");
            return;
        }
        String oldPass = request.getParameter("oldPassword");
        String newPass = request.getParameter("newPassword");
        String confirm = request.getParameter("confirmPassword");

        if (oldPass == null || newPass == null || confirm == null || newPass.trim().isEmpty()) {
            request.setAttribute("error", "Vui lòng nhập đầy đủ.");
            request.getRequestDispatcher("view/changePass.jsp").forward(request, response);
            return;
        }
        UserDAO dao = new UserDAO();
        User check = dao.login(u.getEmail(), oldPass);
        if (check == null) {
            request.setAttribute("error", "Mật khẩu hiện tại không đúng.");
            request.getRequestDispatcher("view/changePass.jsp").forward(request, response);
            return;
        }
        if (!newPass.equals(confirm)) {
            request.setAttribute("error", "Mật khẩu mới và xác nhận không khớp.");
            request.getRequestDispatcher("view/changePass.jsp").forward(request, response);
            return;
        }
        if (dao.updatePassword(u.getUserId(), newPass)) {
            request.setAttribute("success", "Đổi mật khẩu thành công!");
        } else {
            request.setAttribute("error", "Lỗi. Thử lại sau.");
        }
        request.getRequestDispatcher("view/changePass.jsp").forward(request, response);
    }
}
