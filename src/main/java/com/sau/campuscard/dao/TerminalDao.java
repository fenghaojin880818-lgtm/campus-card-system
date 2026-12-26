package com.sau.campuscard.dao;

import com.sau.campuscard.model.Terminal;
import java.sql.ResultSet;
import java.util.List;

public class TerminalDao extends BaseDao {
    private Terminal map(ResultSet rs) throws Exception {
        Terminal t = new Terminal();
        t.setId(rs.getLong("id")); t.setTerminalNo(rs.getString("terminal_no"));
        t.setLocation(rs.getString("location")); t.setMerchantId(rs.getLong("merchant_id"));
        t.setStatus(rs.getString("status"));
        try { t.setMerchantName(rs.getString("merchant_name")); } catch (Exception ignored) {}
        return t;
    }
    private static final String SELECT =
        "SELECT t.*, m.name AS merchant_name FROM terminals t JOIN merchants m ON m.id=t.merchant_id ";
    public List<Terminal> list(String keyword) throws Exception {
        String kw = "%" + (keyword == null ? "" : keyword) + "%";
        return query(SELECT + "WHERE t.terminal_no LIKE ? OR t.location LIKE ? OR m.name LIKE ? ORDER BY t.terminal_no",
                this::map, kw, kw, kw);
    }
    public List<Terminal> listEnabled() throws Exception {
        return query(SELECT + "WHERE t.status='启用' ORDER BY t.terminal_no", this::map);
    }
    public List<Terminal> listByMerchant(long merchantId) throws Exception {
        return query(SELECT + "WHERE t.merchant_id=? ORDER BY t.terminal_no", this::map, merchantId);
    }
    public int updateMerchantStatus(long id, long merchantId, String status) throws Exception {
        return update("UPDATE terminals SET status=? WHERE id=? AND merchant_id=?", status, id, merchantId);
    }
    public Terminal findById(long id) throws Exception { return queryOne(SELECT + "WHERE t.id=?", this::map, id); }
    public Terminal findByNo(String no) throws Exception { return queryOne(SELECT + "WHERE t.terminal_no=?", this::map, no); }
    public long insert(Terminal t) throws Exception {
        return insert("INSERT INTO terminals(terminal_no,location,merchant_id,status) VALUES(?,?,?,?)",
                t.getTerminalNo(), t.getLocation(), t.getMerchantId(), t.getStatus());
    }
    public void update(Terminal t) throws Exception {
        update("UPDATE terminals SET terminal_no=?,location=?,merchant_id=?,status=? WHERE id=?",
                t.getTerminalNo(), t.getLocation(), t.getMerchantId(), t.getStatus(), t.getId());
    }
    public void delete(long id) throws Exception { update("DELETE FROM terminals WHERE id=?", id); }
}
