package com.library.service;

import com.library.dao.AuditLogDao;
import com.library.dao.FineDao;
import com.library.dao.NotificationDao;
import com.library.dao.ReaderDao;
import com.library.dto.PagedResult;
import com.library.exception.NotFoundException;
import com.library.exception.ValidationException;
import com.library.model.AuditLog;
import com.library.model.Fine;
import com.library.model.FinePayment;
import com.library.model.Notification;
import com.library.model.Reader;
import com.library.util.DbUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/** Quan ly phat: xem, thanh toan (toan bo / mot phan). */
public class FineService {

    private final FineDao fineDao;
    private final NotificationDao notificationDao;
    private final AuditLogDao auditLogDao;
    private final ReaderDao readerDao;

    public FineService() {
        this(new FineDao(), new NotificationDao(), new AuditLogDao());
    }

    public FineService(FineDao fineDao, NotificationDao notificationDao, AuditLogDao auditLogDao) {
        this.fineDao = fineDao;
        this.notificationDao = notificationDao;
        this.auditLogDao = auditLogDao;
        this.readerDao = new ReaderDao();
    }

    public FineService(FineDao fineDao, NotificationDao notificationDao, AuditLogDao auditLogDao, ReaderDao readerDao) {
        this.fineDao = fineDao;
        this.notificationDao = notificationDao;
        this.auditLogDao = auditLogDao;
        this.readerDao = readerDao;
    }

    public Fine getFineById(int fineId) {
        Fine fine = fineDao.findById(fineId);
        if (fine == null) {
            throw new NotFoundException("Khong tim thay khoan phat id=" + fineId);
        }
        return fine;
    }

    public List<Fine> listByReader(int readerId) {
        return fineDao.findByReader(readerId);
    }

    public PagedResult<Fine> listAll(String status, int page, int size) {
        return fineDao.listAll(status, page, size);
    }

    public void pay(int fineId, BigDecimal amount, String method, int paidBy) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("So tien thanh toan phai lon hon 0");
        }
        Connection conn = null;
        try {
            conn = DbUtil.getConnection();
            conn.setAutoCommit(false);
            Fine fine = fineDao.findById(conn, fineId);
            if (fine == null) {
                throw new NotFoundException("Khong tim thay khoan phat id=" + fineId);
            }
            if ("PAID".equals(fine.getStatus())) {
                throw new ValidationException("Khoan phat nay da thanh toan het");
            }
            BigDecimal remaining = fine.getRemaining();
            if (amount.compareTo(remaining) > 0) {
                throw new ValidationException("So tien vuot qua so phat con lai (" + remaining + " VND)");
            }
            FinePayment payment = new FinePayment();
            payment.setFineId(fineId);
            payment.setAmount(amount);
            payment.setPaymentMethod(method == null || method.isBlank() ? "CASH" : method);
            payment.setPaidBy(paidBy);
            fineDao.insertPayment(conn, payment);

            fine.setPaidAmount(fine.getPaidAmount().add(amount));
            fine.setStatus(fine.getPaidAmount().compareTo(fine.getAmount()) >= 0 ? "PAID" : "PARTIAL");
            fineDao.update(conn, fine);

            Reader reader = readerDao.findById(conn, fine.getReaderId());
            if (reader != null && reader.getUserId() != null) {
                Notification n = new Notification();
                n.setUserId(reader.getUserId());
                n.setTitle("Thanh toan phat");
                n.setMessage("Ban da thanh toan " + amount + " VND cho khoan phat #" + fineId
                        + (fine.getStatus().equals("PAID") ? ", da tra het." : ", con lai " + fine.getRemaining() + " VND."));
                n.setType("FINE");
                n.setRead(false);
                n.setRelatedId(fineId);
                notificationDao.insert(conn, n);
            }
            auditLogDao.insert(conn, new AuditLog(paidBy, "PAY_FINE", "fines", fineId,
                    "Thu " + amount + " VND (" + payment.getPaymentMethod() + ")"));
            conn.commit();
        } catch (SQLException e) {
            DbUtil.rollbackQuietly(conn);
            throw new ValidationException("Loi thanh toan phat: " + e.getMessage());
        } finally {
            DbUtil.closeQuietly(conn);
        }
    }

    public BigDecimal totalUnpaid(int readerId) {
        return fineDao.totalUnpaid(readerId);
    }
}
