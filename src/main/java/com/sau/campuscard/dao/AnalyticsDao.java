package com.sau.campuscard.dao;

import com.sau.campuscard.model.ChartRow;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.*;

/**
 * 统计与画像聚合查询：学校大盘、商家销售看板、学生消费画像。
 * 商家相关方法全部带 merchant_id 条件，保证只统计本店数据。
 */
public class AnalyticsDao extends BaseDao {
    private ChartRow mapRow(ResultSet rs) throws Exception {
        ChartRow r = new ChartRow();
        r.setLabel(rs.getString("label"));
        r.setAmount(rs.getBigDecimal("amount") == null ? BigDecimal.ZERO : rs.getBigDecimal("amount"));
        r.setCount(rs.getLong("cnt"));
        try { r.setAmount2(rs.getBigDecimal("amount2") == null ? BigDecimal.ZERO : rs.getBigDecimal("amount2")); }
        catch (Exception ignored) { r.setAmount2(BigDecimal.ZERO); }
        return r;
    }
    private Map<String, Object> mapOne(String sql, Object... params) throws Exception {
        Map<String, Object> m = queryOne(sql, rs -> {
            Map<String, Object> map = new LinkedHashMap<>();
            java.sql.ResultSetMetaData md = rs.getMetaData();
            for (int i = 1; i <= md.getColumnCount(); i++) {
                Object v = rs.getObject(i);
                map.put(md.getColumnLabel(i), v == null ? 0 : v);
            }
            return map;
        }, params);
        return m == null ? new LinkedHashMap<>() : m;
    }
    private static String from(LocalDate d) { return d.toString(); }
    private static String to(LocalDate d) { return d.plusDays(1).toString(); }

    /** 学校大盘汇总（发卡/状态/余额为当前值，金额与活跃为日期段内）。 */
    public Map<String, Object> schoolOverview(LocalDate start, LocalDate end) throws Exception {
        return mapOne(
          "SELECT (SELECT COUNT(*) FROM cards) AS totalCards," +
          " (SELECT COUNT(*) FROM cards WHERE status='正常') AS normalCards," +
          " (SELECT COUNT(*) FROM cards WHERE status='挂失') AS lostCards," +
          " (SELECT COUNT(*) FROM cards WHERE status='注销') AS cancelledCards," +
          " (SELECT COALESCE(SUM(balance),0) FROM cards WHERE status<>'注销') AS totalBalance," +
          " (SELECT COUNT(*) FROM students) AS totalStudents," +
          " (SELECT COUNT(*) FROM merchants) AS totalMerchants," +
          " (SELECT COUNT(*) FROM terminals WHERE status='启用') AS enabledTerminals," +
          " (SELECT COALESCE(SUM(amount),0) FROM recharges WHERE created_at>=? AND created_at<?) AS rechargeTotal," +
          " (SELECT COUNT(*) FROM recharges WHERE created_at>=? AND created_at<?) AS rechargeCount," +
          " (SELECT COALESCE(SUM(amount),0) FROM consumptions WHERE created_at>=? AND created_at<?) AS consumptionTotal," +
          " (SELECT COUNT(*) FROM consumptions WHERE created_at>=? AND created_at<?) AS consumptionCount," +
          " (SELECT COUNT(DISTINCT c.student_id) FROM consumptions co JOIN cards c ON c.card_no=co.card_no " +
          "   WHERE co.created_at>=? AND co.created_at<?) AS activeStudents",
          from(start), to(end), from(start), to(end), from(start), to(end), from(start), to(end), from(start), to(end));
    }

    public Map<String, Object> opCounts(LocalDate start, LocalDate end) throws Exception {
        return mapOne("SELECT SUM(op_type='开卡') AS openCount, SUM(op_type='挂失') AS lossCount," +
                " SUM(op_type='解挂') AS unlossCount, SUM(op_type='注销') AS cancelCount" +
                " FROM card_ops WHERE created_at>=? AND created_at<?", from(start), to(end));
    }

    public List<ChartRow> merchantRanking(LocalDate start, LocalDate end) throws Exception {
        return query("SELECT m.name AS label, COALESCE(SUM(co.amount),0) AS amount, COUNT(co.id) AS cnt" +
                " FROM merchants m LEFT JOIN terminals t ON t.merchant_id=m.id" +
                " LEFT JOIN consumptions co ON co.terminal_no=t.terminal_no AND co.created_at>=? AND co.created_at<?" +
                " GROUP BY m.id, m.name ORDER BY amount DESC", this::mapRow, from(start), to(end));
    }

