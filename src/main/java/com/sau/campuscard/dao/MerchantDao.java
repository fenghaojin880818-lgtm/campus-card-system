package com.sau.campuscard.dao;

import com.sau.campuscard.model.Merchant;
import java.sql.ResultSet;
import java.util.List;

public class MerchantDao extends BaseDao {
    private Merchant map(ResultSet rs) throws Exception {
        Merchant m = new Merchant();
        m.setId(rs.getLong("id")); m.setName(rs.getString("name"));
        m.setLocation(rs.getString("location")); m.setContact(rs.getString("contact"));
        try { m.setTerminalCount(rs.getInt("terminal_count")); } catch (Exception ignored) {}
        return m;
    }
    private static final String SELECT =
        "SELECT m.*, (SELECT COUNT(*) FROM terminals t WHERE t.merchant_id=m.id) AS terminal_count FROM merchants m ";
    public List<Merchant> list(String keyword) throws Exception {
        String kw = "%" + (keyword == null ? "" : keyword) + "%";
        return query(SELECT + "WHERE m.name LIKE ? OR m.location LIKE ? ORDER BY m.id", this::map, kw, kw);
    }
    public Merchant findById(long id) throws Exception { return queryOne(SELECT + "WHERE m.id=?", this::map, id); }
    public long insert(Merchant m) throws Exception {
        return insert("INSERT INTO merchants(name,location,contact) VALUES(?,?,?)",
                m.getName(), m.getLocation(), m.getContact());
    }
    public void update(Merchant m) throws Exception {
        update("UPDATE merchants SET name=?,location=?,contact=? WHERE id=?",
                m.getName(), m.getLocation(), m.getContact(), m.getId());
    }
    public void delete(long id) throws Exception { update("DELETE FROM merchants WHERE id=?", id); }
}
