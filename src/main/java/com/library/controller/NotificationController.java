package com.library.controller;

import com.library.model.User;
import com.library.service.NotificationService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** NotificationController: /notifications/* — xem và đánh dấu đã đọc thông báo. */
@WebServlet("/notifications/*")
public class NotificationController extends BaseController {

    private final NotificationService notificationService = new NotificationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!requireLogin(req, resp)) {
            return;
        }
        User user = sessionUser(req);
        boolean unreadOnly = "true".equals(param(req, "unreadOnly"));
        req.setAttribute("notifications", notificationService.listForUser(user.getId(), unreadOnly));
        req.setAttribute("unreadOnly", unreadOnly);
        req.setAttribute("pageTitle", "Thông báo của tôi");
        forward(req, resp, "/views/reader/notifications.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!requireLogin(req, resp) || !checkCsrf(req, resp)) {
            return;
        }
        if ("/mark-read".equals(pathInfo(req))) {
            int id = parseInt(req.getParameter("id"), 0);
            try {
                notificationService.markRead(id, sessionUser(req).getId());
            } catch (Exception e) {
                handleError(req, resp, e, "/notifications/list");
                return;
            }
            redirect(req, resp, "/notifications/list");
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }
}
