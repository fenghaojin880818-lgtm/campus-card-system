package com.sau.campuscard.servlet;

import com.sau.campuscard.dao.*;
import com.sau.campuscard.model.*;
import com.sau.campuscard.service.AuthService;
import com.sau.campuscard.service.CardService;
import com.sau.campuscard.util.WebUtil;
import javax.servlet.ServletException;
import javax.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;

/** 学生视角：只能看本人卡、余额与记录；模拟消费；改密码。 */
public class StudentServlet extends BaseServlet {
    private final StudentDao studentDao = new StudentDao();
    private final CardDao cardDao = new CardDao();
    private final RecordDao recordDao = new RecordDao();
    private final TerminalDao terminalDao = new TerminalDao();
    private final CardService cardService = new CardService();
    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            User u = currentUser(req);
            if (u.getStudentId() == null) throw new IllegalArgumentException("当前账号未关联学生信息，请联系管理员");
            Student s = studentDao.findById(u.getStudentId());
            Card card = cardDao.findByStudentId(u.getStudentId());
            req.setAttribute("student", s);
            req.setAttribute("card", card);
            req.setAttribute("terminals", terminalDao.listEnabled());
            if (card != null) {
                req.setAttribute("recharges", recordDao.rechargesByCard(card.getCardNo(), 50));
                req.setAttribute("consumptions", recordDao.consumptionsByCard(card.getCardNo(), 50));
            }
            forward(req, resp, "student/home.jsp");
        } catch (Exception e) {
            req.setAttribute("errorMessage", friendly(e));
            forward(req, resp, "error.jsp");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String p = req.getPathInfo() == null ? "" : req.getPathInfo();
        User u = currentUser(req);
        try {
            if (p.equals("/consume")) {
                if (u.getStudentId() == null) throw new IllegalArgumentException("当前账号未关联学生信息");
                BigDecimal amount = WebUtil.moneyParam(req, "amount");
                BigDecimal balance = cardService.consume(u.getStudentId(), WebUtil.param(req, "terminalNo"), amount);
                WebUtil.success(req, "消费成功 ¥" + amount + "，剩余余额 ¥" + balance);
            } else if (p.equals("/password")) {
                String oldPwd = req.getParameter("oldPassword") == null ? "" : req.getParameter("oldPassword");
                String newPwd = req.getParameter("newPassword") == null ? "" : req.getParameter("newPassword");
                String confirm = req.getParameter("confirmPassword") == null ? "" : req.getParameter("confirmPassword");
                if (!newPwd.equals(confirm)) throw new IllegalArgumentException("两次输入的新密码不一致");
                authService.changePassword(u.getId(), oldPwd, newPwd);
                WebUtil.success(req, "密码修改成功，下次登录请使用新密码");
            } else {
                throw new IllegalArgumentException("未知操作");
            }
        } catch (Exception e) {
            WebUtil.error(req, friendly(e));
        }
        redirect(req, resp, "/student/home");
    }
}
