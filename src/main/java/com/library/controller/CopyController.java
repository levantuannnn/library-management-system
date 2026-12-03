package com.library.controller;

import com.library.exception.AppException;
import com.library.model.BookCopy;
import com.library.service.BookService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * CopyController: /copies/* — xem bản sao của một sách, thêm bản sao,
 * cập nhật trạng thái bản sao (AVAILABLE/BORROWED/LOST/DAMAGED/MAINTENANCE).
 * Chỉ ADMIN/LIBRARIAN được thao tác.
 */
@WebServlet("/copies/*")
public class CopyController extends BaseController {

    private final BookService bookService = new BookService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!requireLogin(req, resp)) {
            return;
        }
        String action = pathInfo(req);
        int bookId = parseInt(req.getParameter("bookId"), 0);
        try {
            switch (action) {
                case "/create" -> {
                    if (!requireRole(req, resp, "ADMIN", "LIBRARIAN")) {
                        return;
                    }
                    req.setAttribute("bookDto", bookService.getDetail(bookId));
                    req.setAttribute("shelves", bookService.listShelves());
                    req.setAttribute("pageTitle", "Thêm bản sao");
                    forward(req, resp, "/views/books/copies.jsp");
                }
                default -> { // /list
                    req.setAttribute("bookDto", bookService.getDetail(bookId));
                    req.setAttribute("copies", bookService.listCopies(bookId));
                    req.setAttribute("shelves", bookService.listShelves());
                    req.setAttribute("pageTitle", "Bản sao của sách");
                    forward(req, resp, "/views/books/copies.jsp");
                }
            }
        } catch (AppException e) {
            handleError(req, resp, e, "/books/list");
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
            case "/update-status" -> doUpdateStatus(req, resp);
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void doCreate(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!requireRole(req, resp, "ADMIN", "LIBRARIAN")) {
            return;
        }
        int bookId = parseInt(req.getParameter("bookId"), 0);
        try {
            BookCopy copy = new BookCopy();
            copy.setCopyCode(param(req, "copyCode"));
            copy.setBarcode(param(req, "barcode"));
            copy.setBookId(bookId);
            copy.setShelfId(parseIntOrNull(req.getParameter("shelfId")));
            copy.setStatus(param(req, "status").isEmpty() ? "AVAILABLE" : param(req, "status"));
            copy.setConditionNote(param(req, "conditionNote"));
            copy.setAcquiredDate(parseDate(req.getParameter("acquiredDate")));
            bookService.addCopy(copy);
            flashSuccess(req, "Đã thêm bản sao mới.");
            redirect(req, resp, "/copies/list?bookId=" + bookId);
        } catch (Exception e) {
            handleError(req, resp, e, "/copies/list?bookId=" + bookId);
        }
    }

    private void doUpdateStatus(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!requireRole(req, resp, "ADMIN", "LIBRARIAN")) {
            return;
        }
        int copyId = parseInt(req.getParameter("copyId"), 0);
        int bookId = parseInt(req.getParameter("bookId"), 0);
        try {
            bookService.updateCopyStatus(copyId, param(req, "status"), param(req, "conditionNote"));
            flashSuccess(req, "Đã cập nhật trạng thái bản sao.");
        } catch (Exception e) {
            handleError(req, resp, e, "/copies/list?bookId=" + bookId);
            return;
        }
        redirect(req, resp, "/copies/list?bookId=" + bookId);
    }
}
