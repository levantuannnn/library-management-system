package com.library.controller;

import com.library.model.Shelf;
import com.library.service.BookService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * ShelfController: /shelves/* — danh sách + thêm/sửa kệ sách. Chỉ ADMIN/LIBRARIAN.
 * Lưu ý: CONTRACT không có method xóa kệ trong BookService nên giao diện không có nút xóa.
 */
@WebServlet("/shelves/*")
public class ShelfController extends BaseController {

    private final BookService bookService = new BookService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!requireRole(req, resp, "ADMIN", "LIBRARIAN")) {
            return;
        }
        Integer editId = parseIntOrNull(req.getParameter("editId"));
        if (editId != null) {
            for (Shelf s : bookService.listShelves()) {
                if (s.getId() == editId) {
                    req.setAttribute("editShelf", s);
                }
            }
        }
        req.setAttribute("shelves", bookService.listShelves());
        req.setAttribute("pageTitle", "Quản lý kệ sách");
        forward(req, resp, "/views/books/shelves.jsp");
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
                    Shelf s = new Shelf();
                    s.setId(parseInt(req.getParameter("id"), 0));
                    s.setCode(param(req, "code"));
                    s.setName(param(req, "name"));
                    s.setLocation(param(req, "location"));
                    s.setCapacity(parseInt(req.getParameter("capacity"), 100));
                    bookService.saveShelf(s);
                    flashSuccess(req, "Đã lưu kệ sách.");
                }
                default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (Exception e) {
            handleError(req, resp, e, "/shelves/list");
            return;
        }
        redirect(req, resp, "/shelves/list");
    }
}