    /** 按日趋势：amount=充值，amount2=消费（商家模式只统计消费）。 */
    public List<ChartRow> dailyTrend(LocalDate start, LocalDate end, Long merchantId) throws Exception {
        if (merchantId == null) {
            return query("SELECT d AS label, SUM(r) AS amount, SUM(c) AS amount2, SUM(n) AS cnt FROM (" +
                    " SELECT DATE(created_at) AS d, amount AS r, 0 AS c, 0 AS n FROM recharges WHERE created_at>=? AND created_at<?" +
                    " UNION ALL SELECT DATE(created_at), 0, amount, 1 FROM consumptions WHERE created_at>=? AND created_at<?" +
                    ") x GROUP BY d ORDER BY d", this::mapRow, from(start), to(end), from(start), to(end));
        }
        return query("SELECT DATE(co.created_at) AS label, 0 AS amount, SUM(co.amount) AS amount2, COUNT(*) AS cnt" +
                " FROM consumptions co JOIN terminals t ON t.terminal_no=co.terminal_no" +
                " WHERE t.merchant_id=? AND co.created_at>=? AND co.created_at<? GROUP BY DATE(co.created_at) ORDER BY label",
                this::mapRow, merchantId, from(start), to(end));
    }

    private static final String HOUR_CASE =
        "CASE WHEN HOUR(%s) BETWEEN 6 AND 9 THEN '早间 06-10' WHEN HOUR(%s) BETWEEN 10 AND 13 THEN '午间 10-14'" +
        " WHEN HOUR(%s) BETWEEN 14 AND 16 THEN '下午 14-17' WHEN HOUR(%s) BETWEEN 17 AND 20 THEN '晚间 17-21'" +
        " ELSE '夜间 21-06' END";
    private static final String HOUR_ORDER =
        "CASE label WHEN '早间 06-10' THEN 1 WHEN '午间 10-14' THEN 2 WHEN '下午 14-17' THEN 3" +
        " WHEN '晚间 17-21' THEN 4 ELSE 5 END";

    public List<ChartRow> hourDistribution(LocalDate start, LocalDate end, Long merchantId) throws Exception {
        String expr = String.format(HOUR_CASE, "co.created_at", "co.created_at", "co.created_at", "co.created_at");
        if (merchantId == null) {
            return query("SELECT " + expr + " AS label, SUM(co.amount) AS amount, COUNT(*) AS cnt" +
                    " FROM consumptions co WHERE co.created_at>=? AND co.created_at<? GROUP BY label ORDER BY " + HOUR_ORDER,
                    this::mapRow, from(start), to(end));
        }
        return query("SELECT " + expr + " AS label, SUM(co.amount) AS amount, COUNT(*) AS cnt" +
                " FROM consumptions co JOIN terminals t ON t.terminal_no=co.terminal_no" +
                " WHERE t.merchant_id=? AND co.created_at>=? AND co.created_at<? GROUP BY label ORDER BY " + HOUR_ORDER,
                this::mapRow, merchantId, from(start), to(end));
    }

    /** 商家销售汇总：销售额、笔数、客单价（只限本店刷卡机）。 */
    public Map<String, Object> merchantSummary(long merchantId, LocalDate start, LocalDate end) throws Exception {
        return mapOne("SELECT COALESCE(SUM(co.amount),0) AS salesTotal, COUNT(co.id) AS salesCount," +
                " COALESCE(ROUND(AVG(co.amount),2),0) AS avgAmount, COUNT(DISTINCT co.card_no) AS customerCount" +
                " FROM consumptions co JOIN terminals t ON t.terminal_no=co.terminal_no" +
                " WHERE t.merchant_id=? AND co.created_at>=? AND co.created_at<?",
                merchantId, from(start), to(end));
    }

    public List<ChartRow> terminalRanking(long merchantId, LocalDate start, LocalDate end) throws Exception {
        return query("SELECT CONCAT(t.terminal_no,' ',t.location) AS label, COALESCE(SUM(co.amount),0) AS amount, COUNT(co.id) AS cnt" +
                " FROM terminals t LEFT JOIN consumptions co ON co.terminal_no=t.terminal_no AND co.created_at>=? AND co.created_at<?" +
                " WHERE t.merchant_id=? GROUP BY t.id, t.terminal_no, t.location ORDER BY amount DESC",
                this::mapRow, from(start), to(end), merchantId);
    }

    /** 全校学生消费画像汇总。 */
    public Map<String, Object> profileSummary(LocalDate start, LocalDate end) throws Exception {
        return mapOne(
          "SELECT (SELECT COALESCE(SUM(amount),0) FROM consumptions WHERE created_at>=? AND created_at<?) AS consumptionTotal," +
          " (SELECT COUNT(*) FROM consumptions WHERE created_at>=? AND created_at<?) AS consumptionCount," +
          " (SELECT COUNT(DISTINCT c.student_id) FROM consumptions co JOIN cards c ON c.card_no=co.card_no" +
          "   WHERE co.created_at>=? AND co.created_at<?) AS activeStudents," +
          " (SELECT COALESCE(ROUND(AVG(amount),2),0) FROM consumptions WHERE created_at>=? AND created_at<?) AS avgTransaction," +
          " (SELECT COALESCE(SUM(amount),0) FROM recharges WHERE created_at>=? AND created_at<?) AS rechargeTotal," +
          " (SELECT COUNT(*) FROM recharges WHERE created_at>=? AND created_at<?) AS rechargeCount," +
          " (SELECT COALESCE(ROUND(AVG(amount),2),0) FROM recharges WHERE created_at>=? AND created_at<?) AS avgRecharge," +
          " (SELECT COUNT(DISTINCT card_no) FROM recharges WHERE created_at>=? AND created_at<?) AS rechargeStudents," +
          " (SELECT COALESCE(ROUND(AVG(balance),2),0) FROM cards WHERE status<>'注销') AS avgBalance",
          from(start), to(end), from(start), to(end), from(start), to(end), from(start), to(end),
          from(start), to(end), from(start), to(end), from(start), to(end), from(start), to(end));
    }

