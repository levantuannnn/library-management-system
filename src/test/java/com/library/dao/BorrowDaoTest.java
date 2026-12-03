package com.library.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.library.model.BookCopy;
import com.library.model.BorrowDetail;
import com.library.model.BorrowRequest;
import com.library.util.PasswordUtil;
import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Integration test cho {@link BorrowDao} — theo CONTRACT mục 5 và
 * {@code docs/BUSINESS_RULES.md} BR-MƯỢN-03 (một bản sao tại một thời điểm
 * chỉ thuộc về tối đa 1 phiếu đang BORROWED, ép bằng transaction +
 * {@code SELECT ... FOR UPDATE}).
 *
 * <p>Chạy với MySQL thật (xem {@link DatabaseTestSupport}); không có DB thì
 * test bị skip. Fixture (role/user/reader/book/copy) được tạo bằng SQL trực
 * tiếp với mã riêng tiền tố {@code QA} và dọn trước/sau mỗi test.
 *
 * <p>Test transaction {@link #doubleBorrowSameCopyIsRejectedAndRolledBack()}
 * kiểm chứng ở tầng DAO: transaction thứ 2 khóa bản sao bằng
 * {@code findCopyByIdForUpdate}, thấy bản sao đã BORROWED thì rollback và
 * không tạo thêm {@code borrow_details}. Guard nghiệp vụ đầy đủ (ném
 * {@code BusinessException}) thuộc về {@code BorrowService} — xem
 * {@code com.library.service.BorrowServiceTest}.
 */
@DisplayName("BorrowDao — integration test + transaction mượn trùng bản sao (MySQL)")
class BorrowDaoTest {

    private static final String TEST_ROLE = "TEST_ROLE_QA_BORROW";
    private static final String TEST_USERNAME = "qa_borrow_user";
    private static final String TEST_READER_CODE = "QADG0001";
    private static final String TEST_ISBN = "9789990000031";
    private static final String TEST_COPY_CODE = "QABRW0001";
    private static final String TEST_BARCODE = "QABRWBAR0001";
    private static final String TEST_REQUEST_CODE = "QABR0001";

    private final BorrowDao borrowDao = new BorrowDao();
    private final BookDao bookDao = new BookDao();

    private int readerId;
    private int bookId;
    private int copyId;

    @BeforeEach
    void setUp() throws SQLException {
        DatabaseTestSupport.assumeDatabaseAvailable();
        cleanUp();
        DatabaseTestSupport.executeSql(
                "INSERT INTO roles (name, description) VALUES (?, ?)", TEST_ROLE, "Role tạo bởi BorrowDaoTest");
        int roleId = DatabaseTestSupport.queryInt("SELECT id FROM roles WHERE name = ?", TEST_ROLE);
        DatabaseTestSupport.executeSql(
                "INSERT INTO users (username, password_hash, full_name, email, phone, role_id, status)"
                        + " VALUES (?, ?, ?, ?, ?, ?, 'ACTIVE')",
                TEST_USERNAME, PasswordUtil.hash("Test@1234"), "Độc Giả Mượn Test",
                "qa_borrow_user@example.com", "0900000098", roleId);
        int userId = DatabaseTestSupport.queryInt(
                "SELECT id FROM users WHERE username = ?", TEST_USERNAME);
        DatabaseTestSupport.executeSql(
                "INSERT INTO readers (user_id, reader_code, full_name, email, phone, registered_date, status)"
                        + " VALUES (?, ?, ?, ?, ?, ?, 'ACTIVE')",
                userId, TEST_READER_CODE, "Độc Giả Mượn Test",
                "qa_borrow_user@example.com", "0900000098", Date.valueOf(LocalDate.now()));
        readerId = DatabaseTestSupport.queryInt(
                "SELECT id FROM readers WHERE reader_code = ?", TEST_READER_CODE);

        DatabaseTestSupport.executeSql(
                "INSERT INTO books (isbn, title, published_year, language, pages, total_copies, available_copies, status)"
                        + " VALUES (?, ?, 2024, 'vi', 100, 1, 1, 'ACTIVE')",
                TEST_ISBN, "Sách Mượn Test QA");
        bookId = DatabaseTestSupport.queryInt("SELECT id FROM books WHERE isbn = ?", TEST_ISBN);
        DatabaseTestSupport.executeSql(
                "INSERT INTO book_copies (copy_code, barcode, book_id, status) VALUES (?, ?, ?, 'AVAILABLE')",
                TEST_COPY_CODE, TEST_BARCODE, bookId);
        copyId = DatabaseTestSupport.queryInt(
                "SELECT id FROM book_copies WHERE copy_code = ?", TEST_COPY_CODE);
    }

    @AfterEach
    void tearDown() throws SQLException {
        if (DatabaseTestSupport.isDatabaseAvailable()) {
            cleanUp();
        }
    }

    private void cleanUp() throws SQLException {
        DatabaseTestSupport.executeSql(
                "DELETE bd FROM borrow_details bd JOIN borrow_requests br ON bd.borrow_request_id = br.id"
                        + " WHERE br.request_code = ?", TEST_REQUEST_CODE);
        DatabaseTestSupport.executeSql(
                "DELETE FROM borrow_requests WHERE request_code = ?", TEST_REQUEST_CODE);
        DatabaseTestSupport.executeSql(
                "DELETE FROM book_copies WHERE copy_code = ?", TEST_COPY_CODE);
        DatabaseTestSupport.executeSql("DELETE FROM books WHERE isbn = ?", TEST_ISBN);
        DatabaseTestSupport.executeSql("DELETE FROM readers WHERE reader_code = ?", TEST_READER_CODE);
        DatabaseTestSupport.executeSql("DELETE FROM users WHERE username = ?", TEST_USERNAME);
        DatabaseTestSupport.executeSql("DELETE FROM roles WHERE name = ?", TEST_ROLE);
    }

    private BorrowRequest newRequest(String code, String status) {
        BorrowRequest request = new BorrowRequest();
        request.setRequestCode(code);
        request.setReaderId(readerId);
        request.setLibrarianId(null);
        request.setStatus(status);
        request.setBorrowDate(LocalDate.now());
        request.setDueDate(LocalDate.now().plusDays(14));
        request.setNotes("Phiếu tạo bởi BorrowDaoTest");
        return request;
    }

    private BorrowDetail newDetail(int requestId) {
        BorrowDetail detail = new BorrowDetail();
        detail.setBorrowRequestId(requestId);
        detail.setBookCopyId(copyId);
        detail.setStatus("BORROWED");
        detail.setDueDate(LocalDate.now().plusDays(14));
        detail.setRenewedCount(0);
        return detail;
    }

    private int countDetailsForCopy() throws SQLException {
        return DatabaseTestSupport.queryInt(
                "SELECT COUNT(*) FROM borrow_details WHERE book_copy_id = ?", copyId);
    }

    /** Đổi trạng thái bản sao trên đúng connection của transaction đang chạy. */
    private static void updateCopyStatus(Connection conn, int copyId, String status) throws SQLException {
        try (var ps = conn.prepareStatement("UPDATE book_copies SET status = ? WHERE id = ?")) {
            ps.setString(1, status);
            ps.setInt(2, copyId);
            ps.executeUpdate();
        }
    }

    @Test
    @DisplayName("insertRequest(conn) trả id; findRequestById() đọc lại đúng phiếu")
    void insertAndFindRequestById() throws SQLException {
        int requestId;
        try (Connection conn = DatabaseTestSupport.getTestConnection()) {
            conn.setAutoCommit(false);
            requestId = borrowDao.insertRequest(conn, newRequest(TEST_REQUEST_CODE, "PENDING"));
            conn.commit();
        }

        assertTrue(requestId > 0);
        BorrowRequest found = borrowDao.findRequestById(requestId);
        assertNotNull(found);
        assertEquals(TEST_REQUEST_CODE, found.getRequestCode());
        assertEquals(readerId, found.getReaderId());
        assertEquals("PENDING", found.getStatus());
    }

    @Test
    @DisplayName("insertDetail + findDetailsByRequest: phiếu có đúng 1 chi tiết")
    void insertDetailAndFindDetailsByRequest() throws SQLException {
        int requestId;
        try (Connection conn = DatabaseTestSupport.getTestConnection()) {
            conn.setAutoCommit(false);
            requestId = borrowDao.insertRequest(conn, newRequest(TEST_REQUEST_CODE, "BORROWED"));
            borrowDao.insertDetail(conn, newDetail(requestId));
            conn.commit();
        }

        List<BorrowDetail> details = borrowDao.findDetailsByRequest(requestId);
        assertEquals(1, details.size());
        assertEquals(copyId, details.get(0).getBookCopyId());
        assertEquals("BORROWED", details.get(0).getStatus());
    }

    @Test
    @DisplayName("searchRequests(): lọc theo status + readerId, có phân trang")
    void searchRequests() throws SQLException {
        int requestId;
        try (Connection conn = DatabaseTestSupport.getTestConnection()) {
            conn.setAutoCommit(false);
            requestId = borrowDao.insertRequest(conn, newRequest(TEST_REQUEST_CODE, "PENDING"));
            conn.commit();
        }

        var result = borrowDao.searchRequests("PENDING", readerId, 1, 10);
        assertNotNull(result);
        assertTrue(result.getTotalItems() >= 1);
        assertTrue(result.getItems().stream().anyMatch(r -> r.getId() == requestId));

        var empty = borrowDao.searchRequests("CANCELLED", readerId, 1, 10);
        assertEquals(0, empty.getTotalItems());
    }

    @Test
    @DisplayName("updateRequest/updateDetail: đổi trạng thái phiếu + chi tiết, đọc lại đúng")
    void updateRequestAndDetail() throws SQLException {
        int requestId;
        try (Connection conn = DatabaseTestSupport.getTestConnection()) {
            conn.setAutoCommit(false);
            requestId = borrowDao.insertRequest(conn, newRequest(TEST_REQUEST_CODE, "BORROWED"));
            borrowDao.insertDetail(conn, newDetail(requestId));
            conn.commit();
        }

        BorrowRequest request = borrowDao.findRequestById(requestId);
        request.setStatus("RETURNED");
        request.setReturnDate(LocalDate.now());
        try (Connection conn = DatabaseTestSupport.getTestConnection()) {
            conn.setAutoCommit(false);
            borrowDao.updateRequest(conn, request);
            BorrowDetail detail = borrowDao.findDetailsByRequest(requestId).get(0);
            detail.setStatus("RETURNED");
            detail.setReturnDate(LocalDate.now());
            borrowDao.updateDetail(conn, detail);
            conn.commit();
        }

        assertEquals("RETURNED", borrowDao.findRequestById(requestId).getStatus());
        assertEquals("RETURNED", borrowDao.findDetailsByRequest(requestId).get(0).getStatus());
    }

    @Test
    @DisplayName("Rollback: insert request rồi rollback thì findRequestById trả null")
    void rollbackDiscardsInsertedRequest() throws SQLException {
        int requestId;
        try (Connection conn = DatabaseTestSupport.getTestConnection()) {
            conn.setAutoCommit(false);
            requestId = borrowDao.insertRequest(conn, newRequest(TEST_REQUEST_CODE, "PENDING"));
            conn.rollback();
        }

        // Giả định: DAO trả null khi không tìm thấy (chuẩn DAO theo CONTRACT).
        assertNull(borrowDao.findRequestById(requestId),
                "đã rollback thì phiếu không được tồn tại");
    }

    @Test
    @DisplayName("BR-MƯỢN-03: mượn lần 2 cùng 1 bản sao đang BORROWED phải rollback, không tạo thêm chi tiết")
    void doubleBorrowSameCopyIsRejectedAndRolledBack() throws SQLException {
        // Lần 1: mượn thành công — phiếu BORROWED + chi tiết + bản sao chuyển BORROWED.
        int firstRequestId;
        try (Connection conn = DatabaseTestSupport.getTestConnection()) {
            conn.setAutoCommit(false);
            firstRequestId = borrowDao.insertRequest(conn, newRequest(TEST_REQUEST_CODE, "BORROWED"));
            borrowDao.insertDetail(conn, newDetail(firstRequestId));
            BookCopy locked = bookDao.findCopyByIdForUpdate(conn, copyId);
            assertEquals("AVAILABLE", locked.getStatus(), "trước lần mượn 1, bản sao phải AVAILABLE");
            // Đổi trạng thái bản sao bằng CHÍNH connection của transaction
            // (không dùng updateCopy() không-conn — method đó mở connection
            // riêng và sẽ commit ngoài transaction này, phá tính nguyên tử).
            updateCopyStatus(conn, copyId, "BORROWED");
            bookDao.updateAvailableCopies(conn, bookId, -1);
            conn.commit();
        }
        assertEquals(1, countDetailsForCopy());
        assertEquals("BORROWED", bookDao.findCopyById(copyId).getStatus());
        assertEquals(0, bookDao.findById(bookId).getAvailableCopies());

        // Lần 2: khóa bản sao bằng SELECT ... FOR UPDATE, thấy đã BORROWED
        // → guard (ở tầng Service) từ chối; ở tầng DAO test này mô phỏng
        // đúng hành vi đó: không insert gì cả, rollback transaction.
        try (Connection conn = DatabaseTestSupport.getTestConnection()) {
            conn.setAutoCommit(false);
            BookCopy locked = bookDao.findCopyByIdForUpdate(conn, copyId);
            assertEquals("BORROWED", locked.getStatus(),
                    "bản sao đang được mượn — lần mượn 2 phải bị chặn");
            // Không gọi insertRequest/insertDetail; rollback để chứng minh
            // không có dữ liệu rác nào được ghi.
            conn.rollback();
        }

        assertEquals(1, countDetailsForCopy(),
                "sau lần mượn 2 bị chặn, vẫn chỉ có đúng 1 chi tiết mượn cho bản sao này");
        assertEquals("BORROWED", bookDao.findCopyById(copyId).getStatus());
        assertEquals(0, bookDao.findById(bookId).getAvailableCopies(),
                "available_copies không được lệch sau lần mượn 2 (BR-KHO-01)");
    }
}
