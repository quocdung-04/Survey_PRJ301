package controller;

import dal.UserDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.User;
import util.ValidationUtil;

import java.io.IOException;

/**
 * Quên mật khẩu: sinh mật khẩu mới 8 ký tự, cập nhật DB, hiển thị trên màn hình.
 * Không gửi email - phù hợp cho dự án sinh viên, không cần thư viện ngoài.
 */
public class forgotPassController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.getRequestDispatcher("view/forgotPass.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String email = request.getParameter("email");

        String err = ValidationUtil.validateForgotPass(email);
        if (err != null) {
            request.setAttribute("error", err);
            request.setAttribute("email", email != null ? email : "");
            request.getRequestDispatcher("view/forgotPass.jsp").forward(request, response);
            return;
        }
        email = email.trim();

        UserDAO dao = new UserDAO();
        User u = dao.getByEmail(email);

        if (u == null) {
            request.setAttribute("error", "Email không tồn tại trong hệ thống.");
            request.setAttribute("email", email);
            request.getRequestDispatcher("view/forgotPass.jsp").forward(request, response);
            return;
        }

        String newPassword = ValidationUtil.generateRandomPassword();
        if (dao.updatePassword(u.getUserId(), newPassword)) {
            request.getSession().setAttribute("tempPassword", newPassword);
            request.getSession().setAttribute("forgotPassSuccess", "Mật khẩu đã được đặt lại. Vui lòng sử dụng mật khẩu mới bên dưới để đăng nhập, sau đó đổi mật khẩu.");
        } else {
            request.getSession().setAttribute("loginSuccess", "Lỗi cập nhật mật khẩu. Vui lòng thử lại sau.");
        }

        response.sendRedirect(request.getContextPath() + "/loginController");
    }
}
