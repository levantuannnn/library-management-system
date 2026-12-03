package com.library.service;

import com.library.dao.AuditLogDao;
import com.library.dao.BookDao;
import com.library.dao.BorrowDao;
import com.library.dao.FineDao;
import com.library.dao.NotificationDao;
import com.library.dao.ReaderDao;
import com.library.dao.SettingsDao;
import com.library.dto.PagedResult;
import com.library.exception.BusinessException;
import com.library.exception.NotFoundException;
import com.library.model.AuditLog;
import com.library.model.BookCopy;
import com.library.model.BorrowDetail;
import com.library.model.BorrowRequest;
import com.library.model.Notification;
import com.library.model.Reader;
import com.library.util.DbUtil;
import com.library.validation.BorrowValidator;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Nghiep vu muon sach.
 * Luong: doc gia tao yeu cau (PENDING, detail tao san de giu danh sach ban sao)
 * -> thu thu duyet (APPROVED) -> xac nhan cho muon (BORROWED, khoa ban sao FOR UPDATE,
 * giam available_copies) hoac tu choi/huy (xoa detail).
 * Muon truc tiep tai quay (createDirectLoan) di thang sang BORROWED.
 * Khong viet SQL o Service — chi goi DAO.
 */
public class BorrowService {

    private final BorrowDao borrowDao;
    private final BookDao bookDao;
    private final ReaderDao readerDao;
    private final FineDao fineDao;
    private final NotificationDao notificationDao;
    private final AuditLogDao auditLogDao;
    private final SettingsDao settingsDao;

    public BorrowService() {
        this(new BorrowDao(), new BookDao(), new ReaderDao(), new FineDao(),
                new NotificationDao(), new AuditLogDao(), new SettingsDao());
    }

    public BorrowService(BorrowDao borrowDao, BookDao bookDao, ReaderDao readerDao, FineDao fineDao,
                         NotificationDao notificationDao, AuditLogDao auditLogDao, SettingsDao settingsDao) {
        this.borrowDao = borrowDao;
        this.bookDao = bookDao;
        this.readerDao = readerDao;
        this.fineDao = fineDao;
        this.notificationDao = notificationDao;
        this.auditLogDao = auditLogDao;
        this.settingsDao = settingsDao;
    }

    /** Tien ich cho test chi mock cac DAO chinh. */
    public BorrowService(BorrowDao borrowDao, BookDao bookDao, ReaderDao readerDao,
                         FineDao fineDao, SettingsDao settingsDao) {
        this(borrowDao, bookDao, readerDao, fineDao, new NotificationDao(), new AuditLogDao(), settingsDao);
    }

    // ---- Cau hinh (doc tu system_settings, fallback = gia tri seed mac dinh) ----

    private int maxBorrowBooks() {
        return settingsDao.getInt("max_borrow_books", 5);
    }

    private int borrowDays() {
        return settingsDao.getInt("borrow_days", 14);
    }

    private int maxRenewals() {
        return settingsDao.getInt("max_renewals", 1);
    }

    // ---- Kiem tra chung truoc khi muon (BR-MUON-01/02/04) ----

    private Reader requireActiveReader(Connection conn, int readerId) {
        Reader reader = readerDao.findById(conn, readerId);
        if (reader == null) {
            throw new NotFoundException("Khong tim thay doc gia id=" + readerId);
        }
        if (!"ACTIVE".equals(reader.getStatus())) {
            throw new BusinessException("Doc gia da bi khoa, khong duoc muon sach");
        }
        return reader;
    }

    private void requireNoUnpaidFines(int readerId) {
        if (!fineDao.findUnpaidByReader(readerId).isEmpty()) {
            throw new BusinessException("Doc gia con phat chua tra, vui long thanh toan truoc khi muon them");
        }
    }

