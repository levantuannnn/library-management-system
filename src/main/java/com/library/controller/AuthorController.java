package com.library.controller;

import com.library.model.Author;
import com.library.service.BookService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** AuthorController: /authors/* — danh sách + thêm/sửa/xóa tác giả. Chỉ ADMIN/LIBRARIAN. */
@WebServlet("/authors/*")
public class AuthorController extends BaseController {

    private final BookService bookService = new BookService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!requireRole(req, resp, "ADMIN", "LIBRARIAN")) {
            return;
        }
        Integer editId = parseIntOrNull(req.getParameter("editId"));
        if (editId != null) {
            for (Author a : bookService.listAuthors()) {
                if (a.getId() == editId) {
                    req.setAttribute("editAuthor", a);
                }
            }
        }
        req.setAttribute("authors", bookService.listAuthors());
        req.setAttribute("pageTitle", "Quản lý tác giả");
        forward(req, resp, "/views/books/authors.jsp");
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
                    Author a = new Author();
                    a.setId(parseInt(req.getParameter("id"), 0));
                    a.setName(param(req, "name"));
                    a.setBio(param(req, "bio"));
                    a.setBirthYear(parseIntOrNull(req.getParameter("birthYear")));
                    bookService.saveAuthor(a);
                    flashSuccess(req, "Đã lưu tác giả.");
                }
                case "/delete" -> {
                    bookService.deleteAuthor(parseInt(req.getParameter("id"), 0));
                    flashSuccess(req, "Đã xóa tác giả.");
                }
                default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (Exception e) {
            handleError(req, resp, e, "/authors/list");
            return;
        }
        redirect(req, resp, "/authors/list");
    }
}
