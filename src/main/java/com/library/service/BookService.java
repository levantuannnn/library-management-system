package com.library.service;

import com.library.dao.AuditLogDao;
import com.library.dao.AuthorDao;
import com.library.dao.BookDao;
import com.library.dao.CategoryDao;
import com.library.dao.PublisherDao;
import com.library.dao.ShelfDao;
import com.library.dto.BookDto;
import com.library.dto.PagedResult;
import com.library.exception.BusinessException;
import com.library.exception.NotFoundException;
import com.library.exception.ValidationException;
import com.library.model.AuditLog;
import com.library.model.Author;
import com.library.model.Book;
import com.library.model.BookCopy;
import com.library.model.Category;
import com.library.model.Publisher;
import com.library.model.Shelf;
import com.library.util.DbUtil;
import com.library.validation.BookValidator;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

/** Quan ly sach, ban sao va danh muc (category/author/publisher/shelf). */
public class BookService {

    private final BookDao bookDao;
    private final CategoryDao categoryDao;
    private final AuthorDao authorDao;
    private final PublisherDao publisherDao;
    private final ShelfDao shelfDao;
    private final AuditLogDao auditLogDao;

    public BookService() {
        this(new BookDao(), new CategoryDao(), new AuthorDao(), new PublisherDao(), new ShelfDao());
    }

    public BookService(BookDao bookDao, CategoryDao categoryDao, AuthorDao authorDao,
                       PublisherDao publisherDao, ShelfDao shelfDao) {
        this.bookDao = bookDao;
        this.categoryDao = categoryDao;
        this.authorDao = authorDao;
        this.publisherDao = publisherDao;
        this.shelfDao = shelfDao;
        this.auditLogDao = new AuditLogDao();
    }

    public PagedResult<BookDto> search(String kw, Integer catId, Integer authorId, Integer pubId,
                                       int page, int size, String sortBy) {
        return bookDao.search(kw, catId, authorId, pubId, page, size, sortBy);
    }

    public BookDto getDetail(int bookId) {
        Book book = bookDao.findById(bookId);
        if (book == null) {
            throw new NotFoundException("Khong tim thay sach id=" + bookId);
        }
        BookDto dto = new BookDto();
        dto.setBook(book);
        if (book.getCategoryId() != null) {
            Category c = categoryDao.findById(book.getCategoryId());
            dto.setCategoryName(c == null ? null : c.getName());
        }
        if (book.getPublisherId() != null) {
            Publisher p = publisherDao.findById(book.getPublisherId());
            dto.setPublisherName(p == null ? null : p.getName());
        }
        dto.setAuthorNames(bookDao.findAuthorNamesByBook(bookId));
        dto.setAvailableCopies(book.getAvailableCopies());
        return dto;
    }

    public int createBook(Book b, List<Integer> authorIds) {
        BookValidator.validate(b);
        if (bookDao.findByIsbn(b.getIsbn()) != null) {
            throw new BusinessException("ISBN da ton tai: " + b.getIsbn());
        }
        if (b.getTotalCopies() < 0) {
            b.setTotalCopies(0);
        }
        b.setAvailableCopies(b.getTotalCopies());
        Connection conn = null;
        try {
            conn = DbUtil.getConnection();
            conn.setAutoCommit(false);
            int id = bookDao.insert(conn, b);
            bookDao.setBookAuthors(conn, id, authorIds);
            auditLogDao.insert(conn, new AuditLog(null, "CREATE_BOOK", "books", id,
                    "Them sach: " + b.getTitle()));
            conn.commit();
            return id;
        } catch (SQLException e) {
            DbUtil.rollbackQuietly(conn);
            throw new BusinessException("Loi tao sach: " + e.getMessage(), e);
        } finally {
            DbUtil.closeQuietly(conn);
        }
    }

