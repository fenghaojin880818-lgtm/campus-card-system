package com.sau.campuscard.service;

import com.sau.campuscard.dao.CardDao;
import com.sau.campuscard.model.Card;
import com.sau.campuscard.util.DBUtil;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * 卡务核心业务：开卡/重开、挂失/解挂/注销、充值、模拟消费。
 * “改余额或状态 + 写记录”在同一 JDBC 事务内完成，失败回滚；
 * 充值/消费先 SELECT ... FOR UPDATE 锁卡行，防止并发超扣。
 */
public class CardService {
    private final CardDao cardDao = new CardDao();

    private interface TxWork<T> { T run(Connection c) throws Exception; }
    private <T> T inTx(TxWork<T> work) throws Exception {
        try (Connection c = DBUtil.getConnection()) {
            c.setAutoCommit(false);
            try {
                T result = work.run(c);
                c.commit();
                return result;
            } catch (Exception e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }
    private void exec(Connection c, String sql, Object... params) throws Exception {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            ps.executeUpdate();
        }
    }
    private Long studentIdByNo(Connection c, String studentNo) throws Exception {
        try (PreparedStatement ps = c.prepareStatement("SELECT id FROM students WHERE student_no=?")) {
            ps.setString(1, studentNo);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getLong(1) : null; }
        }
    }

    /** 开卡：学生必须存在、一学生一卡；注销后重开复用原卡号、余额清零。返回卡号。 */
    public String openCard(String studentNo, String operator) throws Exception {
        return inTx(c -> {
            Long studentId = studentIdByNo(c, studentNo);
            if (studentId == null) throw new IllegalArgumentException("学生信息不存在，无法开卡（请先由管理员维护学生信息）");
            Card existing = cardDao.findByStudentIdForUpdate(c, studentId);
            if (existing != null) {
                if (!"注销".equals(existing.getStatus())) {
                    throw new IllegalArgumentException("该学生已有校园卡（卡号 " + existing.getCardNo() + "，状态" + existing.getStatus() + "），不能重复开卡");
                }
                exec(c, "UPDATE cards SET status='正常', balance=0.00, opened_at=NOW() WHERE id=?", existing.getId());
                exec(c, "INSERT INTO card_ops(card_no,op_type,operator) VALUES(?,'开卡',?)", existing.getCardNo(), operator);
                return existing.getCardNo();
            }
            String suffix = studentNo.length() > 6 ? studentNo.substring(studentNo.length() - 6) : studentNo;
            String cardNo = "XYK-" + suffix;
            int seq = 2;
            while (cardDao.cardNoExists(c, cardNo)) { cardNo = "XYK-" + suffix + "-" + (seq++); }
            exec(c, "INSERT INTO cards(card_no,student_id,balance,status,opened_at) VALUES(?,?,0.00,'正常',NOW())", cardNo, studentId);
            exec(c, "INSERT INTO card_ops(card_no,op_type,operator) VALUES(?,'开卡',?)", cardNo, operator);
            return cardNo;
        });
    }

    /** 挂失/解挂/注销，含状态流转校验。 */
    public void changeStatus(String studentNo, String op, String operator) throws Exception {
        inTx(c -> {
            Long studentId = studentIdByNo(c, studentNo);
            if (studentId == null) throw new IllegalArgumentException("学生信息不存在");
            Card card = cardDao.findByStudentIdForUpdate(c, studentId);
            if (card == null) throw new IllegalArgumentException("该学生尚未开卡");
            String target;
            if ("挂失".equals(op)) {
                if (!"正常".equals(card.getStatus())) throw new IllegalArgumentException("只有正常状态的卡可以挂失，当前状态：" + card.getStatus());
                target = "挂失";
            } else if ("解挂".equals(op)) {
                if (!"挂失".equals(card.getStatus())) throw new IllegalArgumentException("只有挂失状态的卡可以解挂，当前状态：" + card.getStatus());
                target = "正常";
            } else if ("注销".equals(op)) {
                if ("注销".equals(card.getStatus())) throw new IllegalArgumentException("该卡已注销，不能重复注销");
                target = "注销";
            } else {
                throw new IllegalArgumentException("未知卡务操作：" + op);
            }
            exec(c, "UPDATE cards SET status=? WHERE id=?", target, card.getId());
            exec(c, "INSERT INTO card_ops(card_no,op_type,operator) VALUES(?,?,?)", card.getCardNo(), op, operator);
            return null;
        });
    }

    /** 充值：注销卡不可充值；金额已在上层校验大于 0。返回充值后余额。 */
    public BigDecimal recharge(String studentNo, BigDecimal amount, String operator) throws Exception {
        return inTx(c -> {
            Long studentId = studentIdByNo(c, studentNo);
            if (studentId == null) throw new IllegalArgumentException("学生信息不存在");
            Card card = cardDao.findByStudentIdForUpdate(c, studentId);
            if (card == null) throw new IllegalArgumentException("该学生尚未开卡，不能充值");
            if ("注销".equals(card.getStatus())) throw new IllegalArgumentException("注销状态的校园卡不能充值");
            exec(c, "UPDATE cards SET balance=balance+? WHERE id=?", amount, card.getId());
            exec(c, "INSERT INTO recharges(card_no,amount,operator) VALUES(?,?,?)", card.getCardNo(), amount, operator);
            return card.getBalance().add(amount);
        });
    }

    /** 学生模拟消费：卡须正常、刷卡机须启用、金额不超余额。返回消费后余额。 */
    public BigDecimal consume(long studentId, String terminalNo, BigDecimal amount) throws Exception {
        return inTx(c -> {
            Card card = cardDao.findByStudentIdForUpdate(c, studentId);
            if (card == null) throw new IllegalArgumentException("你尚未开卡，不能消费");
            if (!"正常".equals(card.getStatus())) throw new IllegalArgumentException("校园卡当前为" + card.getStatus() + "状态，不能消费");
            String termStatus = null;
            try (PreparedStatement ps = c.prepareStatement("SELECT status FROM terminals WHERE terminal_no=?")) {
                ps.setString(1, terminalNo);
                try (ResultSet rs = ps.executeQuery()) { if (rs.next()) termStatus = rs.getString(1); }
            }
            if (termStatus == null) throw new IllegalArgumentException("刷卡机不存在：" + terminalNo);
            if (!"启用".equals(termStatus)) throw new IllegalArgumentException("刷卡机 " + terminalNo + " 已停用，不能消费");
            if (amount.compareTo(card.getBalance()) > 0) {
                throw new IllegalArgumentException("余额不足：当前余额 ¥" + card.getBalance() + "，消费金额 ¥" + amount);
            }
            exec(c, "UPDATE cards SET balance=balance-? WHERE id=?", amount, card.getId());
            exec(c, "INSERT INTO consumptions(card_no,terminal_no,amount) VALUES(?,?,?)", card.getCardNo(), terminalNo, amount);
            return card.getBalance().subtract(amount);
        });
    }
}
