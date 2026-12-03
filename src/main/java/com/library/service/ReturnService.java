package com.library.service;

import com.library.dao.AuditLogDao;
import com.library.dao.BookDao;
import com.library.dao.BorrowDao;
import com.library.dao.FineDao;
import com.library.dao.NotificationDao;
import com.library.dao.ReaderDao;
import com.library.dao.ReturnDao;
import com.library.dao.SettingsDao;
import com.library.exception.BusinessException;
import com.library.exception.NotFoundException;
import com.library.exception.ValidationException;
import com.library.model.AuditLog;
import com.library.model.BookCopy;
import com.library.model.BorrowDetail;
import com.library.model.BorrowRequest;
import com.library.model.Fine;
import com.library.model.Notification;
import com.library.model.Reader;
import com.library.model.ReturnRecord;
import com.library.util.DbUtil;
import com.library.util.FineCalculator;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Nghiep vu tra sach: tinh phi qua han / mat / hu theo system_settings,
 * khong tao trung phat cung loai cho cung borrow_detail (BR-TRA-02),
 * cap nhat kho cung transaction (BR-KHO-01).
 */
public class ReturnService {

    private final ReturnDao returnDao;
    private final BorrowDao borrowDao;
    private final BookDao bookDao;
    private final FineDao fineDao;
    private final NotificationDao notificationDao;
    private final AuditLogDao auditLogDao;
    private final SettingsDao settingsDao;
    private final ReaderDao readerDao;

    public ReturnService() {
        this(new ReturnDao(), new BorrowDao(), new BookDao(), new FineDao(),
                new NotificationDao(), new AuditLogDao(), new SettingsDao());
    }

    public ReturnService(ReturnDao returnDao, BorrowDao borrowDao, BookDao bookDao, FineDao fineDao,
                         NotificationDao notificationDao, AuditLogDao auditLogDao, SettingsDao settingsDao) {
        this.returnDao = returnDao;
        this.borrowDao = borrowDao;
        this.bookDao = bookDao;
        this.fineDao = fineDao;
        this.notificationDao = notificationDao;
        this.auditLogDao = auditLogDao;
        this.settingsDao = settingsDao;
        this.readerDao = new ReaderDao();
    }