    private void requireWithinLimit(Connection conn, int readerId, int newCount) {
        int borrowed = borrowDao.countBorrowedCopiesByReader(conn, readerId);
        if (borrowed + newCount > maxBorrowBooks()) {
            throw new BusinessException("Vuot gioi han muon toi da " + maxBorrowBooks()
                    + " cuon (dang muon " + borrowed + " cuon)");
        }
    }

    /** Khoa va kiem tra tung ban sao phai AVAILABLE; tra ve danh sach ban sao da khoa. */
    private void requireCopiesAvailable(Connection conn, List<Integer> copyIds) {
        for (Integer copyId : copyIds) {
            BookCopy copy = bookDao.findCopyByIdForUpdate(conn, copyId);
            if (copy == null) {
                throw new NotFoundException("Khong tim thay ban sao id=" + copyId);
            }
            if (!"AVAILABLE".equals(copy.getStatus())) {
                throw new BusinessException("Ban sao " + copy.getCopyCode() + " khong kha dung (trang thai: " + copy.getStatus() + ")");
            }
        }
    }

    private void notifyReader(Connection conn, int readerId, String title, String message, String type, Integer relatedId) {
        try {
            Reader reader = readerDao.findById(conn, readerId);
            if (reader != null && reader.getUserId() != null) {
                Notification n = new Notification();
                n.setUserId(reader.getUserId());
                n.setTitle(title);
                n.setMessage(message);
                n.setType(type);
                n.setRead(false);
                n.setRelatedId(relatedId);
                notificationDao.insert(conn, n);
            }
        } catch (RuntimeException ignored) {
            // Thong bao loi khong duoc lam hong transaction muon/tra chinh.
        }
    }

    private void audit(Connection conn, Integer userId, String action, String entityType, Integer entityId, String details) {
        try {
            auditLogDao.insert(conn, new AuditLog(userId, action, entityType, entityId, details));
        } catch (RuntimeException ignored) {
            // Audit loi khong lam hong transaction chinh.
        }
    }

    // ---- API theo CONTRACT ----

    public BorrowRequest createRequest(int readerId, List<Integer> copyIds, String notes) {
        BorrowValidator.validateRequest(readerId, copyIds);
        requireNoUnpaidFines(readerId);
        Connection conn = null;
        try {
            conn = DbUtil.getConnection();
            conn.setAutoCommit(false);
            Reader reader = requireActiveReader(conn, readerId);
            requireWithinLimit(conn, readerId, copyIds.size());
            requireCopiesAvailable(conn, copyIds);

            BorrowRequest request = new BorrowRequest();
            request.setRequestCode("RQ" + System.currentTimeMillis());
            request.setReaderId(readerId);
            request.setStatus("PENDING");
            request.setNotes(notes);
            int requestId = borrowDao.insertRequest(conn, request);
            LocalDate due = LocalDate.now().plusDays(borrowDays());
            for (Integer copyId : copyIds) {
                BorrowDetail detail = new BorrowDetail();
                detail.setBorrowRequestId(requestId);
                detail.setBookCopyId(copyId);
                detail.setStatus("PENDING");
                detail.setDueDate(due);
                detail.setRenewedCount(0);
                borrowDao.insertDetail(conn, detail);
            }
            audit(conn, reader.getUserId(), "CREATE_BORROW_REQUEST", "borrow_requests", requestId,
                    "Doc gia " + reader.getReaderCode() + " tao yeu cau muon " + copyIds.size() + " cuon");
            conn.commit();
            request.setId(requestId);
            return request;
        } catch (SQLException e) {
            DbUtil.rollbackQuietly(conn);
            throw new BusinessException("Loi tao yeu cau muon: " + e.getMessage(), e);
        } finally {
            DbUtil.closeQuietly(conn);
        }
    }

