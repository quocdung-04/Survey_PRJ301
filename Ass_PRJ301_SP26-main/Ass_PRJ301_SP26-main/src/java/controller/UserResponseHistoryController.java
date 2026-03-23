package controller;

import dal.ResponseDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Response;
import model.User;

import java.io.IOException;
import java.util.List;

public class UserResponseHistoryController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        User u = (User) session.getAttribute("user");
        if (u == null) {
            response.sendRedirect(request.getContextPath() + "/loginController");
            return;
        }
        ResponseDAO dao = new ResponseDAO();
        List<Response> list = dao.getByUserId(u.getUserId());
        request.setAttribute("responses", list);
        request.setAttribute("success", request.getParameter("success"));
        request.getRequestDispatcher("/view/userResponseHistory.jsp").forward(request, response);
    }
}
