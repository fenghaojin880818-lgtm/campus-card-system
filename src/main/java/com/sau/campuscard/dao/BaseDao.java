package com.sau.campuscard.dao;

import com.sau.campuscard.util.DBUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** JDBC 基础封装：统一 PreparedStatement 参数绑定，防止 SQL 注入。 */
public abstract class BaseDao {
    protected interface RowMapper<T> { T map(ResultSet rs) throws Exception; }

    protected <T> List<T> query(String sql, RowMapper<T> mapper, Object... params) throws Exception {
        try (Connection c = DBUtil.getConnection()) { return query(c, sql, mapper, params); }
    }
    protected <T> List<T> query(Connection c, String sql, RowMapper<T> mapper, Object... params) throws Exception {
        List<T> list = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapper.map(rs));
            }
        }
        return list;
    }
    protected <T> T queryOne(String sql, RowMapper<T> mapper, Object... params) throws Exception {
        List<T> list = query(sql, mapper, params);
        return list.isEmpty() ? null : list.get(0);
    }
    protected <T> T queryOne(Connection c, String sql, RowMapper<T> mapper, Object... params) throws Exception {
        List<T> list = query(c, sql, mapper, params);
        return list.isEmpty() ? null : list.get(0);
    }
    protected int update(String sql, Object... params) throws Exception {
        try (Connection c = DBUtil.getConnection()) { return update(c, sql, params); }
    }
    protected int update(Connection c, String sql, Object... params) throws Exception {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            return ps.executeUpdate();
        }
    }
    protected long insert(String sql, Object... params) throws Exception {
        try (Connection c = DBUtil.getConnection()) { return insert(c, sql, params); }
    }
    protected long insert(Connection c, String sql, Object... params) throws Exception {
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, params);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) { return rs.next() ? rs.getLong(1) : 0L; }
        }
    }
    private void bind(PreparedStatement ps, Object... params) throws Exception {
        for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
    }
    protected static Long getLong(ResultSet rs, String col) throws Exception {
        long v = rs.getLong(col);
        return rs.wasNull() ? null : v;
    }
    protected static String fmtTime(Timestamp ts) {
        return ts == null ? "" : ts.toLocalDateTime().toString().replace('T', ' ');
    }
}