    public BorrowRequest createDirectLoan(int readerId, List<Integer> copyIds, int librarianId) {
        BorrowValidator.validateRequest(readerId, copyIds);
        requireNoUnpaidFines(readerId);
        Connection conn = null;
        try {
            conn = DbUtil.getConnection();
            conn.setAutoCommit(false);
            Reader reader = requireActiveReader(conn, readerId);
            requireWithinLimit(conn, readerId, copyIds.size());
            requireCopiesAvailable(conn, copyIds);

            LocalDate today = LocalDate.now();
            BorrowRequest request = new BorrowRequest();
            request.setRequestCode("RQ" + System.currentTimeMillis());
            request.setReaderId(readerId);
            request.setLibrarianId(librarianId);
            request.setStatus("BORROWED");
            request.setApproveDate(LocalDateTime.now());
            request.setBorrowDate(today);
            request.setDueDate(today.plusDays(borrowDays()));
            int requestId = borrowDao.insertRequest(conn, request);
            for (Integer copyId : copyIds) {
                BookCopy copy = bookDao.findCopyByIdForUpdate(conn, copyId);
                copy.setStatus("BORROWED");
                bookDao.updateCopy(conn, copy);
                bookDao.updateAvailableCopies(conn, copy.getBookId(), -1);
                BorrowDetail detail = new BorrowDetail();
                detail.setBorrowRequestId(requestId);
                detail.setBookCopyId(copyId);
                detail.setStatus("BORROWED");
                detail.setDueDate(today.plusDays(borrowDays()));
                detail.setRenewedCount(0);
                borrowDao.insertDetail(conn, detail);
            }
            notifyReader(conn, readerId, "Muon sach thanh cong",
                    "Phieu " + request.getRequestCode() + " da duoc cho muon, han tra " + request.getDueDate(),
                    "BORROW", requestId);
            audit(conn, librarianId, "CREATE_DIRECT_LOAN", "borrow_requests", requestId,
                    "Thu thu cho muon truc tiep " + copyIds.size() + " cuon cho doc gia " + reader.getReaderCode());
            conn.commit();
            request.setId(requestId);
            return request;
        } catch (SQLException e) {
            DbUtil.rollbackQuietly(conn);
            throw new BusinessException("Loi muon truc tiep: " + e.getMessage(), e);
        } finally {
            DbUtil.closeQuietly(conn);
        }
    }

    public void approve(int requestId, int librarianId) {
        Connection conn = null;
        try {
            conn = DbUtil.getConnection();
            conn.setAutoCommit(false);
            BorrowRequest request = borrowDao.findRequestById(conn, requestId);
            if (request == null) {
                throw new NotFoundException("Khong tim thay phieu muon id=" + requestId);
            }
            if (!"PENDING".equals(request.getStatus())) {
                throw new BusinessException("Chi duyet phieu dang cho (PENDING), hien tai: " + request.getStatus());
            }
            List<BorrowDetail> details = borrowDao.findDetailsByRequest(conn, requestId);
            for (BorrowDetail d : details) {
                BookCopy copy = bookDao.findCopyByIdForUpdate(conn, d.getBookCopyId());
                if (copy == null || !"AVAILABLE".equals(copy.getStatus())) {
                    throw new BusinessException("Ban sao id=" + d.getBookCopyId() + " khong con kha dung, khong the duyet");
                }
            }
            request.setStatus("APPROVED");
            request.setLibrarianId(librarianId);
            request.setApproveDate(LocalDateTime.now());
            borrowDao.updateRequest(conn, request);
            notifyReader(conn, request.getReaderId(), "Yeu cau muon duoc duyet",
                    "Phieu " + request.getRequestCode() + " da duoc duyet, vui long den thu vien nhan sach",
                    "BORROW", requestId);
            audit(conn, librarianId, "APPROVE_BORROW", "borrow_requests", requestId, "Duyet phieu muon");
            conn.commit();
        } catch (SQLException e) {
            DbUtil.rollbackQuietly(conn);
            throw new BusinessException("Loi duyet phieu muon: " + e.getMessage(), e);
        } finally {
            DbUtil.closeQuietly(conn);
        }
    }

