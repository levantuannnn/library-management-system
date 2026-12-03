package com.library.controller;

import com.library.dto.PagedResult;
import com.library.exception.AppException;
import com.library.model.BorrowRequest;
import com.library.model.Reader;
import com.library.model.User;
import com.library.service.BorrowService;
import com.library.service.ReaderService;
import com.library.service.ReturnService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ReturnController: /return/* — danh sách phiếu đang mượn, form trả sách,
 * trả một phần (returnCopies) và trả toàn bộ (returnAll). Chỉ ADMIN/LIBRARIAN
 * xác nhận trả sách; độc giả xem phiếu của mình.
 */
@WebServlet("/return/*")
public class ReturnController extends BaseController {

    private final ReturnService returnService = new ReturnService();
    private final BorrowService borrowService = new BorrowService();
    private final ReaderService readerService = new ReaderService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!requireLogin(req, resp)) {
            return;
        }
        String action = pathInfo(req);
        switch (action) {
            case "/form" -> showForm(req, resp);
            case "/list" -> showList(req, resp);
            default -> { // trang trả nhanh của thủ thư
                if (!requireRole(req, resp, "ADMIN", "LIBRARIAN")) {
                    return;
                }
                req.setAttribute("pageTitle", "Trả sách");
                forward(req, resp, "/views/librarian/return.jsp");
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!requireLogin(req, resp) || !checkCsrf(req, resp)) {
            return;
        }
        if (!requireRole(req, resp, "ADMIN", "LIBRARIAN")) {
            return;
        }
        String action = pathInfo(req);
        switch (action) {
            case "/submit" -> doReturnCopies(req, resp);
            case "/return-all" -> doReturnAll(req, resp);
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void showList(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int page = Math.max(1, parseInt(req.getParameter("page"), 1));
        String status = param(req, "status");
        PagedResult<BorrowRequest> result;
        if (hasRole(req, "READER")) {
            Integer readerId = currentReaderId(req);
            result = readerId == null
                    ? new PagedResult<>(List.of(), page, 15, 0, 0)
                    : borrowService.listRequests(status.isEmpty() ? "BORROWED" : status, readerId, page, 15);
        } else {
            result = borrowService.listRequests(status.isEmpty() ? "BORROWED" : status, null, page, 15);
        }
        req.setAttribute("result", result);
        req.setAttribute("pageTitle", "Danh sách trả sách");
        forward(req, resp, "/views/return/list.jsp");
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

    private void showForm(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!requireRole(req, resp, "ADMIN", "LIBRARIAN")) {
            return;
        }
        int requestId = parseInt(req.getParameter("requestId"), 0);
        try {
            BorrowRequest request = borrowService.getRequestDetail(requestId);
            req.setAttribute("borrow", request);
            req.setAttribute("details", borrowService.listDetails(requestId));
            req.setAttribute("pageTitle", "Trả sách — phiếu " + request.getRequestCode());
            forward(req, resp, "/views/return/form.jsp");
        } catch (AppException e) {
            handleError(req, resp, e, "/return/list");
        }
    }

    private void doReturnCopies(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int requestId = parseInt(req.getParameter("requestId"), 0);
        User user = sessionUser(req);
        List<Integer> detailIds = parseDetailIds(req);
        if (detailIds.isEmpty()) {
            flashError(req, "Vui lòng nhập ít nhất một mã chi tiết phiếu (borrow_detail id) cần trả.");
            redirect(req, resp, "/return/form?requestId=" + requestId);
            return;
        }
        Map<Integer, String> conditions = new HashMap<>();
        String defaultCondition = param(req, "condition");
        if (defaultCondition.isEmpty()) {
            defaultCondition = "GOOD";
        }
        for (Integer detailId : detailIds) {
            String perDetail = param(req, "condition_" + detailId);
            conditions.put(detailId, perDetail.isEmpty() ? defaultCondition : perDetail);
        }
        try {
            returnService.returnCopies(requestId, detailIds, user.getId(), conditions);
            flashSuccess(req, "Đã ghi nhận trả sách. Phí quá hạn (nếu có) đã được tính.");
        } catch (Exception e) {
            handleError(req, resp, e, "/return/form?requestId=" + requestId);
            return;
        }
        redirect(req, resp, "/borrow/detail?id=" + requestId);
    }

    private void doReturnAll(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int requestId = parseInt(req.getParameter("requestId"), 0);
        try {
            returnService.returnAll(requestId, sessionUser(req).getId());
            flashSuccess(req, "Đã trả toàn bộ sách của phiếu.");
        } catch (Exception e) {
            handleError(req, resp, e, "/borrow/detail?id=" + requestId);
            return;
        }
        redirect(req, resp, "/borrow/detail?id=" + requestId);
    }

    private List<Integer> parseDetailIds(HttpServletRequest req) {
        List<Integer> ids = new ArrayList<>();
        String[] values = req.getParameterValues("detailIds");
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
