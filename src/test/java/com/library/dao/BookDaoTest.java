package com.library.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.library.dto.PagedResult;
import com.library.model.Book;
import com.library.model.BookCopy;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Integration test cho {@link BookDao} — theo CONTRACT mục 5.
 *
 * <p>Chạy với MySQL thật (xem {@link DatabaseTestSupport}); không có DB thì
 * test bị skip, không fail. Mọi fixture đều dùng ISBN/mã riêng
 * ({@code 9789990000017}...) và được dọn ở {@code @BeforeEach}/{@code @AfterEach}
 * nên chạy lặp không dính dữ liệu cũ. {@code category_id}/{@code publisher_id}
 * để null để không phụ thuộc seed có nạp hay chưa.
 */
@DisplayName("BookDao — integration test (MySQL)")
class BookDaoTest {

    private static final String TEST_ISBN = "9789990000017";
    private static final String TEST_ISBN_2 = "9789990000024";
    private static final String TEST_COPY_CODE = "QATEST0001";
    private static final String TEST_BARCODE = "QATESTBAR0001";

    private final BookDao bookDao = new BookDao();

    @BeforeEach
    void setUp() throws SQLException {
        DatabaseTestSupport.assumeDatabaseAvailable();
        cleanUp();
    }

    @AfterEach
    void tearDown() throws SQLException {
        if (DatabaseTestSupport.isDatabaseAvailable()) {
            cleanUp();
        }
    }

    private void cleanUp() throws SQLException {
        DatabaseTestSupport.executeSql(
                "DELETE bc FROM book_copies bc JOIN books b ON bc.book_id = b.id WHERE b.isbn IN (?, ?)",
                TEST_ISBN, TEST_ISBN_2);
        DatabaseTestSupport.executeSql(
                "DELETE FROM books WHERE isbn IN (?, ?)", TEST_ISBN, TEST_ISBN_2);
    }

    private Book newTestBook(String isbn, String title) {
        Book book = new Book();
        book.setIsbn(isbn);
        book.setTitle(title);
        book.setCategoryId(null);
        book.setPublisherId(null);
        book.setPublishedYear(2024);
        book.setLanguage("vi");
        book.setPages(200);
        book.setDescription("Sách tạo bởi BookDaoTest");
        book.setTotalCopies(1);
        book.setAvailableCopies(1);
        book.setStatus("ACTIVE");
        return book;
    }

    private BookCopy newTestCopy(int bookId) {
        BookCopy copy = new BookCopy();
        copy.setCopyCode(TEST_COPY_CODE);
        copy.setBarcode(TEST_BARCODE);
        copy.setBookId(bookId);
        copy.setShelfId(null);
        copy.setStatus("AVAILABLE");
        copy.setConditionNote(null);
        return copy;
    }

    @Test
    @DisplayName("insert() trả id > 0; findById() đọc lại đúng sách")
    void insertAndFindById() throws SQLException {
        int id = bookDao.insert(newTestBook(TEST_ISBN, "Sách Test QA 01"));

        assertTrue(id > 0, "insert phải trả về id sinh ra");
        Book found = bookDao.findById(id);
        assertNotNull(found);
        assertEquals(TEST_ISBN, found.getIsbn());
        assertEquals("Sách Test QA 01", found.getTitle());
        assertEquals(1, found.getAvailableCopies());
    }

    @Test
    @DisplayName("findByIsbn() tìm đúng sách; ISBN lạ trả null")
    void findByIsbn() throws SQLException {
        bookDao.insert(newTestBook(TEST_ISBN, "Sách Test QA 01"));

        Book found = bookDao.findByIsbn(TEST_ISBN);
        assertNotNull(found);
        assertEquals(TEST_ISBN, found.getIsbn());

        // Giả định: DAO trả null khi không tìm thấy (chuẩn DAO theo CONTRACT).
        assertNull(bookDao.findByIsbn("9789990000099"),
                "ISBN không tồn tại phải trả null, không ném lỗi");
    }

