package com.library.filter;

import com.library.model.User;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * AuthorizationFilter: kiem tra role theo duong dan.
 * /admin/* va /views/admin/* chi ADMIN; /librarian/* va /views/librarian/* ADMIN hoac LIBRARIAN;
 * /reader/* va /views/reader/* bat ky user da dang nhap (AuthFilter da chan truoc).
 * Khong du quyen -> 403.
 */
public class AuthorizationFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) {
        // Khong can cau hinh
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        String path = req.getRequestURI().substring(req.getContextPath().length());

        String requiredRole = requiredRole(path);
        if (requiredRole == null) {
            chain.doFilter(request, response);
            return;
        }
        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("sessionUser");
        if (user == null) {
            res.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        if (!hasRole(user, requiredRole)) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN, "Ban khong co quyen truy cap chuc nang nay");
            return;
        }
        chain.doFilter(request, response);
    }

    /** Tra ve "ADMIN" neu chi ADMIN, "LIBRARIAN" neu ADMIN hoac LIBRARIAN, "ANY" neu chi can dang nhap, null neu khong gioi han. */
    static String requiredRole(String path) {
        if (path == null) {
            return null;
        }
        if (path.startsWith("/admin/") || path.startsWith("/views/admin/")) {
            return "ADMIN";
        }
        if (path.startsWith("/librarian/") || path.startsWith("/views/librarian/")) {
            return "LIBRARIAN";
        }
        if (path.startsWith("/reader/") || path.startsWith("/views/reader/")) {
            return "ANY";
        }
        return null;
    }

    static boolean hasRole(User user, String requiredRole) {
        if ("ANY".equals(requiredRole)) {
            return true;
        }
        String role = user.getRoleName();
        if (role == null) {
            // Fallback theo role_id seed: 1 ADMIN, 2 LIBRARIAN, 3 READER
            role = switch (user.getRoleId()) {
                case 1 -> "ADMIN";
                case 2 -> "LIBRARIAN";
                case 3 -> "READER";
                default -> "";
            };
        }
        if ("ADMIN".equals(requiredRole)) {
            return "ADMIN".equals(role);
        }
        if ("LIBRARIAN".equals(requiredRole)) {
            return "ADMIN".equals(role) || "LIBRARIAN".equals(role);
        }
        return false;
    }

    @Override
    public void destroy() {
        // Khong can giai phong
    }
}