    public void updateBook(Book b, List<Integer> authorIds) {
        BookValidator.validate(b);
        Book existing = bookDao.findById(b.getId());
        if (existing == null) {
            throw new NotFoundException("Khong tim thay sach id=" + b.getId());
        }
        Book sameIsbn = bookDao.findByIsbn(b.getIsbn());
        if (sameIsbn != null && sameIsbn.getId() != b.getId()) {
            throw new BusinessException("ISBN da ton tai: " + b.getIsbn());
        }
        // Giu nguyen so luong kho hien co neu form khong gui (total/available truyen len tu form);
        // neu total moi nho hon so ban sao dang duoc muon thi chan.
        int borrowed = existing.getTotalCopies() - existing.getAvailableCopies();
        if (b.getTotalCopies() < borrowed) {
            throw new BusinessException("Tong so ban sao khong duoc nho hon so ban sao dang duoc muon (" + borrowed + ")");
        }
        b.setAvailableCopies(b.getTotalCopies() - borrowed);
        Connection conn = null;
        try {
            conn = DbUtil.getConnection();
            conn.setAutoCommit(false);
            bookDao.update(conn, b);
            bookDao.setBookAuthors(conn, b.getId(), authorIds);
            auditLogDao.insert(conn, new AuditLog(null, "UPDATE_BOOK", "books", b.getId(),
                    "Cap nhat sach: " + b.getTitle()));
            conn.commit();
        } catch (SQLException e) {
            DbUtil.rollbackQuietly(conn);
            throw new BusinessException("Loi cap nhat sach: " + e.getMessage(), e);
        } finally {
            DbUtil.closeQuietly(conn);
        }
    }

    public void softDeleteBook(int bookId) {
        Book book = bookDao.findById(bookId);
        if (book == null) {
            throw new NotFoundException("Khong tim thay sach id=" + bookId);
        }
        // BR-XOA-01: xoa mem sach, khong xoa lich su muon/tra/phat lien quan.
        bookDao.softDelete(bookId);
    }

    public List<BookCopy> listCopies(int bookId) {
        if (bookDao.findById(bookId) == null) {
            throw new NotFoundException("Khong tim thay sach id=" + bookId);
        }
        return bookDao.findCopiesByBook(bookId);
    }