    /** 消费频次分布：日期段内每名学生消费笔数分桶（含 0 次学生）。 */
    public List<ChartRow> frequencyDistribution(LocalDate start, LocalDate end) throws Exception {
        return query("SELECT CASE WHEN n=0 THEN '0 次' WHEN n<=5 THEN '1-5 次' WHEN n<=10 THEN '6-10 次'" +
                " WHEN n<=20 THEN '11-20 次' ELSE '20 次以上' END AS label, 0 AS amount, COUNT(*) AS cnt FROM (" +
                " SELECT s.id, COUNT(co.id) AS n FROM students s LEFT JOIN cards c ON c.student_id=s.id" +
                " LEFT JOIN consumptions co ON co.card_no=c.card_no AND co.created_at>=? AND co.created_at<?" +
                " GROUP BY s.id) x GROUP BY label ORDER BY MIN(n)", this::mapRow, from(start), to(end));
    }

    /** 余额区间分布（正常+挂失卡）。 */
    public List<ChartRow> balanceDistribution() throws Exception {
        return query("SELECT CASE WHEN balance<20 THEN '20 元以下' WHEN balance<50 THEN '20-50 元'" +
                " WHEN balance<100 THEN '50-100 元' WHEN balance<200 THEN '100-200 元' ELSE '200 元以上' END AS label," +
                " SUM(balance) AS amount, COUNT(*) AS cnt FROM cards WHERE status<>'注销'" +
                " GROUP BY label ORDER BY MIN(balance)", this::mapRow);
    }

    /** 单个学生画像汇总（全时段累计）。 */
    public Map<String, Object> studentProfile(String studentNo) throws Exception {
        return mapOne(
          "SELECT s.student_no AS studentNo, s.name AS studentName, s.class_name AS className," +
          " c.card_no AS cardNo, c.balance AS balance, c.status AS cardStatus," +
          " (SELECT COALESCE(SUM(amount),0) FROM consumptions WHERE card_no=c.card_no) AS consumptionTotal," +
          " (SELECT COUNT(*) FROM consumptions WHERE card_no=c.card_no) AS consumptionCount," +
          " (SELECT COALESCE(ROUND(AVG(amount),2),0) FROM consumptions WHERE card_no=c.card_no) AS avgTransaction," +
          " (SELECT COALESCE(SUM(amount),0) FROM recharges WHERE card_no=c.card_no) AS rechargeTotal," +
          " (SELECT COUNT(*) FROM recharges WHERE card_no=c.card_no) AS rechargeCount," +
          " (SELECT COALESCE(ROUND(AVG(amount),2),0) FROM recharges WHERE card_no=c.card_no) AS avgRecharge," +
          " (SELECT DATE_FORMAT(MAX(created_at),'%Y-%m-%d %H:%i') FROM consumptions WHERE card_no=c.card_no) AS lastConsumptionAt" +
          " FROM students s LEFT JOIN cards c ON c.student_id=s.id WHERE s.student_no=?", studentNo);
    }

    public List<ChartRow> studentMerchantPreference(String cardNo) throws Exception {
        return query("SELECT m.name AS label, SUM(co.amount) AS amount, COUNT(*) AS cnt FROM consumptions co" +
                " JOIN terminals t ON t.terminal_no=co.terminal_no JOIN merchants m ON m.id=t.merchant_id" +
                " WHERE co.card_no=? GROUP BY m.id, m.name ORDER BY amount DESC", this::mapRow, cardNo);
    }
    public List<ChartRow> studentTerminalPreference(String cardNo) throws Exception {
        return query("SELECT CONCAT(t.terminal_no,' ',t.location) AS label, SUM(co.amount) AS amount, COUNT(*) AS cnt" +
                " FROM consumptions co JOIN terminals t ON t.terminal_no=co.terminal_no" +
                " WHERE co.card_no=? GROUP BY t.id, t.terminal_no, t.location ORDER BY cnt DESC, amount DESC LIMIT 5",
                this::mapRow, cardNo);
    }
    public List<ChartRow> studentHourPreference(String cardNo) throws Exception {
        String expr = String.format(HOUR_CASE, "co.created_at", "co.created_at", "co.created_at", "co.created_at");
        return query("SELECT " + expr + " AS label, SUM(co.amount) AS amount, COUNT(*) AS cnt" +
                " FROM consumptions co WHERE co.card_no=? GROUP BY label ORDER BY " + HOUR_ORDER, this::mapRow, cardNo);
    }
}
