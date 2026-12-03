package com.library.controller;

import com.library.dto.BookDto;
import com.library.exception.AppException;
import com.library.model.Book;
import com.library.service.BookService;
import com.library.util.FileUploadUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * BookController: /books/* — list (tìm kiếm/lọc/phân trang), detail, create, edit, delete.
 * Chỉ ADMIN/LIBRARIAN được tạo/sửa/xóa; mọi độc giả đã đăng nhập đều xem được.
 */
@WebServlet("/books/*")
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 10 * 1024 * 1024)
public class BookController extends BaseController {

    private final BookService bookService = new BookService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!requireLogin(req, resp)) {
            return;
        }
        String action = pathInfo(req);
        switch (action) {
            case "/detail" -> showDetail(req, resp);
            case "/create" -> {
                if (!requireRole(req, resp, "ADMIN", "LIBRARIAN")) {
                    return;
                }
                loadFormData(req);
                req.setAttribute("pageTitle", "Thêm sách mới");
                forward(req, resp, "/views/books/form.jsp");
            }
            case "/edit" -> {
                if (!requireRole(req, resp, "ADMIN", "LIBRARIAN")) {
                    return;
                }
                int id = parseInt(req.getParameter("id"), 0);
                try {
                    BookDto dto = bookService.getDetail(id);
                    loadFormData(req);
                    req.setAttribute("bookDto", dto);
                    req.setAttribute("book", dto.getBook());
                    req.setAttribute("pageTitle", "Sửa sách");
                    forward(req, resp, "/views/books/form.jsp");
                } catch (AppException e) {
                    handleError(req, resp, e, "/books/list");
                }
            }
            default -> showList(req, resp); // "", "/", "/list"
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
            case "/edit" -> doEdit(req, resp);
            case "/delete" -> doDelete(req, resp);
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void showList(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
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
        req.setAttribute("pageTitle", "Danh sách sách");
        forward(req, resp, "/views/books/list.jsp");
    }

    private void showDetail(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int id = parseInt(req.getParameter("id"), 0);
        try {
            BookDto dto = bookService.getDetail(id);
            req.setAttribute("bookDto", dto);
            req.setAttribute("book", dto.getBook());
            req.setAttribute("copies", bookService.listCopies(id));
            req.setAttribute("pageTitle", dto.getBook().getTitle());
            forward(req, resp, "/views/books/detail.jsp");
        } catch (AppException e) {
            handleError(req, resp, e, "/books/list");
        }
    }

    private void doCreate(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!requireRole(req, resp, "ADMIN", "LIBRARIAN")) {
            return;
        }
        try {
            Book book = bindBook(req, 0);
            int id = bookService.createBook(book, parseAuthorIds(req));
            flashSuccess(req, "Đã thêm sách mới.");
            redirect(req, resp, "/books/detail?id=" + id);
        } catch (Exception e) {
            loadFormData(req);
            req.setAttribute("error", errorMessage(e));
            req.setAttribute("pageTitle", "Thêm sách mới");
            forward(req, resp, "/views/books/form.jsp");
        }
    }

    private void doEdit(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!requireRole(req, resp, "ADMIN", "LIBRARIAN")) {
            return;
        }
        int id = parseInt(req.getParameter("id"), 0);
        try {
            Book book = bindBook(req, id);
            bookService.updateBook(book, parseAuthorIds(req));
            flashSuccess(req, "Đã cập nhật sách.");
            redirect(req, resp, "/books/detail?id=" + id);
        } catch (Exception e) {
            loadFormData(req);
            req.setAttribute("error", errorMessage(e));
            try {
                BookDto dto = bookService.getDetail(id);
                req.setAttribute("bookDto", dto);
                req.setAttribute("book", dto.getBook());
            } catch (Exception ignored) {
                // giữ form với dữ liệu đã nhập
            }
            req.setAttribute("pageTitle", "Sửa sách");
            forward(req, resp, "/views/books/form.jsp");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!requireRole(req, resp, "ADMIN", "LIBRARIAN")) {
            return;
        }
        int id = parseInt(req.getParameter("id"), 0);
        try {
            bookService.softDeleteBook(id);
            flashSuccess(req, "Đã xóa sách (xóa mềm, giữ lại lịch sử mượn/trả).");
        } catch (Exception e) {
            handleError(req, resp, e, "/books/list");
            return;
        }
        redirect(req, resp, "/books/list");
    }

    private Book bindBook(HttpServletRequest req, int id) throws Exception {
        Book book = new Book();
        book.setId(id);
        book.setIsbn(param(req, "isbn"));
        book.setTitle(param(req, "title"));
        book.setCategoryId(parseIntOrNull(req.getParameter("categoryId")));
        book.setPublisherId(parseIntOrNull(req.getParameter("publisherId")));
        book.setPublishedYear(parseIntOrNull(req.getParameter("publishedYear")));
        book.setLanguage(param(req, "language").isEmpty() ? "vi" : param(req, "language"));
        book.setPages(parseIntOrNull(req.getParameter("pages")));
        book.setDescription(param(req, "description"));
        book.setStatus(param(req, "status").isEmpty() ? "ACTIVE" : param(req, "status"));
        String existingCover = param(req, "existingCoverImage");
        if (!existingCover.isEmpty()) {
            book.setCoverImage(existingCover);
        }
        try {
            Part part = req.getPart("coverImage");
            if (part != null && part.getSize() > 0) {
                String uploadDir = getServletContext().getRealPath("/assets/images/covers");
                if (uploadDir != null) {
                    String saved = FileUploadUtil.saveCoverImage(part, uploadDir);
                    if (saved != null && !saved.isEmpty()) {
                        book.setCoverImage(saved.contains("/") ? saved : "assets/images/covers/" + saved);
                    }
                }
            }
        } catch (ServletException | IOException ignored) {
            // form không multipart: bỏ qua upload ảnh
        }
        return book;
    }

    private List<Integer> parseAuthorIds(HttpServletRequest req) {
        List<Integer> ids = new ArrayList<>();
        String[] raw = req.getParameterValues("authorIds");
        if (raw != null) {
            for (String s : raw) {
                try {
                    ids.add(Integer.parseInt(s));
                } catch (NumberFormatException ignored) {
                    // bỏ qua giá trị không hợp lệ
                }
            }
        }
        return ids;
    }

    private void loadFormData(HttpServletRequest req) {
        req.setAttribute("categories", bookService.listCategories());
        req.setAttribute("authors", bookService.listAuthors());
        req.setAttribute("publishers", bookService.listPublishers());
    }

    private String emptyToNull(String value) {
        return value == null || value.isEmpty() ? null : value;
    }

    private String errorMessage(Exception e) {
        return e instanceof AppException ? e.getMessage() : "Đã xảy ra lỗi hệ thống. Vui lòng thử lại sau.";
    }
}
