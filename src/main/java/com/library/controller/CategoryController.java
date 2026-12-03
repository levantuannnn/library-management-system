package com.library.controller;

import com.library.model.Category;
import com.library.service.BookService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** CategoryController: /categories/* — danh sách + thêm/sửa/xóa thể loại. Chỉ ADMIN/LIBRARIAN. */
@WebServlet("/categories/*")
public class CategoryController extends BaseController {

    private final BookService bookService = new BookService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!requireRole(req, resp, "ADMIN", "LIBRARIAN")) {
            return;
        }
        Integer editId = parseIntOrNull(req.getParameter("editId"));
        if (editId != null) {
            for (Category c : bookService.listCategories()) {
                if (c.getId() == editId) {
                    req.setAttribute("editCategory", c);
                }
            }
        }
        req.setAttribute("categories", bookService.listCategories());
        req.setAttribute("pageTitle", "Quản lý thể loại");
        forward(req, resp, "/views/books/categories.jsp");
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
                    Category c = new Category();
                    c.setId(parseInt(req.getParameter("id"), 0));
                    c.setName(param(req, "name"));
                    c.setDescription(param(req, "description"));
                    bookService.saveCategory(c);
                    flashSuccess(req, "Đã lưu thể loại.");
                }
                case "/delete" -> {
                    bookService.deleteCategory(parseInt(req.getParameter("id"), 0));
                    flashSuccess(req, "Đã xóa thể loại.");
                }
                default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (Exception e) {
            handleError(req, resp, e, "/categories/list");
            return;
        }
        redirect(req, resp, "/categories/list");
    }
}