    @Test
    @DisplayName("update() đổi tiêu đề; đọc lại thấy giá trị mới")
    void updateBook() throws SQLException {
        int id = bookDao.insert(newTestBook(TEST_ISBN, "Tiêu đề cũ"));
        Book book = bookDao.findById(id);
        book.setTitle("Tiêu đề mới");

        assertTrue(bookDao.update(book));
        assertEquals("Tiêu đề mới", bookDao.findById(id).getTitle());
    }

    @Test
    @DisplayName("search(): tìm theo từ khóa tiêu đề, có phân trang (PagedResult)")
    void searchByKeywordWithPagination() throws SQLException {
        bookDao.insert(newTestBook(TEST_ISBN, "Sách Test QA Từ Khóa Chung"));
        bookDao.insert(newTestBook(TEST_ISBN_2, "Sách Test QA Từ Khóa Chung 2"));

        PagedResult<?> result = bookDao.search("Từ Khóa Chung", null, null, null, 1, 10, "title");

        assertNotNull(result);
        assertEquals(1, result.getPage());
        assertEquals(10, result.getPageSize());
        assertTrue(result.getTotalItems() >= 2, "phải tìm thấy ít nhất 2 sách vừa chèn");
        assertEquals(2, result.getItems().size());
    }

    @Test
    @DisplayName("search(): từ khóa không khớp trả về rỗng, không lỗi")
    void searchNoMatchReturnsEmpty() throws SQLException {
        PagedResult<?> result = bookDao.search("ZZZ-KHONG-CO-SACH-NAY", null, null, null, 1, 10, "title");

        assertNotNull(result);
        assertEquals(0, result.getTotalItems());
        assertTrue(result.getItems().isEmpty());
    }

    @Test
    @DisplayName("Bản sao: insertCopy/findCopyById/findCopiesByBook/updateCopy")
    void copyCrud() throws SQLException {
        int bookId = bookDao.insert(newTestBook(TEST_ISBN, "Sách Test QA 01"));
        int copyId = bookDao.insertCopy(newTestCopy(bookId));

        assertTrue(copyId > 0);
        BookCopy copy = bookDao.findCopyById(copyId);
        assertNotNull(copy);
        assertEquals(TEST_COPY_CODE, copy.getCopyCode());
        assertEquals("AVAILABLE", copy.getStatus());

        List<BookCopy> copies = bookDao.findCopiesByBook(bookId);
        assertEquals(1, copies.size());

        copy.setStatus("MAINTENANCE");
        copy.setConditionNote("Đang bảo trì — test");
        assertTrue(bookDao.updateCopy(copy));
        assertEquals("MAINTENANCE", bookDao.findCopyById(copyId).getStatus());
    }

    @Test
    @DisplayName("updateAvailableCopies(conn, bookId, delta) trừ đúng số lượng trong transaction")
    void updateAvailableCopiesInTransaction() throws SQLException {
        int bookId = bookDao.insert(newTestBook(TEST_ISBN, "Sách Test QA 01"));

        try (Connection conn = DatabaseTestSupport.getTestConnection()) {
            conn.setAutoCommit(false);
            bookDao.updateAvailableCopies(conn, bookId, -1);
            conn.commit();
        }

        assertEquals(0, bookDao.findById(bookId).getAvailableCopies());
    }

    @Test
    @DisplayName("findCopyByIdForUpdate() khóa được dòng (SELECT ... FOR UPDATE) và đọc đúng trạng thái")
    void findCopyByIdForUpdate() throws SQLException {
        int bookId = bookDao.insert(newTestBook(TEST_ISBN, "Sách Test QA 01"));
        int copyId = bookDao.insertCopy(newTestCopy(bookId));

        try (Connection conn = DatabaseTestSupport.getTestConnection()) {
            conn.setAutoCommit(false);
            BookCopy locked = bookDao.findCopyByIdForUpdate(conn, copyId);
            assertNotNull(locked);
            assertEquals("AVAILABLE", locked.getStatus());
            conn.rollback();
        }

        // Rollback không đổi dữ liệu: bản sao vẫn AVAILABLE.
        assertEquals("AVAILABLE", bookDao.findCopyById(copyId).getStatus());
    }
}
