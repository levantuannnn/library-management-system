package com.library.controller;

import com.library.dto.PagedResult;
import com.library.model.Fine;
import com.library.model.Reader;
import com.library.model.User;
import com.library.service.FineService;
import com.library.service.ReaderService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;

/**
 * FineController: /fines/* — danh sách phạt, form và xử lý thanh toán.
 * Độc giả chỉ xem/thanh toán phạt của chính mình.
 * Lưu ý: CONTRACT không có method lấy 1 phạt theo id nên form thanh toán
 * tìm phạt trong trang đầu của listAll (tối đa 200 bản ghi).
 */
@WebServlet("/fines/*")
public class FineController extends BaseController {

    private final FineService fineService = new FineService();
    private final ReaderService readerService = new ReaderService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!requireLogin(req, resp)) {
            return;
        }
        String action = pathInfo(req);
        if ("/pay".equals(action)) {
            showPayForm(req, resp);
        } else {
            showList(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!requireLogin(req, resp) || !checkCsrf(req, resp)) {
            return;
        }
        if ("/pay".equals(pathInfo(req))) {
            doPay(req, resp);
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void showList(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (hasRole(req, "READER")) {
            Integer readerId = currentReaderId(req);
            if (readerId == null) {
                req.setAttribute("error", "Chưa có hồ sơ độc giả gắn với tài khoản này.");
                req.setAttribute("pageTitle", "Phạt của tôi");
                forward(req, resp, "/views/reader/my-fines.jsp");
                return;
            }
            req.setAttribute("fines", fineService.listByReader(readerId));
            req.setAttribute("totalUnpaid", fineService.totalUnpaid(readerId));
            req.setAttribute("pageTitle", "Phạt của tôi");
            forward(req, resp, "/views/reader/my-fines.jsp");
        } else if (requireRole(req, resp, "ADMIN", "LIBRARIAN")) {
            int page = Math.max(1, parseInt(req.getParameter("page"), 1));
            String status = param(req, "status");
            PagedResult<Fine> result = fineService.listAll(status.isEmpty() ? null : status, page, 15);
            req.setAttribute("result", result);
            req.setAttribute("pageTitle", "Quản lý phạt");
            forward(req, resp, "/views/fines/list.jsp");
        }
    }

    private void showPayForm(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int fineId = parseInt(req.getParameter("fineId"), 0);
        Fine fine = findFine(fineId);
        if (fine == null) {
            flashError(req, "Không tìm thấy khoản phạt.");
            redirect(req, resp, "/fines/list");
            return;
        }
        if (hasRole(req, "READER")) {
            Integer readerId = currentReaderId(req);
            if (readerId == null || fine.getReaderId() != readerId) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền thanh toán khoản phạt này.");
                return;
            }
        }
        req.setAttribute("fine", fine);
        req.setAttribute("pageTitle", "Thanh toán phạt");
        forward(req, resp, "/views/fines/pay.jsp");
    }

    private void doPay(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int fineId = parseInt(req.getParameter("fineId"), 0);
        BigDecimal amount = parseBigDecimal(req.getParameter("amount"), BigDecimal.ZERO);
        String method = param(req, "paymentMethod");
        if (method.isEmpty()) {
            method = "CASH";
        }
        try {
            fineService.pay(fineId, amount, method, sessionUser(req).getId());
            flashSuccess(req, "Đã ghi nhận thanh toán phạt.");
        } catch (Exception e) {
            handleError(req, resp, e, "/fines/pay?fineId=" + fineId);
            return;
        }
        redirect(req, resp, "/fines/list");
    }

    private Fine findFine(int fineId) {
        try {
            return fineService.getFineById(fineId);
        } catch (Exception ignored) {
            // trả về null, controller sẽ báo không tìm thấy
            return null;
        }
    }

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
}
