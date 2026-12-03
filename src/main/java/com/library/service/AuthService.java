package com.library.service;

import com.library.dao.UserDao;
import com.library.exception.NotFoundException;
import com.library.exception.UnauthorizedException;
import com.library.exception.ValidationException;
import com.library.model.User;
import com.library.util.PasswordUtil;

/** Xac thuc / doi mat khau. */
public class AuthService {

    private final UserDao userDao;

    public AuthService() {
        this.userDao = new UserDao();
    }

    public AuthService(UserDao userDao) {
        this.userDao = userDao;
    }

    /** Dang nhap: sai username/mat khau deu tra cung 1 thong bao (khong lo thong tin). */
    public User login(String username, String rawPassword) {
        if (username == null || username.isBlank() || rawPassword == null || rawPassword.isBlank()) {
            throw new UnauthorizedException("Ten dang nhap hoac mat khau khong dung");
        }
        User user = userDao.findByUsername(username.trim());
        if (user == null || !PasswordUtil.check(rawPassword, user.getPasswordHash())) {
            throw new UnauthorizedException("Ten dang nhap hoac mat khau khong dung");
        }
        if (!"ACTIVE".equals(user.getStatus())) {
            throw new UnauthorizedException("Tai khoan da bi khoa, vui long lien he thu thu");
        }
        return user;
    }

    public void changePassword(int userId, String oldPw, String newPw) {
        User user = getUserById(userId);
        if (oldPw == null || !PasswordUtil.check(oldPw, user.getPasswordHash())) {
            throw new UnauthorizedException("Mat khau cu khong dung");
        }
        if (newPw == null || newPw.length() < 8) {
            throw new ValidationException("Mat khau moi phai co it nhat 8 ky tu");
        }
        if (PasswordUtil.check(newPw, user.getPasswordHash())) {
            throw new ValidationException("Mat khau moi phai khac mat khau cu");
        }
        userDao.updatePassword(userId, PasswordUtil.hash(newPw));
    }

    public User getUserById(int id) {
        User user = userDao.findById(id);
        if (user == null) {
            throw new NotFoundException("Khong tim thay nguoi dung id=" + id);
        }
        return user;
    }
}
