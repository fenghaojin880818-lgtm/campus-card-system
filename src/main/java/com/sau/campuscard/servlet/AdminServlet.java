package com.sau.campuscard.servlet;

import com.sau.campuscard.dao.*;
import com.sau.campuscard.model.*;
import com.sau.campuscard.service.AnalyticsService;
import com.sau.campuscard.util.PasswordUtil;
import com.sau.campuscard.util.WebUtil;
import javax.servlet.ServletException;
import javax.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Map;

/** 管理员（学校视角）：基础信息管理、整体大盘、数据统计、学生消费画像。 */
public class AdminServlet extends BaseServlet {
    private final UserDao userDao = new UserDao();
    private final StudentDao studentDao = new StudentDao();
    private final MerchantDao merchantDao = new MerchantDao();
    private final TerminalDao terminalDao = new TerminalDao();
    private final RecordDao recordDao = new RecordDao();
    private final AnalyticsDao analyticsDao = new AnalyticsDao();
    private final AnalyticsService analyticsService = new AnalyticsService();

    private String path(HttpServletRequest req) {
        String p = req.getPathInfo();
        return p == null ? "/dashboard" : p;
    }
    private LocalDate[] range(HttpServletRequest req, int defaultDays) {
        LocalDate end = WebUtil.dateParam(req, "end", LocalDate.now());
        LocalDate start = WebUtil.dateParam(req, "start", end.minusDays(defaultDays - 1L));
        if (start.isAfter(end)) { LocalDate t = start; start = end; end = t; }
        req.setAttribute("start", start.toString());
        req.setAttribute("end", end.toString());
        return new LocalDate[]{start, end};
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            switch (path(req)) {
                case "/": case "/dashboard": dashboard(req, resp); break;
                case "/users": users(req, resp); break;
                case "/students": students(req, resp); break;
                case "/merchants": merchants(req, resp); break;
                case "/terminals": terminals(req, resp); break;
                case "/stats": stats(req, resp); break;
                case "/profile": profile(req, resp); break;
                default: resp.sendError(404);
            }
        } catch (Exception e) {
            req.setAttribute("errorMessage", friendly(e));
            forward(req, resp, "error.jsp");
        }
    }

    /** 学校整体大盘。 */
    private void dashboard(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        LocalDate[] r = range(req, 30);
        req.setAttribute("overview", analyticsDao.schoolOverview(r[0], r[1]));
        req.setAttribute("opCounts", analyticsDao.opCounts(r[0], r[1]));
        req.setAttribute("merchantRanking", analyticsService.applyPercent(analyticsDao.merchantRanking(r[0], r[1])));
        req.setAttribute("hourDistribution", analyticsService.applyPercent(analyticsDao.hourDistribution(r[0], r[1], null)));
        req.setAttribute("dailyTrend", analyticsService.fillDaily(analyticsDao.dailyTrend(r[0], r[1], null), r[0], r[1]));
        forward(req, resp, "admin/dashboard.jsp");
    }

    /** 原任务书数据统计：时间段开卡/挂失/注销数量 + 充值/消费总额 + 按日明细。 */
    private void stats(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        LocalDate[] r = range(req, 30);
        req.setAttribute("overview", analyticsDao.schoolOverview(r[0], r[1]));
        req.setAttribute("opCounts", analyticsDao.opCounts(r[0], r[1]));
        req.setAttribute("dailyTrend", analyticsService.fillDaily(analyticsDao.dailyTrend(r[0], r[1], null), r[0], r[1]));
        forward(req, resp, "admin/stats.jsp");
    }

    /** 学生消费画像：全校汇总 + 单个学生画像。 */
    private void profile(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        LocalDate[] r = range(req, 30);
        Map<String, Object> summary = analyticsDao.profileSummary(r[0], r[1]);
        BigDecimal total = new BigDecimal(String.valueOf(summary.getOrDefault("consumptionTotal", 0)));
        long active = ((Number) summary.getOrDefault("activeStudents", 0)).longValue();
        summary.put("avgPerActiveStudent", active == 0 ? BigDecimal.ZERO
                : total.divide(BigDecimal.valueOf(active), 2, RoundingMode.HALF_UP));
        long rechargeStudents = ((Number) summary.getOrDefault("rechargeStudents", 0)).longValue();
        long rechargeCount = ((Number) summary.getOrDefault("rechargeCount", 0)).longValue();
        summary.put("avgRechargeTimes", rechargeStudents == 0 ? BigDecimal.ZERO
                : BigDecimal.valueOf(rechargeCount).divide(BigDecimal.valueOf(rechargeStudents), 2, RoundingMode.HALF_UP));
        req.setAttribute("summary", summary);
        req.setAttribute("frequency", analyticsService.applyPercent(analyticsDao.frequencyDistribution(r[0], r[1])));
        req.setAttribute("balanceDist", analyticsService.applyPercent(analyticsDao.balanceDistribution()));
        req.setAttribute("merchantPref", analyticsService.applyPercent(analyticsDao.merchantRanking(r[0], r[1])));
        req.setAttribute("hourPref", analyticsService.applyPercent(analyticsDao.hourDistribution(r[0], r[1], null)));
        String q = WebUtil.param(req, "q");
        req.setAttribute("q", q);
        req.setAttribute("students", studentDao.list(q));
        String studentNo = WebUtil.param(req, "studentNo");
        if (!studentNo.isEmpty()) {
            Map<String, Object> p = analyticsDao.studentProfile(studentNo);
            req.setAttribute("profile", p);
            Object cardNo = p.get("cardNo");
            if (cardNo != null && !"0".equals(String.valueOf(cardNo))) {
                String cn = String.valueOf(cardNo);
                req.setAttribute("studentMerchantPref", analyticsService.applyPercent(analyticsDao.studentMerchantPreference(cn)));
                req.setAttribute("studentTerminalPref", analyticsService.applyPercent(analyticsDao.studentTerminalPreference(cn)));
                req.setAttribute("studentHourPref", analyticsService.applyPercent(analyticsDao.studentHourPreference(cn)));
                req.setAttribute("recentConsumptions", recordDao.consumptionsByCard(cn, 10));
                req.setAttribute("recentRecharges", recordDao.rechargesByCard(cn, 10));
            }
        }
        forward(req, resp, "admin/profile.jsp");
    }

    private void users(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String q = WebUtil.param(req, "q");
        req.setAttribute("q", q);
        req.setAttribute("users", userDao.list(q));
        req.setAttribute("merchants", merchantDao.list(""));
        Long editId = WebUtil.longParam(req, "edit");
        if (editId != null) req.setAttribute("editUser", userDao.findById(editId));
        forward(req, resp, "admin/users.jsp");
    }
    private void students(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String q = WebUtil.param(req, "q");
        req.setAttribute("q", q);
        req.setAttribute("students", studentDao.list(q));
        Long editId = WebUtil.longParam(req, "edit");
        if (editId != null) req.setAttribute("editStudent", studentDao.findById(editId));
        forward(req, resp, "admin/students.jsp");
    }
    private void merchants(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String q = WebUtil.param(req, "q");
        req.setAttribute("q", q);
        req.setAttribute("merchants", merchantDao.list(q));
        Long editId = WebUtil.longParam(req, "edit");
        if (editId != null) req.setAttribute("editMerchant", merchantDao.findById(editId));
        forward(req, resp, "admin/merchants.jsp");
    }
    private void terminals(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String q = WebUtil.param(req, "q");
        req.setAttribute("q", q);
        req.setAttribute("terminals", terminalDao.list(q));
        req.setAttribute("merchants", merchantDao.list(""));
        Long editId = WebUtil.longParam(req, "edit");
        if (editId != null) req.setAttribute("editTerminal", terminalDao.findById(editId));
        forward(req, resp, "admin/terminals.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String p = path(req);
        String back = "/admin/dashboard";
        try {
            if (p.startsWith("/users")) { back = "/admin/users"; userAction(req, p); }
            else if (p.startsWith("/students")) { back = "/admin/students"; studentAction(req, p); }
            else if (p.startsWith("/merchants")) { back = "/admin/merchants"; merchantAction(req, p); }
            else if (p.startsWith("/terminals")) { back = "/admin/terminals"; terminalAction(req, p); }
            else throw new IllegalArgumentException("未知操作");
        } catch (Exception e) {
            WebUtil.error(req, friendly(e));
        }
        redirect(req, resp, back);
    }

    private void userAction(HttpServletRequest req, String p) throws Exception {
        Long id = WebUtil.longParam(req, "id");
        if (p.endsWith("/delete")) {
            if (id != null && id == currentUser(req).getId()) throw new IllegalArgumentException("不能删除当前登录的管理员账号");
            userDao.delete(id); WebUtil.success(req, "用户已删除"); return;
        }
        if (p.endsWith("/toggle")) {
            if (id != null && id == currentUser(req).getId()) throw new IllegalArgumentException("不能停用当前登录的管理员账号");
            User u = userDao.findById(id);
            userDao.setStatus(id, u.getStatus() == 1 ? 0 : 1);
            WebUtil.success(req, "用户状态已更新"); return;
        }
        if (p.endsWith("/reset")) {
            String pwd = WebUtil.param(req, "newPassword");
            if (pwd.isEmpty()) pwd = "123456";
            if (pwd.length() < 6) throw new IllegalArgumentException("新密码至少 6 位");
            userDao.updatePassword(id, PasswordUtil.hash(pwd));
            WebUtil.success(req, "密码已重置为：" + pwd); return;
        }
        // save
        String role = WebUtil.param(req, "role");
        Long studentId = null, merchantId = null;
        if ("STUDENT".equals(role)) {
            Student s = studentDao.findByNo(WebUtil.param(req, "studentNo"));
            if (s == null) throw new IllegalArgumentException("关联学生不存在，请填写正确的学号");
            studentId = s.getId();
        }
        if ("MERCHANT".equals(role)) {
            merchantId = WebUtil.longParam(req, "merchantId");
            if (merchantId == null) throw new IllegalArgumentException("商家账号必须关联一个商家");
        }
        int status = "0".equals(WebUtil.param(req, "status")) ? 0 : 1;
        if (id == null) {
            String username = WebUtil.param(req, "username");
            String password = WebUtil.param(req, "password");
            if (username.isEmpty()) throw new IllegalArgumentException("请输入账号");
            if (password.length() < 6) throw new IllegalArgumentException("初始密码至少 6 位");
            User u = new User();
            u.setUsername(username); u.setPasswordHash(PasswordUtil.hash(password));
            u.setRole(role); u.setStatus(status); u.setStudentId(studentId); u.setMerchantId(merchantId);
            userDao.insert(u);
            WebUtil.success(req, "用户已添加：" + username);
        } else {
            if (id == currentUser(req).getId() && (!"ADMIN".equals(role) || status == 0)) {
                throw new IllegalArgumentException("不能把当前登录的管理员改成其他角色或停用");
            }
            User u = userDao.findById(id);
            u.setRole(role); u.setStatus(status); u.setStudentId(studentId); u.setMerchantId(merchantId);
            userDao.update(u);
            WebUtil.success(req, "用户已更新");
        }
    }

    private void studentAction(HttpServletRequest req, String p) throws Exception {
        Long id = WebUtil.longParam(req, "id");
        if (p.endsWith("/delete")) { studentDao.delete(id); WebUtil.success(req, "学生已删除"); return; }
        Student s = new Student();
        s.setId(id); s.setStudentNo(WebUtil.param(req, "studentNo"));
        s.setName(WebUtil.param(req, "name")); s.setClassName(WebUtil.param(req, "className"));
        if (s.getStudentNo().isEmpty() || s.getName().isEmpty() || s.getClassName().isEmpty()) {
            throw new IllegalArgumentException("学号、姓名、班级均不能为空");
        }
        if (id == null) {
            long newId = studentDao.insert(s);
            if ("1".equals(WebUtil.param(req, "createAccount")) && userDao.findByUsername(s.getStudentNo()) == null) {
                User u = new User();
                u.setUsername(s.getStudentNo()); u.setPasswordHash(PasswordUtil.hash("123456"));
                u.setRole("STUDENT"); u.setStatus(1); u.setStudentId(newId);
                userDao.insert(u);
                WebUtil.success(req, "学生已添加，并已创建登录账号（学号 / 123456）");
            } else {
                WebUtil.success(req, "学生已添加");
            }
        } else {
            studentDao.update(s); WebUtil.success(req, "学生信息已更新");
        }
    }

    private void merchantAction(HttpServletRequest req, String p) throws Exception {
        Long id = WebUtil.longParam(req, "id");
        if (p.endsWith("/delete")) { merchantDao.delete(id); WebUtil.success(req, "商家已删除"); return; }
        Merchant m = new Merchant();
        m.setId(id); m.setName(WebUtil.param(req, "name"));
        m.setLocation(WebUtil.param(req, "location")); m.setContact(WebUtil.param(req, "contact"));
        if (m.getName().isEmpty() || m.getLocation().isEmpty()) throw new IllegalArgumentException("商家名称和地点不能为空");
        if (id == null) {
            long newId = merchantDao.insert(m);
            String account = WebUtil.param(req, "account");
            if (!account.isEmpty()) {
                User u = new User();
                u.setUsername(account); u.setPasswordHash(PasswordUtil.hash("123456"));
                u.setRole("MERCHANT"); u.setStatus(1); u.setMerchantId(newId);
                userDao.insert(u);
                WebUtil.success(req, "商家已添加，并已创建商家账号（" + account + " / 123456）");
            } else WebUtil.success(req, "商家已添加");
        } else {
            merchantDao.update(m); WebUtil.success(req, "商家信息已更新");
        }
    }

    private void terminalAction(HttpServletRequest req, String p) throws Exception {
        Long id = WebUtil.longParam(req, "id");
        if (p.endsWith("/delete")) { terminalDao.delete(id); WebUtil.success(req, "刷卡机已删除"); return; }
        Terminal t = new Terminal();
        t.setId(id); t.setTerminalNo(WebUtil.param(req, "terminalNo"));
        t.setLocation(WebUtil.param(req, "location"));
        t.setMerchantId(WebUtil.longParam(req, "merchantId"));
        t.setStatus("停用".equals(WebUtil.param(req, "status")) ? "停用" : "启用");
        if (t.getTerminalNo().isEmpty() || t.getLocation().isEmpty() || t.getMerchantId() == null) {
            throw new IllegalArgumentException("机号、地点、所属商家均不能为空");
        }
        if (id == null) { terminalDao.insert(t); WebUtil.success(req, "刷卡机已添加"); }
        else { terminalDao.update(t); WebUtil.success(req, "刷卡机已更新"); }
    }
}
