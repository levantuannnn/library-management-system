package com.library.controller;

import com.library.dto.BookDto;
import com.library.exception.AppException;
import com.library.model.Reader;
import com.library.model.User;
import com.library.service.BookService;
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
 * CatalogController: /catalog/* — tìm sách và gửi yêu cầu mượn cho độc giả.
 */
@WebServlet("/catalog/*")
public class CatalogController extends BaseController {

    private final BookService bookService = new BookService();
    private final BorrowService borrowService = new BorrowService();
    private final ReaderService readerService = new ReaderService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!requireLogin(req, resp)) {
            return;
        }
        String action = pathInfo(req);
        if ("/detail".equals(action)) {
            int id = parseInt(req.getParameter("id"), 0);
            try {
                BookDto dto = bookService.getDetail(id);
                req.setAttribute("bookDto", dto);
                req.setAttribute("book", dto.getBook());
                req.setAttribute("copies", bookService.listCopies(id));
                req.setAttribute("pageTitle", dto.getBook().getTitle());
                forward(req, resp, "/views/reader/book-detail.jsp");
            } catch (AppException e) {
                handleError(req, resp, e, "/catalog");
            }
            return;
        }
        int page = Math.max(1, parseInt(req.getParameter("page"), 1));
        req.setAttribute("result", bookService.search(
                emptyToNull(param(req, "q")),
                parseIntOrNull(req.getParameter("categoryId")),
                parseIntOrNull(req.getParameter("authorId")),
                parseIntOrNull(req.getParameter("publisherId")),
                page, 12, emptyToNull(param(req, "sortBy"))));
        req.setAttribute("categories", bookService.listCategories());
        req.setAttribute("authors", bookService.listAuthors());
        req.setAttribute("publishers", bookService.listPublishers());
        req.setAttribute("pageTitle", "Tra cứu sách");
        forward(req, resp, "/views/reader/catalog.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!requireLogin(req, resp) || !checkCsrf(req, resp)) {
            return;
        }
        if (!"/request".equals(pathInfo(req))) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        User user = sessionUser(req);
        Integer readerId = null;
        try {
            Reader reader = readerService.getByUserId(user.getId());
            readerId = reader == null ? null : reader.getId();
        } catch (Exception ignored) {
            // readerId giữ null -> báo lỗi bên dưới
        }
        if (readerId == null) {
            flashError(req, "Chưa có hồ sơ độc giả gắn với tài khoản này. Vui lòng liên hệ thủ thư.");
            redirect(req, resp, "/catalog");
            return;
        }
        List<Integer> copyIds = new ArrayList<>();
        String[] values = req.getParameterValues("copyIds");
        if (values != null) {
            for (String v : values) {
                try {
                    copyIds.add(Integer.parseInt(v.trim()));
                } catch (NumberFormatException ignored) {
                    // bỏ qua
                }
            }
        }
        if (copyIds.isEmpty()) {
            flashError(req, "Vui lòng chọn ít nhất một bản sao còn trống để mượn.");
            redirect(req, resp, "/catalog/detail?id=" + param(req, "bookId"));
            return;
        }
        try {
            var created = borrowService.createRequest(readerId, copyIds, param(req, "notes"));
            flashSuccess(req, "Đã gửi yêu cầu mượn " + created.getRequestCode() + ". Vui lòng chờ thủ thư duyệt.");
            redirect(req, resp, "/borrow/list");
        } catch (Exception e) {
            handleError(req, resp, e, "/catalog/detail?id=" + param(req, "bookId"));
        }
    }

    private String emptyToNull(String value) {
        return value == null || value.isEmpty() ? null : value;
    }
}
