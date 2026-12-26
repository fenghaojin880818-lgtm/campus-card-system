package com.sau.campuscard.servlet;

import com.sau.campuscard.dao.AnalyticsDao;
import com.sau.campuscard.dao.MerchantDao;
import com.sau.campuscard.dao.RecordDao;
import com.sau.campuscard.dao.TerminalDao;
import com.sau.campuscard.model.User;
import com.sau.campuscard.service.AnalyticsService;
import com.sau.campuscard.util.WebUtil;
import javax.servlet.ServletException;
import javax.servlet.http.*;
import java.io.IOException;
import java.time.LocalDate;

/**
 * 商家视角——看自身销售：今日/本月/自选日期段销售额与笔数、客单价、
 * 按刷卡机排行、近30天趋势、消费时段分布、本店消费记录。
 * 所有查询都以登录账号关联的 merchant_id 限定，绝不串到其他商家。
 */
public class MerchantServlet extends BaseServlet {
    private final MerchantDao merchantDao = new MerchantDao();
    private final RecordDao recordDao = new RecordDao();
    private final TerminalDao terminalDao = new TerminalDao();
    private final AnalyticsDao analyticsDao = new AnalyticsDao();
    private final AnalyticsService analyticsService = new AnalyticsService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            User u = currentUser(req);
            if (u.getMerchantId() == null) throw new IllegalArgumentException("当前账号未关联商家，请联系管理员");
            long merchantId = u.getMerchantId();
            LocalDate today = LocalDate.now();
            LocalDate monthStart = today.withDayOfMonth(1);
            LocalDate end = WebUtil.dateParam(req, "end", today);
            LocalDate start = WebUtil.dateParam(req, "start", monthStart);
            if (start.isAfter(end)) { LocalDate t = start; start = end; end = t; }
            req.setAttribute("start", start.toString());
            req.setAttribute("end", end.toString());
            req.setAttribute("merchant", merchantDao.findById(merchantId));
            req.setAttribute("terminals", terminalDao.listByMerchant(merchantId));
            req.setAttribute("todaySummary", analyticsDao.merchantSummary(merchantId, today, today));
            req.setAttribute("monthSummary", analyticsDao.merchantSummary(merchantId, monthStart, today));
            req.setAttribute("rangeSummary", analyticsDao.merchantSummary(merchantId, start, end));
            req.setAttribute("terminalRanking", analyticsService.applyPercent(analyticsDao.terminalRanking(merchantId, start, end)));
            LocalDate trendStart = today.minusDays(29);
            req.setAttribute("trendStart", trendStart.toString());
            req.setAttribute("dailyTrend", analyticsService.fillDaily(
                    analyticsDao.dailyTrend(trendStart, today, merchantId), trendStart, today));
            req.setAttribute("hourDistribution", analyticsService.applyPercent(
                    analyticsDao.hourDistribution(start, end, merchantId)));
            req.setAttribute("records", recordDao.consumptionsByMerchant(merchantId, start, end, 100));
            forward(req, resp, "merchant/home.jsp");
        } catch (Exception e) {
            req.setAttribute("errorMessage", friendly(e));
            forward(req, resp, "error.jsp");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            User u = currentUser(req);
            if (u.getMerchantId() == null) throw new IllegalArgumentException("当前账号未关联商家");
            if (!"/terminal-status".equals(req.getPathInfo())) throw new IllegalArgumentException("未知操作");
            long id;
            try {
                id = Long.parseLong(req.getParameter("terminalId"));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("刷卡机编号无效");
            }
            String status = req.getParameter("status");
            if (!"启用".equals(status) && !"停用".equals(status)) {
                throw new IllegalArgumentException("刷卡机状态无效");
            }
            if (terminalDao.updateMerchantStatus(id, u.getMerchantId(), status) == 0) {
                throw new IllegalArgumentException("未找到可管理的刷卡机");
            }
            WebUtil.success(req, "刷卡机已" + status);
        } catch (Exception e) {
            WebUtil.error(req, friendly(e));
        }
        redirect(req, resp, "/merchant/home");
    }
}