    public void reject(int requestId, int librarianId, String reason) {
        Connection conn = null;
        try {
            conn = DbUtil.getConnection();
            conn.setAutoCommit(false);
            BorrowRequest request = borrowDao.findRequestById(conn, requestId);
            if (request == null) {
                throw new NotFoundException("Khong tim thay phieu muon id=" + requestId);
            }
            if (!"PENDING".equals(request.getStatus())) {
                throw new BusinessException("Chi tu choi phieu dang cho (PENDING), hien tai: " + request.getStatus());
            }
            request.setStatus("REJECTED");
            request.setLibrarianId(librarianId);
            request.setApproveDate(LocalDateTime.now());
            if (reason != null && !reason.isBlank()) {
                request.setNotes((request.getNotes() == null ? "" : request.getNotes() + " | ") + "Ly do tu choi: " + reason);
            }
            borrowDao.updateRequest(conn, request);
            borrowDao.deleteDetailsByRequest(conn, requestId);
            notifyReader(conn, request.getReaderId(), "Yeu cau muon bi tu choi",
                    "Phieu " + request.getRequestCode() + " bi tu choi"
                            + (reason == null ? "" : ": " + reason), "BORROW", requestId);
            audit(conn, librarianId, "REJECT_BORROW", "borrow_requests", requestId, "Tu choi phieu muon: " + reason);
            conn.commit();
        } catch (SQLException e) {
            DbUtil.rollbackQuietly(conn);
            throw new BusinessException("Loi tu choi phieu muon: " + e.getMessage(), e);
        } finally {
            DbUtil.closeQuietly(conn);
        }
    }

    public void confirmBorrow(int requestId, int librarianId) {
        Connection conn = null;
        try {
            conn = DbUtil.getConnection();
            conn.setAutoCommit(false);
            BorrowRequest request = borrowDao.findRequestById(conn, requestId);
            if (request == null) {
                throw new NotFoundException("Khong tim thay phieu muon id=" + requestId);
            }
            if (!"APPROVED".equals(request.getStatus())) {
                throw new BusinessException("Chi xac nhan phieu da duyet (APPROVED), hien tai: " + request.getStatus());
            }
            LocalDate today = LocalDate.now();
            LocalDate due = today.plusDays(borrowDays());
            List<BorrowDetail> details = borrowDao.findDetailsByRequest(conn, requestId);
            if (details.isEmpty()) {
                throw new BusinessException("Phieu muon khong co sach nao");
            }
            for (BorrowDetail d : details) {
                BookCopy copy = bookDao.findCopyByIdForUpdate(conn, d.getBookCopyId());
                if (copy == null || !"AVAILABLE".equals(copy.getStatus())) {
                    throw new BusinessException("Ban sao " + d.getBookCopyId() + " khong con kha dung");
                }
                copy.setStatus("BORROWED");
                bookDao.updateCopy(conn, copy);
                bookDao.updateAvailableCopies(conn, copy.getBookId(), -1);
                d.setStatus("BORROWED");
                d.setDueDate(due);
                borrowDao.updateDetail(conn, d);
            }
            request.setStatus("BORROWED");
            request.setLibrarianId(librarianId);
            request.setBorrowDate(today);
            request.setDueDate(due);
            borrowDao.updateRequest(conn, request);
            notifyReader(conn, request.getReaderId(), "Da nhan sach",
                    "Phieu " + request.getRequestCode() + " da cho muon, han tra " + due, "BORROW", requestId);
            audit(conn, librarianId, "CONFIRM_BORROW", "borrow_requests", requestId, "Xac nhan cho muon");
            conn.commit();
        } catch (SQLException e) {
            DbUtil.rollbackQuietly(conn);
            throw new BusinessException("Loi xac nhan muon: " + e.getMessage(), e);
        } finally {
            DbUtil.closeQuietly(conn);
        }
    }

