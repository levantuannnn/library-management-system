package com.library.controller;

import com.library.exception.AppException;
import com.library.exception.ValidationException;
import com.library.model.Reader;
import com.library.model.User;
import com.library.service.AuthService;
import com.library.service.ReaderService;
import com.library.service.SettingsService;
import com.library.util.CsrfUtil;
import com.library.util.DateUtil;
import com.library.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.time.LocalDate;

/**
 * AuthController: /login, /logout, /register, /change-password.
 * Login xong: changeSessionId(), lưu sessionUser + csrfToken, timeout theo settings.
 */
@WebServlet({"/login", "/logout", "/register", "/change-password"})
public class AuthController extends BaseController {

    private final AuthService authService = new AuthService();
    private final ReaderService readerService = new ReaderService();
    private final SettingsService settingsService = new SettingsService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        switch (path) {
            case "/logout" -> {
                HttpSession session = req.getSession(false);
                if (session != null) {
                    session.invalidate();
                }
                redirect(req, resp, "/login");
            }
            case "/register" -> {
                if (!isRegistrationAllowed()) {
                    flashError(req, "Hệ thống hiện không cho phép tự đăng ký tài khoản độc giả.");
                    redirect(req, resp, "/login");
                    return;
                }
                ensureCsrfToken(req); // khách chưa đăng nhập vẫn cần token cho form POST
                req.setAttribute("pageTitle", "Đăng ký tài khoản độc giả");
                forward(req, resp, "/views/auth/register.jsp");
            }
            case "/change-password" -> {
                if (!requireLogin(req, resp)) {
                    return;
                }
                req.setAttribute("pageTitle", "Đổi mật khẩu");
                forward(req, resp, "/views/auth/change-password.jsp");
            }
            default -> { // /login
                if (sessionUser(req) != null) {
                    redirect(req, resp, "/dashboard");
                    return;
                }
                ensureCsrfToken(req);
                req.setAttribute("pageTitle", "Đăng nhập");
                forward(req, resp, "/views/auth/login.jsp");
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        switch (path) {
            case "/login" -> doLogin(req, resp);
            case "/register" -> doRegister(req, resp);
            case "/change-password" -> doChangePassword(req, resp);
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void doLogin(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!checkCsrf(req, resp)) {
            return;
        }
        String username = param(req, "username");
        String password = req.getParameter("password");
        if (username.isEmpty() || password == null || password.isEmpty()) {
            req.setAttribute("error", "Vui lòng nhập tên đăng nhập và mật khẩu.");
            req.setAttribute("pageTitle", "Đăng nhập");
            forward(req, resp, "/views/auth/login.jsp");
            return;
        }
        try {
            User user = authService.login(username, password);
            HttpSession session = req.getSession();
            req.changeSessionId(); // chống session fixation
            session.setAttribute("sessionUser", user);
            session.setAttribute("csrfToken", CsrfUtil.generateToken());
            session.setMaxInactiveInterval(resolveSessionTimeoutMinutes() * 60);
            redirect(req, resp, dashboardPathFor(user));
        } catch (AppException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("username", username);
            req.setAttribute("pageTitle", "Đăng nhập");
            forward(req, resp, "/views/auth/login.jsp");
        }
    }

    private void doRegister(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!checkCsrf(req, resp)) {
            return;
        }
        if (!isRegistrationAllowed()) {
            flashError(req, "Hệ thống hiện không cho phép tự đăng ký tài khoản độc giả.");
            redirect(req, resp, "/login");
            return;
        }
        String username = param(req, "username");
        String password = req.getParameter("password");
        String confirm = req.getParameter("confirmPassword");
        String fullName = param(req, "fullName");
        String email = param(req, "email");
        String phone = param(req, "phone");
        try {
            ValidationUtil.requireNonBlank("Tên đăng nhập", username);
            ValidationUtil.requireNonBlank("Họ tên", fullName);
            ValidationUtil.requireNonBlank("Email", email);
            if (!ValidationUtil.isValidEmail(email)) {
                throw new ValidationException("Email không hợp lệ.");
            }
            if (password == null || password.length() < 8) {
                throw new ValidationException("Mật khẩu phải có ít nhất 8 ký tự.");
            }
            if (!password.equals(confirm)) {
                throw new ValidationException("Mật khẩu nhập lại không khớp.");
            }
            Reader reader = new Reader();
            reader.setReaderCode("DG" + System.currentTimeMillis() % 100000000L);
            reader.setFullName(fullName);
            reader.setEmail(email);
            reader.setPhone(phone);
            reader.setAddress(param(req, "address"));
            LocalDate dob = null;
            String dobRaw = param(req, "dateOfBirth");
            if (!dobRaw.isEmpty()) {
                dob = DateUtil.parseDate(dobRaw);
            }
            reader.setDateOfBirth(dob);
            reader.setRegisteredDate(LocalDate.now());
            reader.setStatus("ACTIVE");
            readerService.createReader(reader, username, password);
            flashSuccess(req, "Đăng ký thành công. Vui lòng đăng nhập bằng tài khoản vừa tạo.");
            redirect(req, resp, "/login");
        } catch (AppException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("username", username);
            req.setAttribute("fullName", fullName);
            req.setAttribute("email", email);
            req.setAttribute("phone", phone);
            req.setAttribute("address", param(req, "address"));
            req.setAttribute("pageTitle", "Đăng ký tài khoản độc giả");
            forward(req, resp, "/views/auth/register.jsp");
        }
    }

    private void doChangePassword(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!requireLogin(req, resp) || !checkCsrf(req, resp)) {
            return;
        }
        User user = sessionUser(req);
        String oldPw = req.getParameter("oldPassword");
        String newPw = req.getParameter("newPassword");
        String confirm = req.getParameter("confirmPassword");
        try {
            if (newPw == null || newPw.length() < 8) {
                throw new ValidationException("Mật khẩu mới phải có ít nhất 8 ký tự.");
            }
            if (!newPw.equals(confirm)) {
                throw new ValidationException("Mật khẩu mới nhập lại không khớp.");
            }
            authService.changePassword(user.getId(), oldPw, newPw);
            flashSuccess(req, "Đổi mật khẩu thành công.");
            redirect(req, resp, "/dashboard");
        } catch (AppException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("pageTitle", "Đổi mật khẩu");
            forward(req, resp, "/views/auth/change-password.jsp");
        }
    }

    private void ensureCsrfToken(HttpServletRequest req) {
        HttpSession session = req.getSession();
        if (session.getAttribute("csrfToken") == null) {
            session.setAttribute("csrfToken", CsrfUtil.generateToken());
        }
    }

    private boolean isRegistrationAllowed() {        try {
            String v = settingsService.get("allow_reader_registration");
            return v == null || Boolean.parseBoolean(v);
        } catch (Exception e) {
            return true;
        }
    }

    private int resolveSessionTimeoutMinutes() {
        try {
            String v = settingsService.get("session_timeout_minutes");
            if (v != null) {
                return Integer.parseInt(v.trim());
            }
        } catch (Exception ignored) {
            // dùng mặc định
        }
        return 30;
    }

    private String dashboardPathFor(User user) {
        if (user == null || user.getRoleName() == null) {
            return "/dashboard";
        }
        return switch (user.getRoleName().toUpperCase()) {
            case "ADMIN" -> "/admin/dashboard";
            case "LIBRARIAN" -> "/librarian/dashboard";
            default -> "/reader/dashboard";
        };
    }
}
