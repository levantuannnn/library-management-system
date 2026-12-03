package com.library.service;

import com.library.dao.SettingsDao;
import com.library.exception.NotFoundException;
import com.library.exception.ValidationException;

import java.util.Map;

/** Doc / cap nhat system_settings. */
public class SettingsService {

    private final SettingsDao settingsDao;

    public SettingsService() {
        this.settingsDao = new SettingsDao();
    }

    public SettingsService(SettingsDao settingsDao) {
        this.settingsDao = settingsDao;
    }

    public Map<String, String> getAll() {
        return settingsDao.getAll();
    }

    public String get(String key) {
        return settingsDao.get(key);
    }

    public void update(String key, String value) {
        if (key == null || key.isBlank()) {
            throw new ValidationException("Key setting khong duoc trong");
        }
        if (value == null) {
            throw new ValidationException("Gia tri setting khong duoc null");
        }
        if (!settingsDao.update(key.trim(), value.trim())) {
            throw new NotFoundException("Khong tim thay setting: " + key);
        }
    }
}