    public void renew(int detailId, int userId) {
        BorrowValidator.validateRenew(detailId);
        Connection conn = null;
        try {
            conn = DbUtil.getConnection();
            conn.setAutoCommit(false);
            BorrowDetail detail = borrowDao.findDetailById(conn, detailId);
            if (detail == null) {
                throw new NotFoundException("Khong tim thay chi tiet muon id=" + detailId);
            }
            if (!"BORROWED".equals(detail.getStatus())) {
                throw new BusinessException("Chi gia han sach dang muon, hien tai: " + detail.getStatus());
            }
            BorrowRequest request = borrowDao.findRequestById(conn, detail.getBorrowRequestId());
            if (request == null || !"BORROWED".equals(request.getStatus())) {
                throw new BusinessException("Chi gia han khi phieu dang o trang thai BORROWED");
            }
            if (detail.getDueDate() != null && detail.getDueDate().isBefore(LocalDate.now())) {
                throw new BusinessException("Sach da qua han, khong duoc gia han");
            }
            if (detail.getRenewedCount() >= maxRenewals()) {
                throw new BusinessException("Da het luot gia han toi da (" + maxRenewals() + " lan)");
            }
            requireNoUnpaidFines(request.getReaderId());
            detail.setDueDate(detail.getDueDate().plusDays(borrowDays()));
            detail.setRenewedCount(detail.getRenewedCount() + 1);
            borrowDao.updateDetail(conn, detail);
            // Han tra cua phieu lay theo detail muon nhat.
            if (request.getDueDate() == null || detail.getDueDate().isAfter(request.getDueDate())) {
                request.setDueDate(detail.getDueDate());
                borrowDao.updateRequest(conn, request);
            }
            audit(conn, userId, "RENEW_BORROW", "borrow_details", detailId,
                    "Gia han den " + detail.getDueDate());
            conn.commit();
        } catch (SQLException e) {
            DbUtil.rollbackQuietly(conn);
            throw new BusinessException("Loi gia han: " + e.getMessage(), e);
        } finally {
            DbUtil.closeQuietly(conn);
        }
    }

    public PagedResult<BorrowRequest> listRequests(String status, Integer readerId, int page, int size) {
        return borrowDao.searchRequests(status, readerId, page, size);
    }

    public BorrowRequest getRequestDetail(int requestId) {
        BorrowRequest request = borrowDao.findRequestById(requestId);
        if (request == null) {
            throw new NotFoundException("Khong tim thay phieu muon id=" + requestId);
        }
        request.setDetails(borrowDao.findDetailsByRequest(requestId));
        return request;
    }

    public List<BorrowDetail> listDetails(int requestId) {
        return borrowDao.findDetailsByRequest(requestId);
    }

    public void cancelRequest(int requestId, int readerId) {
        Connection conn = null;
        try {
            conn = DbUtil.getConnection();
            conn.setAutoCommit(false);
            BorrowRequest request = borrowDao.findRequestById(conn, requestId);
            if (request == null) {
                throw new NotFoundException("Khong tim thay phieu muon id=" + requestId);
            }
            if (request.getReaderId() != readerId) {
                throw new BusinessException("Ban khong co quyen huy phieu muon nay");
            }
            if (!"PENDING".equals(request.getStatus()) && !"APPROVED".equals(request.getStatus())) {
                throw new BusinessException("Chi huy phieu dang cho duyet hoac da duyet, hien tai: " + request.getStatus());
            }
            request.setStatus("CANCELLED");
            borrowDao.updateRequest(conn, request);
            borrowDao.deleteDetailsByRequest(conn, requestId);
            audit(conn, null, "CANCEL_BORROW", "borrow_requests", requestId, "Doc gia huy phieu muon");
            conn.commit();
        } catch (SQLException e) {
            DbUtil.rollbackQuietly(conn);
            throw new BusinessException("Loi huy phieu muon: " + e.getMessage(), e);
        } finally {
            DbUtil.closeQuietly(conn);
        }
    }
}
