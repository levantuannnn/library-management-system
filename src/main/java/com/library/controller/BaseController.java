package com.library.controller;

import com.library.exception.AppException;
import com.library.model.User;
import com.library.service.NotificationService;
import com.library.util.CsrfUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Lớp cơ sở cho mọi Controller: parse tham số, kiểm tra đăng nhập/quyền,
 * kiểm tra CSRF, flash message, forward/redirect và xử lý lỗi nghiệp vụ.
 * Controller chỉ làm nhiệm vụ mỏng: parse request -> gọi Service -> forward/redirect.
 */
public abstract class BaseController extends HttpServlet {

    protected User sessionUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return null;
        }
        Object o = session.getAttribute("sessionUser");
        return o instanceof User ? (User) o : null;
    }

    protected boolean hasRole(HttpServletRequest req, String... roles) {
        User user = sessionUser(req);
        if (user == null || user.getRoleName() == null) {
            return false;
        }
        for (String role : roles) {
            if (role.equalsIgnoreCase(user.getRoleName())) {
                return true;
            }
        }
        return false;
    }

    /** Chưa đăng nhập -> chuyển về /login. Trả về false khi đã chuyển hướng. */
    protected boolean requireLogin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (sessionUser(req) == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return false;
        }
        return true;
    }

    /** Sai quyền -> 403. Trả về false khi đã xử lý (redirect/403). */
    protected boolean requireRole(HttpServletRequest req, HttpServletResponse resp, String... roles) throws IOException {
        if (!requireLogin(req, resp)) {
            return false;
        }
        if (!hasRole(req, roles)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền truy cập chức năng này.");
            return false;
        }
        return true;
    }

    /** Mọi POST phải kèm token _csrf khớp với token trong session. */
    protected boolean checkCsrf(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        String token = req.getParameter("_csrf");
        if (session == null || !CsrfUtil.isValid(session, token)) {
            if (session != null) {
                session.setAttribute("flashError", "Yêu cầu không hợp lệ hoặc phiên làm việc đã hết hạn. Vui lòng thử lại.");
            }
            resp.sendRedirect(req.getContextPath() + (sessionUser(req) != null ? "/dashboard" : "/login"));
            return false;
        }
        return true;
    }

    protected void flashSuccess(HttpServletRequest req, String message) {
        req.getSession().setAttribute("flashSuccess", message);
    }

    protected void flashError(HttpServletRequest req, String message) {
        req.getSession().setAttribute("flashError", message);
    }

    protected void redirect(HttpServletRequest req, HttpServletResponse resp, String path) throws IOException {
        resp.sendRedirect(req.getContextPath() + path);
    }

    protected void forward(HttpServletRequest req, HttpServletResponse resp, String jspPath)
            throws ServletException, IOException {
        User user = sessionUser(req);
        req.setAttribute("currentUser", user);
        if (user != null) {
            try {
                req.setAttribute("unreadCount", new NotificationService().countUnread(user.getId()));
            } catch (Exception ignored) {
                req.setAttribute("unreadCount", 0);
            }
        } else {
            req.setAttribute("unreadCount", 0);
        }
        req.getRequestDispatcher(jspPath).forward(req, resp);
    }

    /** Lỗi nghiệp vụ (AppException): hiện thông báo tiếng Việt, không lộ stack trace. */
    protected void handleError(HttpServletRequest req, HttpServletResponse resp, Exception e, String backPath)
            throws IOException {
        if (e instanceof AppException) {
            flashError(req, e.getMessage());
        } else {
            log("Lỗi hệ thống", e);
            flashError(req, "Đã xảy ra lỗi hệ thống. Vui lòng thử lại sau.");
        }
        redirect(req, resp, backPath);
    }

    protected int parseInt(String value, int defaultValue) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    protected Integer parseIntOrNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    protected BigDecimal parseBigDecimal(String value, BigDecimal defaultValue) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    protected LocalDate parseDate(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(value.trim());
        } catch (Exception e) {
            return null;
        }
    }

    protected String param(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }

    protected String pathInfo(HttpServletRequest req) {
        String p = req.getPathInfo();
        return p == null ? "" : p;
    }
}
