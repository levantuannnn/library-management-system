package com.library.service;

import com.library.dao.AuditLogDao;
import com.library.model.AuditLog;

import java.util.List;

/** Doc nhat ky kiem toan (chi doc, ghi log nam o cac Service nghiep vu). */
public class AuditLogService {

    private final AuditLogDao auditLogDao;

    public AuditLogService() {
        this(new AuditLogDao());
    }

    public AuditLogService(AuditLogDao auditLogDao) {
        this.auditLogDao = auditLogDao;
    }

    public List<AuditLog> listRecent(int limit) {
        return auditLogDao.findRecent(limit <= 0 ? 100 : limit);
    }
}
