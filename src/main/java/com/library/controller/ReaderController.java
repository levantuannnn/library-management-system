package com.library.controller;

import com.library.exception.AppException;
import com.library.exception.ValidationException;
import com.library.model.Reader;
import com.library.model.User;
import com.library.service.ReaderService;
import com.library.util.DateUtil;
import com.library.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;

/**
 * ReaderController: /readers/* (thủ thư/quản trị) và /profile (độc giả tự xem/sửa hồ sơ).
 */
@WebServlet({"/readers/*", "/profile"})
public class ReaderController extends BaseController {

    private final ReaderService readerService = new ReaderService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!requireLogin(req, resp)) {
            return;
        }
        if ("/profile".equals(req.getServletPath())) {
            showProfile(req, resp);
            return;
        }
        if (!requireRole(req, resp, "ADMIN", "LIBRARIAN")) {
            return;
        }
        String action = pathInfo(req);
        switch (action) {
            case "/detail" -> showDetail(req, resp);
            case "/create" -> {
                req.setAttribute("pageTitle", "Thêm độc giả");
                forward(req, resp, "/views/readers/form.jsp");
            }
            case "/edit" -> {
                int id = parseInt(req.getParameter("id"), 0);
                try {
                    req.setAttribute("reader", readerService.getById(id));
                    req.setAttribute("pageTitle", "Sửa độc giả");
                    forward(req, resp, "/views/readers/form.jsp");
                } catch (AppException e) {
                    handleError(req, resp, e, "/readers/list");
                }
            }
            default -> showList(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!requireLogin(req, resp) || !checkCsrf(req, resp)) {
            return;
        }
        if ("/profile".equals(req.getServletPath())) {
            doUpdateProfile(req, resp);
            return;
        }
        if (!requireRole(req, resp, "ADMIN", "LIBRARIAN")) {
            return;
        }
        String action = pathInfo(req);
        switch (action) {
            case "/create" -> doCreate(req, resp);
            case "/edit" -> doEdit(req, resp);
            case "/set-status" -> doSetStatus(req, resp);
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void showList(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int page = Math.max(1, parseInt(req.getParameter("page"), 1));
        String kw = param(req, "q");
        req.setAttribute("result", readerService.search(kw.isEmpty() ? null : kw, page, 15));
        req.setAttribute("pageTitle", "Danh sách độc giả");
        forward(req, resp, "/views/readers/list.jsp");
    }

    private void showDetail(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int id = parseInt(req.getParameter("id"), 0);
        try {
            Reader reader = readerService.getById(id);
            req.setAttribute("reader", reader);
            req.setAttribute("history", readerService.borrowHistory(id));
            req.setAttribute("pageTitle", "Hồ sơ độc giả");
            forward(req, resp, "/views/readers/detail.jsp");
        } catch (AppException e) {
            handleError(req, resp, e, "/readers/list");
        }
    }

    private void showProfile(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = sessionUser(req);
        try {
            Reader reader = readerService.getByUserId(user.getId());
            req.setAttribute("reader", reader);
            req.setAttribute("history", readerService.borrowHistory(reader.getId()));
            req.setAttribute("pageTitle", "Hồ sơ của tôi");
            forward(req, resp, "/views/reader/profile.jsp");
        } catch (AppException e) {
            req.setAttribute("error", "Chưa có hồ sơ độc giả gắn với tài khoản này. Vui lòng liên hệ thủ thư.");
            req.setAttribute("pageTitle", "Hồ sơ của tôi");
            forward(req, resp, "/views/reader/profile.jsp");
        }
    }

    private void doCreate(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = param(req, "username");
        String password = req.getParameter("password");
        try {
            ValidationUtil.requireNonBlank("Tên đăng nhập", username);
            ValidationUtil.requireNonBlank("Họ tên", param(req, "fullName"));
            if (!ValidationUtil.isValidEmail(param(req, "email"))) {
                throw new ValidationException("Email không hợp lệ.");
            }
            if (password == null || password.length() < 8) {
                throw new ValidationException("Mật khẩu phải có ít nhất 8 ký tự.");
            }
            Reader reader = bindReader(req, 0);
            int id = readerService.createReader(reader, username, password);
            flashSuccess(req, "Đã tạo độc giả mới.");
            redirect(req, resp, "/readers/detail?id=" + id);
        } catch (AppException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("pageTitle", "Thêm độc giả");
            forward(req, resp, "/views/readers/form.jsp");
        }
    }

    private void doEdit(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int id = parseInt(req.getParameter("id"), 0);
        try {
            Reader reader = bindReader(req, id);
            readerService.updateReader(reader);
            flashSuccess(req, "Đã cập nhật độc giả.");
            redirect(req, resp, "/readers/detail?id=" + id);
        } catch (AppException e) {
            req.setAttribute("error", e.getMessage());
            try {
                req.setAttribute("reader", readerService.getById(id));
            } catch (Exception ignored) {
                // giữ form với dữ liệu đã nhập
            }
            req.setAttribute("pageTitle", "Sửa độc giả");
            forward(req, resp, "/views/readers/form.jsp");
        }
    }

    private void doUpdateProfile(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = sessionUser(req);
        try {
            Reader current = readerService.getByUserId(user.getId());
            Reader reader = bindReader(req, current.getId());
            reader.setUserId(current.getUserId());
            reader.setReaderCode(current.getReaderCode());
            reader.setRegisteredDate(current.getRegisteredDate());
            readerService.updateReader(reader);
            flashSuccess(req, "Đã cập nhật hồ sơ của bạn.");
            redirect(req, resp, "/profile");
        } catch (AppException e) {
            req.setAttribute("error", e.getMessage());
            try {
                Reader current = readerService.getByUserId(user.getId());
                req.setAttribute("reader", current);
                req.setAttribute("history", readerService.borrowHistory(current.getId()));
            } catch (Exception ignored) {
                // trang profile sẽ hiển thị cảnh báo chưa có hồ sơ
            }
            req.setAttribute("pageTitle", "Hồ sơ của tôi");
            forward(req, resp, "/views/reader/profile.jsp");
        }
    }

    private void doSetStatus(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int id = parseInt(req.getParameter("id"), 0);
        try {
            readerService.setStatus(id, param(req, "status"));
            flashSuccess(req, "Đã cập nhật trạng thái độc giả.");
        } catch (Exception e) {
            handleError(req, resp, e, "/readers/list");
            return;
        }
        redirect(req, resp, "/readers/detail?id=" + id);
    }

    private Reader bindReader(HttpServletRequest req, int id) {
        Reader r = new Reader();
        r.setId(id);
        r.setReaderCode(param(req, "readerCode").isEmpty()
                ? "DG" + System.currentTimeMillis() % 100000000L : param(req, "readerCode"));
        r.setFullName(param(req, "fullName"));
        r.setEmail(param(req, "email"));
        r.setPhone(param(req, "phone"));
        r.setAddress(param(req, "address"));
        String dobRaw = param(req, "dateOfBirth");
        r.setDateOfBirth(dobRaw.isEmpty() ? null : DateUtil.parseDate(dobRaw));
        r.setRegisteredDate(LocalDate.now());
        r.setStatus(param(req, "status").isEmpty() ? "ACTIVE" : param(req, "status"));
        return r;
    }
}
