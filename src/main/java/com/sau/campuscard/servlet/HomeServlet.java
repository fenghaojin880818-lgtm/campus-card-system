package com.sau.campuscard.servlet;

import com.sau.campuscard.model.User;
import javax.servlet.http.*;
import java.io.IOException;

public class HomeServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession s = req.getSession(false);
        User u = s == null ? null : (User) s.getAttribute("currentUser");
        redirect(req, resp, u == null ? "/login" : homePath(u.getRole()));
    }
}
