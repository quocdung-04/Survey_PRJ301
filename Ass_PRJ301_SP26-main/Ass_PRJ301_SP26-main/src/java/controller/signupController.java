package controller;

import dal.UserDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.User;
import util.ValidationUtil;

import java.io.IOException;

public class signupController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.getRequestDispatcher("view/signup.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String confirm = request.getParameter("confirm");
        String fullName = request.getParameter("fullName");
        String phone = request.getParameter("phone");

        String err = ValidationUtil.validateSignup(email, password, confirm, fullName, phone);
        if (err != null) {
            request.setAttribute("error", err);
            request.setAttribute("email", email != null ? email : "");
            request.setAttribute("fullName", fullName != null ? fullName : "");
            request.setAttribute("phone", phone != null ? phone : "");
            request.getRequestDispatcher("view/signup.jsp").forward(request, response);
            return;
        }

        UserDAO dao = new UserDAO();
        if (dao.emailExists(email.trim())) {
            request.setAttribute("error", "Email đã tồn tại trong hệ thống.");
            request.setAttribute("email", email.trim());
            request.setAttribute("fullName", fullName.trim());
            request.setAttribute("phone", phone != null ? phone.trim() : "");
            request.getRequestDispatcher("view/signup.jsp").forward(request, response);
            return;
        }

        User u = new User();
        u.setEmail(email.trim());
        u.setPassword(password);
        u.setFullName(fullName.trim());
        u.setPhone(phone != null ? phone.trim() : "");
        u.setRoleId(2);

        if (dao.register(u)) {
            request.getSession().setAttribute("registerSuccess", "Đăng ký thành công! Hãy đăng nhập.");
            response.sendRedirect(request.getContextPath() + "/loginController");
        } else {
            request.setAttribute("error", "Lỗi đăng ký. Thử lại sau.");
            request.setAttribute("email", email.trim());
            request.setAttribute("fullName", fullName.trim());
            request.setAttribute("phone", phone != null ? phone.trim() : "");
            request.getRequestDispatcher("view/signup.jsp").forward(request, response);
        }
    }
}
