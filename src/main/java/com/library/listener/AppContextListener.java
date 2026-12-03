package com.library.listener;

import com.library.util.DbUtil;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.sql.Connection;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Kiem tra ket noi DB luc khoi dong. Chi log loi, KHONG crash app
 * (de Tomcat van len duoc khi DB chua san sang).
 */
@WebListener
public class AppContextListener implements ServletContextListener {

    private static final Logger LOG = Logger.getLogger(AppContextListener.class.getName());

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        LOG.info("Library Management System dang khoi dong...");
        try (Connection conn = DbUtil.getConnection()) {
            if (conn.isValid(5)) {
                LOG.info("Ket noi CSDL thanh cong: " + conn.getCatalog());
            } else {
                LOG.warning("Ket noi CSDL khong hop le (isValid=false). App van chay, kiem tra lai cau hinh DB.");
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "KHONG ket noi duoc CSDL luc khoi dong (app van chay): " + e.getMessage(), e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        LOG.info("Library Management System da dung.");
    }
}
