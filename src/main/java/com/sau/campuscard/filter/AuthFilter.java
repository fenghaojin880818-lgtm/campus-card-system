package com.sau.campuscard.filter;

import com.sau.campuscard.model.User;
import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 登录与角色权限过滤器：
 * /admin/* 仅管理员（学校视角），/card/* 仅卡务中心，
 * /student/* 仅学生，/merchant/* 仅商家；未登录跳登录页，越权返回 403。
 */
public class AuthFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        String path = req.getRequestURI().substring(req.getContextPath().length());
        String requiredRole = null;
        if (path.equals("/admin") || path.startsWith("/admin/")) requiredRole = "ADMIN";
        else if (path.equals("/card") || path.startsWith("/card/")) requiredRole = "CARD";
        else if (path.equals("/student") || path.startsWith("/student/")) requiredRole = "STUDENT";
        else if (path.equals("/merchant") || path.startsWith("/merchant/")) requiredRole = "MERCHANT";
        if (requiredRole != null) {
            HttpSession session = req.getSession(false);
            User user = session == null ? null : (User) session.getAttribute("currentUser");
            if (user == null) {
                resp.sendRedirect(req.getContextPath() + "/login");
                return;
            }
            if (!requiredRole.equals(user.getRole())) {
                resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
                req.setAttribute("errorMessage", "你当前的角色无权访问该页面");
                req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, resp);
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
