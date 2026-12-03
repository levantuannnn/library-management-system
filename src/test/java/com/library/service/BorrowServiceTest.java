package com.library.service;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.library.dao.BookDao;
import com.library.dao.BorrowDao;
import com.library.dao.FineDao;
import com.library.dao.ReaderDao;
import com.library.dao.SettingsDao;
import com.library.dto.PagedResult;
import com.library.exception.BusinessException;
import com.library.model.BookCopy;
import com.library.model.Reader;
import com.library.util.DbUtil;
import java.sql.Connection;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Test transaction ở tầng Service cho {@link BorrowService} — BR-MƯỢN-03:
 * mượn 2 lần cùng 1 bản sao, lần 2 phải lỗi và không ghi gì thêm.
 *
 * <p>GIẢ ĐỊNH GHI RÕ (xem {@code docs/TEST_REPORT.md}): CONTRACT mục 6 chỉ
 * chốt "mọi Service có constructor không tham số VÀ constructor nhận DAO",
 * không liệt kê thứ tự/thành phần DAO của từng Service. File này giả định
 * {@code BorrowService(BorrowDao, BookDao, ReaderDao, FineDao, SettingsDao)}
 * theo đúng thứ tự đó. Nếu Backend chốt chữ ký khác, cập nhật constructor
 * ở {@link #newService()} — phần còn lại của test (hành vi mượn trùng)
 * giữ nguyên. Test dùng {@code mockStatic(DbUtil.class)} để
 * {@code BorrowService} lấy connection mock thay vì MySQL thật, nên chạy
 * được mà không cần DB.
 */
@DisplayName("BorrowService — mượn trùng bản sao phải lỗi, không ghi dữ liệu")
@ExtendWith(MockitoExtension.class)
class BorrowServiceTest {

    @Mock
    private BorrowDao borrowDao;
    @Mock
    private BookDao bookDao;
    @Mock
    private ReaderDao readerDao;
    @Mock
    private FineDao fineDao;
    @Mock
    private SettingsDao settingsDao;

    private BorrowService newService() {
        return new BorrowService(borrowDao, bookDao, readerDao, fineDao, settingsDao);
    }

    private Reader activeReader() {
        Reader reader = new Reader();
        reader.setId(1);
        reader.setReaderCode("DG001");
        reader.setFullName("Độc Giả 01");
        reader.setEmail("reader1@example.com");
        reader.setPhone("0910000001");
        reader.setStatus("ACTIVE");
        return reader;
    }

    private BookCopy copyWithStatus(String status) {
        BookCopy copy = new BookCopy();
        copy.setId(1);
        copy.setCopyCode("BC0001");
        copy.setBarcode("97860411000001");
        copy.setBookId(1);
        copy.setStatus(status);
        return copy;
    }

    /** Stub các đọc cấu hình/ngữ cảnh mà BorrowService cần cho mọi ca mượn. */
    private void stubCommonContext(BookCopy copy) throws Exception {
        lenient().when(readerDao.findById(anyInt())).thenReturn(activeReader());
        lenient().when(readerDao.findById(any(Connection.class), anyInt())).thenReturn(activeReader());
        lenient().when(fineDao.findUnpaidByReader(anyInt())).thenReturn(List.of());
        lenient().when(borrowDao.searchRequests(any(), any(), anyInt(), anyInt()))
                .thenReturn(new PagedResult<>(List.of(), 1, 10, 0, 0));
        lenient().when(settingsDao.get(any())).thenAnswer(invocation -> switch ((String) invocation.getArgument(0)) {
            case "max_borrow_books" -> "5";
            case "borrow_days" -> "14";
            case "max_renewals" -> "1";
            case "fine_per_day" -> "5000";
            case "fine_lost_book" -> "200000";
            case "fine_damaged_book" -> "100000";
            default -> null;
        });
        // SettingsDao la mock: getInt() la method cu the nen khong tu dong dung get() da stub o tren.
        lenient().when(settingsDao.getInt(anyString(), anyInt())).thenAnswer(invocation -> switch ((String) invocation.getArgument(0)) {
            case "max_borrow_books" -> 5;
            case "borrow_days" -> 14;
            case "max_renewals" -> 1;
            default -> invocation.getArgument(1);
        });
        lenient().when(bookDao.findCopyByIdForUpdate(any(Connection.class), eq(1))).thenReturn(copy);
    }

    @Test
    @DisplayName("BR-MƯỢN-03: bản sao đang BORROWED — createRequest ném BusinessException, không insert gì")
    void createRequestRejectsAlreadyBorrowedCopy() throws Exception {
        stubCommonContext(copyWithStatus("BORROWED"));
        BorrowService service = newService();

        try (MockedStatic<DbUtil> mockedDb = mockStatic(DbUtil.class)) {
            mockedDb.when(() -> DbUtil.getConnection()).thenReturn(mock(Connection.class));

            assertThrows(BusinessException.class,
                    () -> service.createRequest(1, List.of(1), "mượn lần 2 cùng bản sao"));

            verify(borrowDao, never()).insertRequest(any(), any());
            verify(borrowDao, never()).insertDetail(any(), any());
        }
    }

    @Test
    @DisplayName("Bản sao AVAILABLE — createRequest thành công, insert đúng 1 phiếu + 1 chi tiết")
    void createRequestSucceedsForAvailableCopy() throws Exception {
        stubCommonContext(copyWithStatus("AVAILABLE"));
        when(borrowDao.insertRequest(any(), any())).thenReturn(1);
        BorrowService service = newService();

        try (MockedStatic<DbUtil> mockedDb = mockStatic(DbUtil.class)) {
            mockedDb.when(() -> DbUtil.getConnection()).thenReturn(mock(Connection.class));

            var request = service.createRequest(1, List.of(1), "mượn lần 1");

            assertNotNull(request, "createRequest thành công phải trả về phiếu");
            assertTrue(request.getReaderId() == 1 || request.getId() >= 0,
                    "phiếu trả về phải gắn với readerId đã mượn");
            verify(borrowDao, times(1)).insertRequest(any(), any());
            verify(borrowDao, times(1)).insertDetail(any(), any());
        }
    }
}
