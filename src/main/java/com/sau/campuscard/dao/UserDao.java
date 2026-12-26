package com.sau.campuscard.dao;

import com.sau.campuscard.model.User;
import java.sql.ResultSet;
import java.util.List;

public class UserDao extends BaseDao {
    private User map(ResultSet rs) throws Exception {
        User u = new User();
        u.setId(rs.getLong("id")); u.setUsername(rs.getString("username"));
        u.setPasswordHash(rs.getString("password_hash")); u.setRole(rs.getString("role"));
        u.setStatus(rs.getInt("status")); u.setStudentId(getLong(rs, "student_id"));
        u.setMerchantId(getLong(rs, "merchant_id"));
        try { u.setStudentNo(rs.getString("student_no")); } catch (Exception ignored) {}
        try { u.setStudentName(rs.getString("student_name")); } catch (Exception ignored) {}
        try { u.setMerchantName(rs.getString("merchant_name")); } catch (Exception ignored) {}
        u.setRoleName(roleName(u.getRole()));
        return u;
    }
    public static String roleName(String role) {
        if ("ADMIN".equals(role)) return "系统管理员（学校）";
        if ("CARD".equals(role)) return "卡务中心";
        if ("STUDENT".equals(role)) return "学生";
        if ("MERCHANT".equals(role)) return "商家";
        return role;
    }
    private static final String SELECT =
        "SELECT u.*, s.student_no, s.name AS student_name, m.name AS merchant_name FROM users u " +
        "LEFT JOIN students s ON s.id=u.student_id LEFT JOIN merchants m ON m.id=u.merchant_id ";
    public User findByUsername(String username) throws Exception {
        return queryOne(SELECT + "WHERE u.username=?", this::map, username);
    }
    public User findById(long id) throws Exception {
        return queryOne(SELECT + "WHERE u.id=?", this::map, id);
    }
    public List<User> list(String keyword) throws Exception {
        String kw = "%" + (keyword == null ? "" : keyword) + "%";
        return query(SELECT + "WHERE u.username LIKE ? OR s.name LIKE ? OR m.name LIKE ? ORDER BY u.id",
                this::map, kw, kw, kw);
    }
    public long insert(User u) throws Exception {
        return insert("INSERT INTO users(username,password_hash,role,status,student_id,merchant_id) VALUES(?,?,?,?,?,?)",
                u.getUsername(), u.getPasswordHash(), u.getRole(), u.getStatus(), u.getStudentId(), u.getMerchantId());
    }
    public void update(User u) throws Exception {
        update("UPDATE users SET role=?,status=?,student_id=?,merchant_id=? WHERE id=?",
                u.getRole(), u.getStatus(), u.getStudentId(), u.getMerchantId(), u.getId());
    }
    public void updatePassword(long id, String hash) throws Exception {
        update("UPDATE users SET password_hash=? WHERE id=?", hash, id);
    }
    public void setStatus(long id, int status) throws Exception {
        update("UPDATE users SET status=? WHERE id=?", status, id);
    }
    public void delete(long id) throws Exception { update("DELETE FROM users WHERE id=?", id); }
}
