package controller;

import dal.UserDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.User;

import java.io.IOException;

public class profileController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        User u = (User) session.getAttribute("user");
        if (u == null) {
            response.sendRedirect(request.getContextPath() + "/loginController");
            return;
        }
        User fresh = new UserDAO().getById(u.getUserId());
        if (fresh != null) request.setAttribute("user", fresh);
        else request.setAttribute("user", u);
        request.getRequestDispatcher("/view/profile.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        User u = (User) session.getAttribute("user");
        if (u == null) {
            response.sendRedirect(request.getContextPath() + "/loginController");
            return;
        }
        String fullName = request.getParameter("fullName");
        String phone = request.getParameter("phone");
        if (fullName == null || fullName.trim().isEmpty()) {
            request.setAttribute("error", "Họ tên không được trống.");
            request.setAttribute("user", u);
            request.getRequestDispatcher("/view/profile.jsp").forward(request, response);
            return;
        }
        UserDAO dao = new UserDAO();
        if (dao.updateProfile(u.getUserId(), fullName.trim(), phone != null ? phone.trim() : "")) {
            User updated = dao.getById(u.getUserId());
            session.setAttribute("user", updated);
            request.setAttribute("success", "Cập nhật thông tin thành công.");
        } else {
            request.setAttribute("error", "Không thể cập nhật.");
        }
        request.setAttribute("user", session.getAttribute("user"));
        request.getRequestDispatcher("/view/profile.jsp").forward(request, response);
    }
}
