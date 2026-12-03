package com.library.controller;

import com.library.model.Publisher;
import com.library.service.BookService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** PublisherController: /publishers/* — danh sách + thêm/sửa/xóa nhà xuất bản. Chỉ ADMIN/LIBRARIAN. */
@WebServlet("/publishers/*")
public class PublisherController extends BaseController {

    private final BookService bookService = new BookService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!requireRole(req, resp, "ADMIN", "LIBRARIAN")) {
            return;
        }
        Integer editId = parseIntOrNull(req.getParameter("editId"));
        if (editId != null) {
            for (Publisher p : bookService.listPublishers()) {
                if (p.getId() == editId) {
                    req.setAttribute("editPublisher", p);
                }
            }
        }
        req.setAttribute("publishers", bookService.listPublishers());
        req.setAttribute("pageTitle", "Quản lý nhà xuất bản");
        forward(req, resp, "/views/books/publishers.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!requireRole(req, resp, "ADMIN", "LIBRARIAN") || !checkCsrf(req, resp)) {
            return;
        }
        String action = pathInfo(req);
        try {
            switch (action) {
                case "/create", "/edit" -> {
                    Publisher p = new Publisher();
                    p.setId(parseInt(req.getParameter("id"), 0));
                    p.setName(param(req, "name"));
                    p.setAddress(param(req, "address"));
                    p.setPhone(param(req, "phone"));
                    p.setEmail(param(req, "email"));
                    bookService.savePublisher(p);
                    flashSuccess(req, "Đã lưu nhà xuất bản.");
                }
                case "/delete" -> {
                    bookService.deletePublisher(parseInt(req.getParameter("id"), 0));
                    flashSuccess(req, "Đã xóa nhà xuất bản.");
                }
                default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (Exception e) {
            handleError(req, resp, e, "/publishers/list");
            return;
        }
        redirect(req, resp, "/publishers/list");
    }
}