    public void returnCopies(int requestId, List<Integer> detailIds, int librarianId, Map<Integer, String> conditions) {
        if (detailIds == null || detailIds.isEmpty()) {
            throw new ValidationException("Vui long chon it nhat 1 cuon de tra");
        }
        BigDecimal perDay = settingsDao.getBigDecimal("fine_per_day", new BigDecimal("5000"));
        BigDecimal lostFee = settingsDao.getBigDecimal("fine_lost_book", new BigDecimal("200000"));
        BigDecimal damagedFee = settingsDao.getBigDecimal("fine_damaged_book", new BigDecimal("100000"));
        LocalDate today = LocalDate.now();
        Connection conn = null;
        try {
            conn = DbUtil.getConnection();
            conn.setAutoCommit(false);
            BorrowRequest request = borrowDao.findRequestById(conn, requestId);
            if (request == null) {
                throw new NotFoundException("Khong tim thay phieu muon id=" + requestId);
            }
            if (!"BORROWED".equals(request.getStatus()) && !"PARTIAL_RETURNED".equals(request.getStatus())
                    && !"OVERDUE".equals(request.getStatus())) {
                throw new BusinessException("Phieu khong o trang thai dang muon, hien tai: " + request.getStatus());
            }
            BigDecimal totalFine = BigDecimal.ZERO;
            for (Integer detailId : detailIds) {
                BorrowDetail detail = borrowDao.findDetailById(conn, detailId);
                if (detail == null) {
                    throw new NotFoundException("Khong tim thay chi tiet muon id=" + detailId);
                }
                if (detail.getBorrowRequestId() != requestId) {
                    throw new BusinessException("Chi tiet id=" + detailId + " khong thuoc phieu nay");
                }
                if (!"BORROWED".equals(detail.getStatus()) && !"OVERDUE".equals(detail.getStatus())) {
                    throw new BusinessException("Chi tiet id=" + detailId + " khong o trang thai dang muon");
                }
                String condition = conditions == null ? "GOOD" : conditions.getOrDefault(detailId, "GOOD");
                if (!"GOOD".equals(condition) && !"DAMAGED".equals(condition) && !"LOST".equals(condition)) {
                    throw new ValidationException("Tinh trang tra khong hop le: " + condition);
                }
                int lateDays = FineCalculator.lateDays(detail.getDueDate(), today);
                BigDecimal fineAmount = BigDecimal.ZERO;

                // Phi qua han (chi tao neu chua co phat OVERDUE cho detail nay).
                if (lateDays > 0) {
                    BigDecimal overdue = FineCalculator.overdueFine(lateDays, perDay);
                    if (fineDao.findByDetailAndType(conn, detailId, "OVERDUE") == null) {
                        Fine f = new Fine();
                        f.setReaderId(request.getReaderId());
                        f.setBorrowRequestId(requestId);
                        f.setBorrowDetailId(detailId);
                        f.setType("OVERDUE");
                        f.setAmount(overdue);
                        f.setPaidAmount(BigDecimal.ZERO);
                        f.setStatus("UNPAID");
                        fineDao.insert(conn, f);
                        fineAmount = fineAmount.add(overdue);
                    }
                }
                BookCopy copy = bookDao.findCopyByIdForUpdate(conn, detail.getBookCopyId());
                if (copy == null) {
                    throw new NotFoundException("Khong tim thay ban sao id=" + detail.getBookCopyId());
                }
                if ("LOST".equals(condition)) {
                    if (fineDao.findByDetailAndType(conn, detailId, "LOST") == null) {
                        Fine f = new Fine();
                        f.setReaderId(request.getReaderId());
                        f.setBorrowRequestId(requestId);
                        f.setBorrowDetailId(detailId);
                        f.setType("LOST");
                        f.setAmount(lostFee);
                        f.setPaidAmount(BigDecimal.ZERO);
                        f.setStatus("UNPAID");
                        fineDao.insert(conn, f);
                        fineAmount = fineAmount.add(lostFee);
                    }
                    copy.setStatus("LOST");
                    detail.setStatus("LOST");
                } else if ("DAMAGED".equals(condition)) {
                    if (fineDao.findByDetailAndType(conn, detailId, "DAMAGED") == null) {
                        Fine f = new Fine();
                        f.setReaderId(request.getReaderId());
                        f.setBorrowRequestId(requestId);
                        f.setBorrowDetailId(detailId);
                        f.setType("DAMAGED");
                        f.setAmount(damagedFee);
                        f.setPaidAmount(BigDecimal.ZERO);
                        f.setStatus("UNPAID");
                        fineDao.insert(conn, f);
                        fineAmount = fineAmount.add(damagedFee);
                    }
                    copy.setStatus("DAMAGED");
                    detail.setStatus("DAMAGED");
                } else {
                    copy.setStatus("AVAILABLE");
                    detail.setStatus("RETURNED");
                    bookDao.updateAvailableCopies(conn, copy.getBookId(), 1);
                }
                bookDao.updateCopy(conn, copy);
                detail.setReturnDate(today);
                borrowDao.updateDetail(conn, detail);

                ReturnRecord record = new ReturnRecord();
                record.setBorrowDetailId(detailId);
                record.setReturnedBy(librarianId);
                record.setConditionOnReturn(condition);
                record.setLateDays(lateDays);
                record.setFineAmount(fineAmount);
                returnDao.insert(conn, record);
                totalFine = totalFine.add(fineAmount);
            }
            // Cap nhat trang thai phieu.
            List<BorrowDetail> all = borrowDao.findDetailsByRequest(conn, requestId);
            boolean allDone = all.stream().noneMatch(d -> "BORROWED".equals(d.getStatus()) || "OVERDUE".equals(d.getStatus()));
            if (allDone) {
                request.setStatus("RETURNED");
                request.setReturnDate(today);
            } else {
                request.setStatus("PARTIAL_RETURNED");
            }
            borrowDao.updateRequest(conn, request);

            Reader reader = readerDao.findById(conn, request.getReaderId());
            if (reader != null && reader.getUserId() != null) {
                Notification n = new Notification();
                n.setUserId(reader.getUserId());
                n.setTitle("Da tra sach");
                n.setMessage("Phieu " + request.getRequestCode() + " da tra " + detailIds.size() + " cuon"
                        + (totalFine.compareTo(BigDecimal.ZERO) > 0 ? ", phat sinh phi " + totalFine + " VND" : ""));
                n.setType("RETURN");
                n.setRead(false);
                n.setRelatedId(requestId);
                notificationDao.insert(conn, n);
            }
            auditLogDao.insert(conn, new AuditLog(librarianId, "RETURN_BOOKS", "borrow_requests", requestId,
                    "Tra " + detailIds.size() + " cuon, phi " + totalFine));
            conn.commit();
        } catch (SQLException e) {
            DbUtil.rollbackQuietly(conn);
            throw new BusinessException("Loi tra sach: " + e.getMessage(), e);
        } finally {
            DbUtil.closeQuietly(conn);
        }
    }

    public void returnAll(int requestId, int librarianId) {
        BorrowRequest request = borrowDao.findRequestById(requestId);
        if (request == null) {
            throw new NotFoundException("Khong tim thay phieu muon id=" + requestId);
        }
        List<BorrowDetail> details = borrowDao.findDetailsByRequest(requestId);
        List<Integer> ids = details.stream()
                .filter(d -> "BORROWED".equals(d.getStatus()) || "OVERDUE".equals(d.getStatus()))
                .map(BorrowDetail::getId)
                .toList();
        if (ids.isEmpty()) {
            throw new BusinessException("Phieu khong con sach nao dang muon");
        }
        Map<Integer, String> conditions = new HashMap<>();
        ids.forEach(id -> conditions.put(id, "GOOD"));
        returnCopies(requestId, ids, librarianId, conditions);
    }
}
