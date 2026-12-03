package com.library.controller;

import com.library.dto.DashboardStatsDto;
import com.library.model.Reader;
import com.library.model.User;
import com.library.service.BorrowService;
import com.library.service.DashboardService;
import com.library.service.FineService;
import com.library.service.ReaderService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * DashboardController: /dashboard (chuyển theo role),
 * /admin/dashboard, /librarian/dashboard, /reader/dashboard.
 * Dữ liệu biểu đồ lấy từ DashboardService (borrowByMonth, topBorrowedBooks).
 */
@WebServlet({"/dashboard", "/admin/dashboard", "/librarian/dashboard", "/reader/dashboard"})
public class DashboardController extends BaseController {

    private final DashboardService dashboardService = new DashboardService();
    private final ReaderService readerService = new ReaderService();
    private final BorrowService borrowService = new BorrowService();
    private final FineService fineService = new FineService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!requireLogin(req, resp)) {
            return;
        }
        String path = req.getServletPath();
        User user = sessionUser(req);
        switch (path) {
            case "/dashboard" -> {
                if (hasRole(req, "ADMIN")) {
                    redirect(req, resp, "/admin/dashboard");
                } else if (hasRole(req, "LIBRARIAN")) {
                    redirect(req, resp, "/librarian/dashboard");
                } else {
                    redirect(req, resp, "/reader/dashboard");
                }
            }
            case "/admin/dashboard" -> {
                if (!requireRole(req, resp, "ADMIN")) {
                    return;
                }
                DashboardStatsDto stats = dashboardService.adminStats();
                req.setAttribute("stats", stats);
                putChartData(req, dashboardService.borrowByMonth(12));
                req.setAttribute("topBooks", dashboardService.topBorrowedBooks(10));
                req.setAttribute("pageTitle", "Bảng điều khiển quản trị");
                forward(req, resp, "/views/admin/dashboard.jsp");
            }
            case "/librarian/dashboard" -> {
                if (!requireRole(req, resp, "ADMIN", "LIBRARIAN")) {
                    return;
                }
                DashboardStatsDto stats = dashboardService.librarianStats();
                req.setAttribute("stats", stats);
                putChartData(req, dashboardService.borrowByMonth(12));
                req.setAttribute("topBooks", dashboardService.topBorrowedBooks(10));
                req.setAttribute("pageTitle", "Bảng điều khiển thủ thư");
                forward(req, resp, "/views/librarian/dashboard.jsp");
            }
            default -> { // /reader/dashboard
                Reader reader = null;
                try {
                    reader = readerService.getByUserId(user.getId());
                } catch (Exception ignored) {
                    // chưa có hồ sơ độc giả: hiển thị trạng thái trống
                }
                req.setAttribute("reader", reader);
                if (reader != null) {
                    DashboardStatsDto stats = dashboardService.readerStats(reader.getId());
                    req.setAttribute("stats", stats);
                    req.setAttribute("recentBorrows",
                            borrowService.listRequests(null, reader.getId(), 1, 5));
                    req.setAttribute("totalUnpaid", fineService.totalUnpaid(reader.getId()));
                }
                req.setAttribute("pageTitle", "Bảng điều khiển độc giả");
                forward(req, resp, "/views/reader/dashboard.jsp");
            }
        }
    }

    /**
     * Chuyển List<Map> từ DashboardService thành 2 chuỗi dùng cho Chart.js.
     * Map có thể dùng key month/label/period và count/total/borrowCount/value.
     */
    private void putChartData(HttpServletRequest req, List<Map<String, Object>> rows) {
        StringBuilder labels = new StringBuilder();
        StringBuilder data = new StringBuilder();
        if (rows != null) {
            for (Map<String, Object> row : rows) {
                Object label = firstNonNull(row.get("month"), row.get("label"), row.get("period"), row.get("name"));
                Object value = firstNonNull(row.get("count"), row.get("total"), row.get("borrowCount"), row.get("value"));
                if (labels.length() > 0) {
                    labels.append(",");
                    data.append(",");
                }
                labels.append("'").append(label == null ? "" : String.valueOf(label).replace("'", "")).append("'");
                data.append(value == null ? "0" : value);
            }
        }
        req.setAttribute("chartLabels", labels.toString());
        req.setAttribute("chartData", data.toString());
    }

    private Object firstNonNull(Object... values) {
        for (Object v : values) {
            if (v != null) {
                return v;
            }
        }
        return null;
    }
}
