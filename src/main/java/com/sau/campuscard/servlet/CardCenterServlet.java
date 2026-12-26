package com.sau.campuscard.servlet;

import com.sau.campuscard.dao.RecordDao;
import com.sau.campuscard.dao.StudentDao;
import com.sau.campuscard.model.Student;
import com.sau.campuscard.service.CardService;
import com.sau.campuscard.util.WebUtil;
import javax.servlet.ServletException;
import javax.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** 卡务中心视角：查学生、开卡、挂失/解挂/注销、充值。 */
public class CardCenterServlet extends BaseServlet {
    private final StudentDao studentDao = new StudentDao();
    private final RecordDao recordDao = new RecordDao();
    private final CardService cardService = new CardService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            String p = req.getPathInfo() == null ? "/students" : req.getPathInfo();
            if (p.equals("/") || p.equals("/students")) {
                String q = WebUtil.param(req, "q");
                req.setAttribute("q", q);
                req.setAttribute("students", studentDao.list(q));
                forward(req, resp, "card/students.jsp");
            } else if (p.equals("/detail")) {
                String studentNo = WebUtil.param(req, "studentNo");
                Student s = studentDao.findByNo(studentNo);
                if (s == null) throw new IllegalArgumentException("学生信息不存在：" + studentNo);
                req.setAttribute("student", s);
                if (s.getCardNo() != null) {
                    req.setAttribute("recharges", recordDao.rechargesByCard(s.getCardNo(), 50));
                    req.setAttribute("consumptions", recordDao.consumptionsByCard(s.getCardNo(), 50));
                    req.setAttribute("ops", recordDao.opsByCard(s.getCardNo(), 50));
                }
                forward(req, resp, "card/detail.jsp");
            } else {
                resp.sendError(404);
            }
        } catch (Exception e) {
            req.setAttribute("errorMessage", friendly(e));
            forward(req, resp, "error.jsp");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String p = req.getPathInfo() == null ? "" : req.getPathInfo();
        String studentNo = WebUtil.param(req, "studentNo");
        String operator = currentUser(req).getUsername();
        try {
            switch (p) {
                case "/open": {
                    String cardNo = cardService.openCard(studentNo, operator);
                    WebUtil.success(req, "开卡成功，卡号：" + cardNo);
                    break;
                }
                case "/loss": cardService.changeStatus(studentNo, "挂失", operator); WebUtil.success(req, "挂失成功"); break;
                case "/unloss": cardService.changeStatus(studentNo, "解挂", operator); WebUtil.success(req, "解挂成功，卡已恢复正常"); break;
                case "/cancel": cardService.changeStatus(studentNo, "注销", operator); WebUtil.success(req, "注销成功"); break;
                case "/recharge": {
                    BigDecimal amount = WebUtil.moneyParam(req, "amount");
                    BigDecimal balance = cardService.recharge(studentNo, amount, operator);
                    WebUtil.success(req, "充值成功 ¥" + amount + "，当前余额 ¥" + balance);
                    break;
                }
                default: throw new IllegalArgumentException("未知卡务操作");
            }
        } catch (Exception e) {
            WebUtil.error(req, friendly(e));
        }
        String back = studentNo.isEmpty() ? "/card/students"
                : "/card/detail?studentNo=" + URLEncoder.encode(studentNo, StandardCharsets.UTF_8);
        redirect(req, resp, back);
    }
}
