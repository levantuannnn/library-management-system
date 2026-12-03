package com.library.controller;

import com.library.dto.DashboardStatsDto;
import com.library.service.AuditLogService;
import com.library.service.BookService;
import com.library.service.DashboardService;
import com.library.service.ReaderService;
import com.library.service.SettingsService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

/**
 * AdminController: /admin/* (trừ /admin/dashboard do DashboardController giữ) —
 * users, settings, audit-logs, reports.
 * Lưu ý: trang Users dùng ReaderService (độc giả là nhóm người dùng chính);
 * trang Audit-logs dùng AuditLogService (bổ sung ở vòng tích hợp).
 */
@WebServlet("/admin/*")
public class AdminController extends BaseController {

    private final ReaderService readerService = new ReaderService();
    private final SettingsService settingsService = new SettingsService();
    private final DashboardService dashboardService = new DashboardService();
    private final BookService bookService = new BookService();
    private final AuditLogService auditLogService = new AuditLogService();

    private static final String[] SETTING_KEYS = {
            "max_borrow_books", "borrow_days", "max_renewals", "fine_per_day",
            "fine_lost_book", "fine_damaged_book", "allow_reader_registration",
            "session_timeout_minutes"
    };

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!requireRole(req, resp, "ADMIN")) {
            return;
        }
        String action = pathInfo(req);
        switch (action) {
            case "/users" -> {
                int page = Math.max(1, parseInt(req.getParameter("page"), 1));
                String kw = param(req, "q");
                req.setAttribute("result", readerService.search(kw.isEmpty() ? null : kw, page, 15));
                req.setAttribute("pageTitle", "Quản lý người dùng");
                forward(req, resp, "/views/admin/users.jsp");
            }
            case "/settings" -> {
                req.setAttribute("settings", settingsService.getAll());
                req.setAttribute("pageTitle", "Cài đặt hệ thống");
                forward(req, resp, "/views/admin/settings.jsp");
            }
            case "/audit-logs" -> {
                req.setAttribute("logs", auditLogService.listRecent(100));
                req.setAttribute("pageTitle", "Nhật ký hệ thống");
                forward(req, resp, "/views/admin/audit-logs.jsp");
            }
            case "/reports" -> {
                DashboardStatsDto stats = dashboardService.adminStats();
                req.setAttribute("stats", stats);
                req.setAttribute("borrowByMonth", dashboardService.borrowByMonth(12));
                req.setAttribute("topBooks", dashboardService.topBorrowedBooks(10));
                req.setAttribute("pageTitle", "Báo cáo tổng hợp");
                forward(req, resp, "/views/admin/reports.jsp");
            }
            case "/reports/monthly" -> {
                req.setAttribute("borrowByMonth", dashboardService.borrowByMonth(12));
                req.setAttribute("pageTitle", "Báo cáo mượn theo tháng");
                forward(req, resp, "/views/reports/borrow-monthly.jsp");
            }
            case "/reports/top-books" -> {
                req.setAttribute("topBooks", dashboardService.topBorrowedBooks(10));
                req.setAttribute("pageTitle", "Sách được mượn nhiều nhất");
                forward(req, resp, "/views/reports/top-books.jsp");
            }
            default -> redirect(req, resp, "/admin/dashboard");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!requireRole(req, resp, "ADMIN") || !checkCsrf(req, resp)) {
            return;
        }
        String action = pathInfo(req);
        switch (action) {
            case "/settings" -> {
                try {
                    Map<String, String> current = settingsService.getAll();
                    for (String key : SETTING_KEYS) {
                        String value = req.getParameter(key);
                        if (value != null && !value.equals(current.get(key))) {
                            settingsService.update(key, value.trim());
                        }
                    }
                    // checkbox allow_reader_registration: không tick = false
                    if (req.getParameter("allow_reader_registration") == null) {
                        settingsService.update("allow_reader_registration", "false");
                    }
                    flashSuccess(req, "Đã lưu cài đặt hệ thống.");
                } catch (Exception e) {
                    handleError(req, resp, e, "/admin/settings");
                    return;
                }
                redirect(req, resp, "/admin/settings");
            }
            case "/users/set-status" -> {
                int id = parseInt(req.getParameter("id"), 0);
                try {
                    readerService.setStatus(id, param(req, "status"));
                    flashSuccess(req, "Đã cập nhật trạng thái độc giả.");
                } catch (Exception e) {
                    handleError(req, resp, e, "/admin/users");
                    return;
                }
                redirect(req, resp, "/admin/users");
            }
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }
}
