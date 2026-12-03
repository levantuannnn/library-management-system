package com.library.service;

import com.library.dao.AuditLogDao;
import com.library.dao.BorrowDao;
import com.library.dao.ReaderDao;
import com.library.dao.UserDao;
import com.library.dto.PagedResult;
import com.library.exception.BusinessException;
import com.library.exception.NotFoundException;
import com.library.exception.ValidationException;
import com.library.model.AuditLog;
import com.library.model.BorrowRequest;
import com.library.model.Reader;
import com.library.model.User;
import com.library.util.DbUtil;
import com.library.util.PasswordUtil;
import com.library.validation.ReaderValidator;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/** Quan ly doc gia (kem tao tai khoan User role READER). */
public class ReaderService {

    private final ReaderDao readerDao;
    private final UserDao userDao;
    private final BorrowDao borrowDao;
    private final AuditLogDao auditLogDao;

    public ReaderService() {
        this(new ReaderDao(), new UserDao());
    }

    public ReaderService(ReaderDao readerDao, UserDao userDao) {
        this.readerDao = readerDao;
        this.userDao = userDao;
        this.borrowDao = new BorrowDao();
        this.auditLogDao = new AuditLogDao();
    }

    public ReaderService(ReaderDao readerDao, UserDao userDao, BorrowDao borrowDao) {
        this.readerDao = readerDao;
        this.userDao = userDao;
        this.borrowDao = borrowDao;
        this.auditLogDao = new AuditLogDao();
    }

    public PagedResult<Reader> search(String kw, int page, int size) {
        return readerDao.search(kw, page, size);
    }

    public Reader getById(int id) {
        Reader reader = readerDao.findById(id);
        if (reader == null) {
            throw new NotFoundException("Khong tim thay doc gia id=" + id);
        }
        return reader;
    }

    public Reader getByUserId(int userId) {
        return readerDao.findByUserId(userId);
    }

    /**
     * Tao doc gia + tai khoan User (role READER) trong 1 transaction.
     * readerCode tu sinh neu chua co (DG + so thu tu).
     */
    public int createReader(Reader r, String username, String rawPassword) {
        ReaderValidator.validate(r);
        if (username == null || username.isBlank()) {
            throw new ValidationException("Ten dang nhap khong duoc trong");
        }
        if (rawPassword == null || rawPassword.length() < 8) {
            throw new ValidationException("Mat khau phai co it nhat 8 ky tu");
        }
        if (userDao.findByUsername(username.trim()) != null) {
            throw new BusinessException("Ten dang nhap da ton tai: " + username);
        }
        if (userDao.findByEmail(r.getEmail()) != null || readerDao.findByEmail(r.getEmail()) != null) {
            throw new BusinessException("Email da ton tai: " + r.getEmail());
        }
        if (r.getReaderCode() == null || r.getReaderCode().isBlank()) {
            r.setReaderCode(generateReaderCode());
        } else if (readerDao.findByCode(r.getReaderCode()) != null) {
            throw new BusinessException("Ma doc gia da ton tai: " + r.getReaderCode());
        }
        if (r.getRegisteredDate() == null) {
            r.setRegisteredDate(LocalDate.now());
        }
        if (r.getStatus() == null) {
            r.setStatus("ACTIVE");
        }
        int roleId = userDao.findRoleIdByName("READER");
        if (roleId == 0) {
            roleId = 3; // seed: roles(1 ADMIN, 2 LIBRARIAN, 3 READER)
        }
        User user = new User();
        user.setUsername(username.trim());
        user.setPasswordHash(PasswordUtil.hash(rawPassword));
        user.setFullName(r.getFullName());
        user.setEmail(r.getEmail());
        user.setPhone(r.getPhone());
        user.setRoleId(roleId);
        user.setStatus("ACTIVE");

        Connection conn = null;
        try {
            conn = DbUtil.getConnection();
            conn.setAutoCommit(false);
            int userId = userDao.insert(conn, user);
            r.setUserId(userId);
            int readerId = readerDao.insert(conn, r);
            auditLogDao.insert(conn, new AuditLog(userId, "CREATE_READER", "readers", readerId,
                    "Tao doc gia: " + r.getReaderCode()));
            conn.commit();
            return readerId;
        } catch (SQLException e) {
            DbUtil.rollbackQuietly(conn);
            throw new BusinessException("Loi tao doc gia: " + e.getMessage(), e);
        } finally {
            DbUtil.closeQuietly(conn);
        }
    }

    private String generateReaderCode() {
        String code = String.format("DG%03d", readerDao.countAll() + 1);
        if (readerDao.findByCode(code) != null) {
            code = "DG" + System.currentTimeMillis() % 100000;
        }
        return code;
    }

    public void updateReader(Reader reader) {
        ReaderValidator.validate(reader);
        Reader existing = readerDao.findById(reader.getId());
        if (existing == null) {
            throw new NotFoundException("Khong tim thay doc gia id=" + reader.getId());
        }
        readerDao.update(reader);
    }

    public void setStatus(int readerId, String status) {
        if (!"ACTIVE".equals(status) && !"LOCKED".equals(status)) {
            throw new ValidationException("Trang thai doc gia phai la ACTIVE hoac LOCKED");
        }
        Reader reader = getById(readerId);
        reader.setStatus(status);
        readerDao.update(reader);
        // Dong bo trang thai tai khoan dang nhap.
        if (reader.getUserId() != null) {
            User user = userDao.findById(reader.getUserId());
            if (user != null) {
                user.setStatus(status);
                userDao.update(user);
            }
        }
    }

    public List<BorrowRequest> borrowHistory(int readerId) {
        getById(readerId);
        return borrowDao.findRequestsByReader(readerId);
    }
}