    public int addCopy(BookCopy copy) {
        if (copy == null || copy.getBookId() <= 0) {
            throw new ValidationException("Ban sao phai thuoc ve 1 dau sach");
        }
        Book book = bookDao.findById(copy.getBookId());
        if (book == null) {
            throw new NotFoundException("Khong tim thay sach id=" + copy.getBookId());
        }
        if (copy.getCopyCode() == null || copy.getCopyCode().isBlank()) {
            copy.setCopyCode("BC-" + copy.getBookId() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        if (copy.getBarcode() == null || copy.getBarcode().isBlank()) {
            copy.setBarcode(UUID.randomUUID().toString().replace("-", "").substring(0, 13));
        }
        if (bookDao.findCopyByBarcode(copy.getBarcode()) != null) {
            throw new BusinessException("Barcode da ton tai: " + copy.getBarcode());
        }
        if (copy.getStatus() == null) {
            copy.setStatus("AVAILABLE");
        }
        Connection conn = null;
        try {
            conn = DbUtil.getConnection();
            conn.setAutoCommit(false);
            int id = bookDao.insertCopy(conn, copy);
            // BR-KHO-01: tang kho cung transaction voi them ban sao.
            bookDao.adjustCopies(conn, copy.getBookId(), 1, "AVAILABLE".equals(copy.getStatus()) ? 1 : 0);
            conn.commit();
            return id;
        } catch (SQLException e) {
            DbUtil.rollbackQuietly(conn);
            throw new BusinessException("Loi them ban sao: " + e.getMessage(), e);
        } finally {
            DbUtil.closeQuietly(conn);
        }
    }

    public void updateCopyStatus(int copyId, String status, String note) {
        if (status == null || status.isBlank()) {
            throw new ValidationException("Trang thai ban sao khong duoc trong");
        }
        BookCopy copy = bookDao.findCopyById(copyId);
        if (copy == null) {
            throw new NotFoundException("Khong tim thay ban sao id=" + copyId);
        }
        String oldStatus = copy.getStatus();
        Connection conn = null;
        try {
            conn = DbUtil.getConnection();
            conn.setAutoCommit(false);
            copy.setStatus(status);
            copy.setConditionNote(note);
            bookDao.updateCopy(conn, copy);
            // Chi dieu chinh available khi trang thai AVAILABLE thay doi.
            if ("AVAILABLE".equals(oldStatus) && !"AVAILABLE".equals(status)) {
                bookDao.updateAvailableCopies(conn, copy.getBookId(), -1);
            } else if (!"AVAILABLE".equals(oldStatus) && "AVAILABLE".equals(status)) {
                bookDao.updateAvailableCopies(conn, copy.getBookId(), 1);
            }
            conn.commit();
        } catch (SQLException e) {
            DbUtil.rollbackQuietly(conn);
            throw new BusinessException("Loi cap nhat trang thai ban sao: " + e.getMessage(), e);
        } finally {
            DbUtil.closeQuietly(conn);
        }
    }

    // ---- Danh muc ----

    public List<Category> listCategories() {
        return categoryDao.findAll();
    }

    public int saveCategory(Category category) {
        if (category == null || category.getName() == null || category.getName().isBlank()) {
            throw new ValidationException("Ten danh muc khong duoc trong");
        }
        if (category.getId() > 0) {
            categoryDao.update(category);
            return category.getId();
        }
        return categoryDao.insert(category);
    }

    public void deleteCategory(int id) {
        if (categoryDao.findById(id) == null) {
            throw new NotFoundException("Khong tim thay danh muc id=" + id);
        }
        categoryDao.softDelete(id);
    }

    public List<Author> listAuthors() {
        return authorDao.findAll();
    }

    public int saveAuthor(Author author) {
        if (author == null || author.getName() == null || author.getName().isBlank()) {
            throw new ValidationException("Ten tac gia khong duoc trong");
        }
        if (author.getId() > 0) {
            authorDao.update(author);
            return author.getId();
        }
        return authorDao.insert(author);
    }

    public void deleteAuthor(int id) {
        if (authorDao.findById(id) == null) {
            throw new NotFoundException("Khong tim thay tac gia id=" + id);
        }
        authorDao.softDelete(id);
    }

    public List<Publisher> listPublishers() {
        return publisherDao.findAll();
    }

    public int savePublisher(Publisher publisher) {
        if (publisher == null || publisher.getName() == null || publisher.getName().isBlank()) {
            throw new ValidationException("Ten NXB khong duoc trong");
        }
        if (publisher.getEmail() != null && !publisher.getEmail().isBlank()
                && !com.library.util.ValidationUtil.isValidEmail(publisher.getEmail())) {
            throw new ValidationException("Email NXB khong dung dinh dang");
        }
        if (publisher.getId() > 0) {
            publisherDao.update(publisher);
            return publisher.getId();
        }
        return publisherDao.insert(publisher);
    }

    public void deletePublisher(int id) {
        if (publisherDao.findById(id) == null) {
            throw new NotFoundException("Khong tim thay NXB id=" + id);
        }
        publisherDao.softDelete(id);
    }

    public List<Shelf> listShelves() {
        return shelfDao.findAll();
    }

    public int saveShelf(Shelf shelf) {
        if (shelf == null || shelf.getCode() == null || shelf.getCode().isBlank()) {
            throw new ValidationException("Ma ke sach khong duoc trong");
        }
        if (shelf.getName() == null || shelf.getName().isBlank()) {
            throw new ValidationException("Ten ke sach khong duoc trong");
        }
        if (shelf.getId() > 0) {
            shelfDao.update(shelf);
            return shelf.getId();
        }
        return shelfDao.insert(shelf);
    }
}
