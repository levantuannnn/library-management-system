package com.library.controller;

import com.library.dto.PagedResult;
import com.library.exception.AppException;
import com.library.model.BorrowRequest;
import com.library.model.Reader;
import com.library.model.User;
import com.library.service.BorrowService;
import com.library.service.ReaderService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * BorrowController: /borrow/* — list, create (yêu cầu online / cho mượn trực tiếp),
 * detail, approve, reject, confirmBorrow, renew, cancel.
 * Độc giả chỉ thấy và thao tác phiếu của chính mình; thủ thư/quản trị thấy tất cả.
 */
@WebServlet("/borrow/*")
public class BorrowController extends BaseController {

    private final BorrowService borrowService = new BorrowService();
    private final ReaderService readerService = new ReaderService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!requireLogin(req, resp)) {
            return;
        }
        String action = pathInfo(req);
        switch (action) {
            case "/detail" -> showDetail(req, resp);
            case "/create" -> {
                if (hasRole(req, "READER")) {
                    req.setAttribute("pageTitle", "Đăng ký mượn sách");
                    forward(req, resp, "/views/borrow/form.jsp");
                } else if (requireRole(req, resp, "ADMIN", "LIBRARIAN")) {
                    req.setAttribute("pageTitle", "Tạo phiếu mượn");
                    forward(req, resp, "/views/librarian/borrow-form.jsp");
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
        String action = pathInfo(req);
        switch (action) {
            case "/create" -> doCreate(req, resp);
            case "/approve" -> doApprove(req, resp);
            case "/reject" -> doReject(req, resp);
            case "/confirm" -> doConfirm(req, resp);
            case "/renew" -> doRenew(req, resp);
            case "/cancel" -> doCancel(req, resp);
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void showList(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int page = Math.max(1, parseInt(req.getParameter("page"), 1));
        String status = param(req, "status");
        Integer readerId = null;
        if (hasRole(req, "READER")) {
            readerId = currentReaderId(req);
            if (readerId == null) {
                req.setAttribute("result", new PagedResult<>(List.of(), page, 15, 0, 0));
                req.setAttribute("pageTitle", "Phiếu mượn");
                forward(req, resp, "/views/reader/my-borrows.jsp");
                return;
            }
        } else {
            readerId = parseIntOrNull(req.getParameter("readerId"));
        }
        PagedResult<BorrowRequest> result = borrowService.listRequests(
                status.isEmpty() ? null : status, readerId, page, 15);
        req.setAttribute("result", result);
        req.setAttribute("pageTitle", "Phiếu mượn");
        if (hasRole(req, "READER")) {
            forward(req, resp, "/views/reader/my-borrows.jsp");
        } else if ("librarian".equals(param(req, "view"))) {
            forward(req, resp, "/views/librarian/borrow-list.jsp");
        } else {
            forward(req, resp, "/views/borrow/list.jsp");
        }
    }

    private void showDetail(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int id = parseInt(req.getParameter("id"), 0);
        try {
            BorrowRequest request = borrowService.getRequestDetail(id);
            if (hasRole(req, "READER")) {
                Integer mine = currentReaderId(req);
                if (mine == null || request.getReaderId() != mine) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền xem phiếu này.");
                    return;
                }
            }
            req.setAttribute("borrow", request);
            req.setAttribute("details", borrowService.listDetails(id));
            try {
                req.setAttribute("reader", readerService.getById(request.getReaderId()));
            } catch (Exception ignored) {
                // phiếu vẫn hiển thị được dù thiếu hồ sơ độc giả
            }
            req.setAttribute("pageTitle", "Chi tiết phiếu mượn");
            forward(req, resp, "/views/borrow/detail.jsp");
        } catch (AppException e) {
            handleError(req, resp, e, "/borrow/list");
        }
    }

    private void doCreate(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Integer readerId;
        if (hasRole(req, "READER")) {
            readerId = currentReaderId(req);
            if (readerId == null) {
                flashError(req, "Chưa có hồ sơ độc giả gắn với tài khoản này. Vui lòng liên hệ thủ thư.");
                redirect(req, resp, "/catalog");
                return;
            }
        } else {
            if (!requireRole(req, resp, "ADMIN", "LIBRARIAN")) {
                return;
            }
            readerId = parseIntOrNull(req.getParameter("readerId"));
        }
        List<Integer> copyIds = parseCopyIds(req);
        if (readerId == null || copyIds.isEmpty()) {
            flashError(req, "Vui lòng chọn độc giả và ít nhất một bản sao sách.");
            redirect(req, resp, "/borrow/create");
            return;
        }
        try {
            BorrowRequest created;
            if (!hasRole(req, "READER") && "true".equals(param(req, "direct"))) {
                created = borrowService.createDirectLoan(readerId, copyIds, sessionUser(req).getId());
                flashSuccess(req, "Đã tạo phiếu mượn trực tiếp " + created.getRequestCode() + ".");
            } else {
                created = borrowService.createRequest(readerId, copyIds, param(req, "notes"));
                flashSuccess(req, "Đã gửi yêu cầu mượn " + created.getRequestCode() + ". Vui lòng chờ thủ thư duyệt.");
            }
            redirect(req, resp, "/borrow/detail?id=" + created.getId());
        } catch (Exception e) {
            handleError(req, resp, e, "/borrow/create");
        }
    }

    private void doApprove(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!requireRole(req, resp, "ADMIN", "LIBRARIAN")) {
            return;
        }
        int id = parseInt(req.getParameter("id"), 0);
        try {
            borrowService.approve(id, sessionUser(req).getId());
            flashSuccess(req, "Đã duyệt phiếu mượn.");
        } catch (Exception e) {
            handleError(req, resp, e, "/borrow/detail?id=" + id);
            return;
        }
        redirect(req, resp, "/borrow/detail?id=" + id);
    }

    private void doReject(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!requireRole(req, resp, "ADMIN", "LIBRARIAN")) {
            return;
        }
        int id = parseInt(req.getParameter("id"), 0);
        try {
            borrowService.reject(id, sessionUser(req).getId(), param(req, "reason"));
            flashSuccess(req, "Đã từ chối phiếu mượn.");
        } catch (Exception e) {
            handleError(req, resp, e, "/borrow/detail?id=" + id);
            return;
        }
        redirect(req, resp, "/borrow/detail?id=" + id);
    }

    private void doConfirm(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!requireRole(req, resp, "ADMIN", "LIBRARIAN")) {
            return;
        }
        int id = parseInt(req.getParameter("id"), 0);
        try {
            borrowService.confirmBorrow(id, sessionUser(req).getId());
            flashSuccess(req, "Đã xác nhận cho mượn. Hạn trả được tính theo cấu hình hệ thống.");
        } catch (Exception e) {
            handleError(req, resp, e, "/borrow/detail?id=" + id);
            return;
        }
        redirect(req, resp, "/borrow/detail?id=" + id);
    }

    private void doRenew(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int detailId = parseInt(req.getParameter("detailId"), 0);
        int requestId = parseInt(req.getParameter("requestId"), 0);
        try {
            borrowService.renew(detailId, sessionUser(req).getId());
            flashSuccess(req, "Đã gia hạn sách thành công.");
        } catch (Exception e) {
            handleError(req, resp, e, requestId > 0 ? "/borrow/detail?id=" + requestId : "/borrow/list");
            return;
        }
        redirect(req, resp, requestId > 0 ? "/borrow/detail?id=" + requestId : "/borrow/list");
    }

    private void doCancel(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int id = parseInt(req.getParameter("id"), 0);
        try {
            Integer readerId = hasRole(req, "READER") ? currentReaderId(req) : null;
            if (readerId == null && hasRole(req, "READER")) {
                flashError(req, "Chưa có hồ sơ độc giả gắn với tài khoản này.");
                redirect(req, resp, "/borrow/list");
                return;
            }
            if (hasRole(req, "READER")) {
                borrowService.cancelRequest(id, readerId);
            } else {
                // Thủ thư hủy thay độc giả: lấy readerId từ phiếu
                BorrowRequest r = borrowService.getRequestDetail(id);
                borrowService.cancelRequest(id, r.getReaderId());
            }
            flashSuccess(req, "Đã hủy phiếu mượn.");
        } catch (Exception e) {
            handleError(req, resp, e, "/borrow/list");
            return;
        }
        redirect(req, resp, "/borrow/list");
    }

    /** Độc giả đăng nhập -> readerId của chính mình (null nếu chưa có hồ sơ). */
    private Integer currentReaderId(HttpServletRequest req) {
        User user = sessionUser(req);
        if (user == null) {
            return null;
        }
        try {
            Reader reader = readerService.getByUserId(user.getId());
            return reader == null ? null : reader.getId();
        } catch (Exception e) {
            return null;
        }
    }

    /** copyIds có thể là checkbox nhiều giá trị hoặc chuỗi phân tách bằng dấu phẩy. */
    private List<Integer> parseCopyIds(HttpServletRequest req) {
        List<Integer> ids = new ArrayList<>();
        String[] values = req.getParameterValues("copyIds");
        if (values != null) {
            for (String v : values) {
                for (String part : v.split(",")) {
                    try {
                        ids.add(Integer.parseInt(part.trim()));
                    } catch (NumberFormatException ignored) {
                        // bỏ qua giá trị không hợp lệ
                    }
                }
            }
        }
        return ids;
    }
}
