package com.sau.campuscard.dao;

import com.sau.campuscard.model.Card;
import java.sql.Connection;
import java.sql.ResultSet;

public class CardDao extends BaseDao {
    private Card map(ResultSet rs) throws Exception {
        Card c = new Card();
        c.setId(rs.getLong("id")); c.setCardNo(rs.getString("card_no"));
        c.setStudentId(rs.getLong("student_id")); c.setBalance(rs.getBigDecimal("balance"));
        c.setStatus(rs.getString("status")); c.setOpenedAt(fmtTime(rs.getTimestamp("opened_at")));
        try {
            c.setStudentNo(rs.getString("student_no")); c.setStudentName(rs.getString("student_name"));
            c.setClassName(rs.getString("class_name"));
        } catch (Exception ignored) {}
        return c;
    }
    private static final String SELECT =
        "SELECT c.*, s.student_no, s.name AS student_name, s.class_name FROM cards c JOIN students s ON s.id=c.student_id ";
    public Card findByStudentId(long studentId) throws Exception {
        return queryOne(SELECT + "WHERE c.student_id=?", this::map, studentId);
    }
    public Card findByStudentIdForUpdate(Connection conn, long studentId) throws Exception {
        return queryOne(conn, SELECT + "WHERE c.student_id=? FOR UPDATE", this::map, studentId);
    }
    public Card findByCardNo(String cardNo) throws Exception {
        return queryOne(SELECT + "WHERE c.card_no=?", this::map, cardNo);
    }
    public boolean cardNoExists(Connection conn, String cardNo) throws Exception {
        return queryOne(conn, "SELECT card_no FROM cards WHERE card_no=?", rs -> rs.getString(1), cardNo) != null;
    }
}
