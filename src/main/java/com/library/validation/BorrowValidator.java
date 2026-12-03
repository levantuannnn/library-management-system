package com.library.validation;

import com.library.exception.ValidationException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Validation server-side cho yeu cau muon sach. */
public final class BorrowValidator {

    private BorrowValidator() {
    }

    public static void validateRequest(int readerId, List<Integer> copyIds) {
        if (readerId <= 0) {
            throw new ValidationException("Doc gia khong hop le");
        }
        validateCopyIds(copyIds);
    }

    public static void validateCopyIds(List<Integer> copyIds) {
        if (copyIds == null || copyIds.isEmpty()) {
            throw new ValidationException("Vui long chon it nhat 1 ban sao de muon");
        }
        Set<Integer> seen = new HashSet<>();
        for (Integer id : copyIds) {
            if (id == null || id <= 0) {
                throw new ValidationException("Ma ban sao khong hop le");
            }
            if (!seen.add(id)) {
                throw new ValidationException("Khong duoc chon trung 1 ban sao");
            }
        }
    }

    public static void validateRenew(int detailId) {
        if (detailId <= 0) {
            throw new ValidationException("Chi tiet muon khong hop le");
        }
    }
}
