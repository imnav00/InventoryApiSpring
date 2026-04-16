package com.infy.inventrack.service;

import com.infy.inventrack.dao.AuditLogDao;

import java.util.logging.Level;
import java.util.logging.Logger;

public class AuditService {
    private static final Logger LOGGER = Logger.getLogger(AuditService.class.getName());

    private final AuditLogDao auditLogDao;

    public AuditService(AuditLogDao auditLogDao) {
        this.auditLogDao = auditLogDao;
    }

    public void log(String operation, String entityType, String entityKey, int userId, String message) {
        auditLogDao.log(operation, entityType, entityKey, userId, message);
        LOGGER.log(Level.INFO, "{0} {1} [{2}] by user {3}: {4}",
                new Object[]{operation, entityType, entityKey, userId, message});
    }
}
