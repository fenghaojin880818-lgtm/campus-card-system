package com.sau.campuscard.servlet;

import com.sau.campuscard.model.User;
import com.sau.campuscard.util.WebUtil;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

public abstract class BaseServlet extends HttpServlet {
    protected User currentUser(HttpServletRequest req) {
        return (User) req.getSession().getAttribute("currentUser");
    }
    protected void forward(HttpServletRequest req, HttpServletResponse resp, String view)
            throws ServletException, IOException {
        WebUtil.moveFlash(req);
        req.getRequestDispatcher("/WEB-INF/views/" + view).forward(req, resp);
    }
    protected void redirect(HttpServletRequest req, HttpServletResponse resp, String path) throws IOException {
        resp.sendRedirect(req.getContextPath() + path);
    }
    /** 把异常转成友好中文提示：业务校验原样显示，唯一约束/外键给出可理解说明。 */
    protected String friendly(Exception e) {
        if (e instanceof IllegalArgumentException) return e.getMessage();
        Throwable t = e;
        while (t != null) {
            if (t instanceof SQLException) {
                SQLException sql = (SQLException) t;
                String msg = sql.getMessage() == null ? "" : sql.getMessage();
                if (msg.contains("Duplicate entry")) return "保存失败：该编号/账号已存在，请勿重复添加";
                if (msg.contains("foreign key constraint") || sql.getErrorCode() == 1451) {
                    return "操作失败：该数据已被其他记录引用（如已有校园卡/刷卡机/消费记录），不能直接删除";
                }
                if (msg.contains("Communications link failure") || msg.contains("Access denied")
                        || msg.contains("Packet for query is too large") || msg.contains("Connection refused")
                        || msg.contains("Unknown database")) {
                    return "数据库连接失败：请确认 MySQL 已启动、已执行 sql/campus_card.sql，并检查 db.properties 的账号密码";
                }
                return "数据库操作失败：" + msg;
            }
            t = t.getCause();
        }
        return "操作失败：" + (e.getMessage() == null ? e.toString() : e.getMessage());
    }
    public static String homePath(String role) {
        if ("ADMIN".equals(role)) return "/admin/dashboard";
        if ("CARD".equals(role)) return "/card/students";
        if ("STUDENT".equals(role)) return "/student/home";
        if ("MERCHANT".equals(role)) return "/merchant/home";
        return "/login";
    }
}
