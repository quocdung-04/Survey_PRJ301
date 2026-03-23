package controller;

import dal.UserDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.User;
import util.ValidationUtil;

import java.io.IOException;

public class loginController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String success = (String) request.getSession().getAttribute("registerSuccess");
        if (success == null) success = (String) request.getSession().getAttribute("loginSuccess");
        if (success != null) {
            request.getSession().removeAttribute("registerSuccess");
            request.getSession().removeAttribute("loginSuccess");
            request.setAttribute("success", success);
        }
        String tempPassword = (String) request.getSession().getAttribute("tempPassword");
        if (tempPassword != null) {
            request.getSession().removeAttribute("tempPassword");
            request.setAttribute("tempPassword", tempPassword);
        }
        String forgotMsg = (String) request.getSession().getAttribute("forgotPassSuccess");
        if (forgotMsg != null) {
            request.getSession().removeAttribute("forgotPassSuccess");
            request.setAttribute("forgotPassSuccess", forgotMsg);
        }
        request.getRequestDispatcher("view/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        String err = ValidationUtil.validateLogin(email, password);
        if (err != null) {
            request.setAttribute("error", err);
            request.setAttribute("email", email != null ? email : "");
            request.getRequestDispatcher("view/login.jsp").forward(request, response);
            return;
        }

        UserDAO dao = new UserDAO();
        User u = dao.login(email.trim(), password);

        if (u == null) {
            request.setAttribute("error", "Email hoặc mật khẩu không đúng.");
            request.setAttribute("email", email.trim());
            request.getRequestDispatcher("view/login.jsp").forward(request, response);
            return;
        }

        if (!u.isActive()) {
            request.setAttribute("error", "Tài khoản đã bị khóa. Liên hệ Admin.");
            request.setAttribute("email", email.trim());
            request.getRequestDispatcher("view/login.jsp").forward(request, response);
            return;
        }

        HttpSession session = request.getSession();
        session.setAttribute("user", u);

        if (u.getRoleId() == 1) {
            response.sendRedirect(request.getContextPath() + "/adminController");
        } else if (u.getRoleId() == 3) {
            response.sendRedirect(request.getContextPath() + "/creatorDashboardController");
        } else {
            response.sendRedirect(request.getContextPath() + "/indexController");
        }
    }
}
