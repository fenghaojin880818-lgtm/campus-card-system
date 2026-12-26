package com.sau.campuscard.servlet;

import com.sau.campuscard.model.User;
import com.sau.campuscard.service.AuthService;
import com.sau.campuscard.util.WebUtil;
import javax.servlet.ServletException;
import javax.servlet.http.*;
import java.io.IOException;

public class LoginServlet extends BaseServlet {
    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (req.getRequestURI().endsWith("/logout")) {
            HttpSession s = req.getSession(false);
            if (s != null) s.invalidate();
            redirect(req, resp, "/login");
            return;
        }
        HttpSession s = req.getSession(false);
        User u = s == null ? null : (User) s.getAttribute("currentUser");
        if (u != null) { redirect(req, resp, homePath(u.getRole())); return; }
        forward(req, resp, "login.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = WebUtil.param(req, "username");
        String password = req.getParameter("password") == null ? "" : req.getParameter("password");
        try {
            User u = authService.login(username, password);
            req.getSession(true).setAttribute("currentUser", u);
            redirect(req, resp, homePath(u.getRole()));
        } catch (Exception e) {
            req.setAttribute("errorMessage", friendly(e));
            req.setAttribute("username", username);
            forward(req, resp, "login.jsp");
        }
    }
}
