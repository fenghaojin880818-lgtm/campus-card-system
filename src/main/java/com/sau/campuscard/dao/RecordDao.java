package com.sau.campuscard.dao;

import com.sau.campuscard.model.*;
import java.time.LocalDate;
import java.util.List;

public class RecordDao extends BaseDao {
    public List<Recharge> rechargesByCard(String cardNo, int limit) throws Exception {
        return query("SELECT r.*, s.name AS student_name FROM recharges r JOIN cards c ON c.card_no=r.card_no " +
                "JOIN students s ON s.id=c.student_id WHERE r.card_no=? ORDER BY r.created_at DESC LIMIT ?",
            rs -> { Recharge r = new Recharge(); r.setId(rs.getLong("id")); r.setCardNo(rs.getString("card_no"));
                r.setStudentName(rs.getString("student_name")); r.setAmount(rs.getBigDecimal("amount"));
                r.setOperator(rs.getString("operator")); r.setCreatedAt(fmtTime(rs.getTimestamp("created_at"))); return r; },
            cardNo, limit);
    }
    private Consumption mapConsumption(java.sql.ResultSet rs) throws Exception {
        Consumption c = new Consumption();
        c.setId(rs.getLong("id")); c.setCardNo(rs.getString("card_no"));
        c.setTerminalNo(rs.getString("terminal_no")); c.setAmount(rs.getBigDecimal("amount"));
        c.setCreatedAt(fmtTime(rs.getTimestamp("created_at")));
        try { c.setStudentNo(rs.getString("student_no")); c.setStudentName(rs.getString("student_name"));
              c.setMerchantName(rs.getString("merchant_name")); c.setLocation(rs.getString("location")); }
        catch (Exception ignored) {}
        return c;
    }
    private static final String CONS_SELECT =
        "SELECT co.*, s.student_no, s.name AS student_name, m.name AS merchant_name, t.location " +
        "FROM consumptions co JOIN cards c ON c.card_no=co.card_no JOIN students s ON s.id=c.student_id " +
        "JOIN terminals t ON t.terminal_no=co.terminal_no JOIN merchants m ON m.id=t.merchant_id ";
    public List<Consumption> consumptionsByCard(String cardNo, int limit) throws Exception {
        return query(CONS_SELECT + "WHERE co.card_no=? ORDER BY co.created_at DESC LIMIT ?",
                this::mapConsumption, cardNo, limit);
    }
    /** 商家只能查自己刷卡机的记录：用 merchant_id 在 SQL 层限定范围。 */
    public List<Consumption> consumptionsByMerchant(long merchantId, LocalDate start, LocalDate end, int limit) throws Exception {
        return query(CONS_SELECT + "WHERE t.merchant_id=? AND co.created_at>=? AND co.created_at<? " +
                "ORDER BY co.created_at DESC LIMIT ?",
                this::mapConsumption, merchantId, start.toString(), end.plusDays(1).toString(), limit);
    }
    public List<CardOp> opsByCard(String cardNo, int limit) throws Exception {
        return query("SELECT * FROM card_ops WHERE card_no=? ORDER BY created_at DESC LIMIT ?",
            rs -> { CardOp o = new CardOp(); o.setId(rs.getLong("id")); o.setCardNo(rs.getString("card_no"));
                o.setOpType(rs.getString("op_type")); o.setOperator(rs.getString("operator"));
                o.setCreatedAt(fmtTime(rs.getTimestamp("created_at"))); return o; },
            cardNo, limit);
    }
}
