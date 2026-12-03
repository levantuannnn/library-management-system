package com.library.service;

import com.library.dao.BookDao;
import com.library.dto.BookDto;
import com.library.dto.PagedResult;
import com.library.model.Author;
import com.library.model.Category;
import com.library.model.Publisher;

import java.util.List;

/**
 * Catalog cho doc gia/khach tim sach (chi doc). Gom gon qua BookService
 * de tranh trung lap logic tim kiem.
 */
public class CatalogService {

    private final BookService bookService;

    public CatalogService() {
        this.bookService = new BookService();
    }

    public CatalogService(BookService bookService) {
        this.bookService = bookService;
    }

    public CatalogService(BookDao bookDao) {
        this.bookService = new BookService(bookDao, new com.library.dao.CategoryDao(),
                new com.library.dao.AuthorDao(), new com.library.dao.PublisherDao(),
                new com.library.dao.ShelfDao());
    }

    public PagedResult<BookDto> search(String kw, Integer catId, Integer authorId, Integer pubId,
                                       int page, int size, String sortBy) {
        return bookService.search(kw, catId, authorId, pubId, page, size, sortBy);
    }

    public BookDto getDetail(int bookId) {
        return bookService.getDetail(bookId);
    }

    public List<Category> listCategories() {
        return bookService.listCategories();
    }

    public List<Author> listAuthors() {
        return bookService.listAuthors();
    }

    public List<Publisher> listPublishers() {
        return bookService.listPublishers();
    }
}
