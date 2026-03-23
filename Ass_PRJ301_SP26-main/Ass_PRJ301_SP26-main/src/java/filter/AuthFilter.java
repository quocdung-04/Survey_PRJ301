package filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.User;

import java.io.IOException;

/**
 * Filter phân quyền người dùng theo nghiệp vụ (yêu cầu 1.9 đề bài).
 */
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        HttpSession session = req.getSession(false);

        User user = (session != null) ? (User) session.getAttribute("user") : null;

        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/loginController");
            return;
        }

        String uri = req.getRequestURI();
        String path = uri.substring(req.getContextPath().length());
        if (path.startsWith("/creatorApprove") && user.getRoleId() != 3) {
            resp.sendRedirect(req.getContextPath() + "/indexController");
            return;
        }
        if (path.startsWith("/creator") && user.getRoleId() != 2 && user.getRoleId() != 3) {
            resp.sendRedirect(req.getContextPath() + "/indexController");
            return;
        }
        if (path.startsWith("/admin") && user.getRoleId() != 1) {
            resp.sendRedirect(req.getContextPath() + "/indexController");
            return;
        }

        if (!user.isActive()) {
            session.invalidate();
            resp.sendRedirect(req.getContextPath() + "/loginController");
            return;
        }

        chain.doFilter(request, response);
    }
}
