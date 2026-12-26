package com.sau.campuscard.dao;

import com.sau.campuscard.model.Student;
import java.sql.ResultSet;
import java.util.List;

public class StudentDao extends BaseDao {
    private Student map(ResultSet rs) throws Exception {
        Student s = new Student();
        s.setId(rs.getLong("id")); s.setStudentNo(rs.getString("student_no"));
        s.setName(rs.getString("name")); s.setClassName(rs.getString("class_name"));
        try {
            s.setCardNo(rs.getString("card_no")); s.setBalance(rs.getBigDecimal("balance"));
            s.setCardStatus(rs.getString("card_status"));
            s.setOpenedAt(fmtTime(rs.getTimestamp("opened_at")));
        } catch (Exception ignored) {}
        return s;
    }
    private static final String SELECT =
        "SELECT s.*, c.card_no, c.balance, c.status AS card_status, c.opened_at FROM students s " +
        "LEFT JOIN cards c ON c.student_id=s.id ";
    public List<Student> list(String keyword) throws Exception {
        String kw = "%" + (keyword == null ? "" : keyword) + "%";
        return query(SELECT + "WHERE s.student_no LIKE ? OR s.name LIKE ? OR s.class_name LIKE ? ORDER BY s.student_no",
                this::map, kw, kw, kw);
    }
    public Student findById(long id) throws Exception { return queryOne(SELECT + "WHERE s.id=?", this::map, id); }
    public Student findByNo(String no) throws Exception { return queryOne(SELECT + "WHERE s.student_no=?", this::map, no); }
    public long insert(Student s) throws Exception {
        return insert("INSERT INTO students(student_no,name,class_name) VALUES(?,?,?)",
                s.getStudentNo(), s.getName(), s.getClassName());
    }
    public void update(Student s) throws Exception {
        update("UPDATE students SET student_no=?,name=?,class_name=? WHERE id=?",
                s.getStudentNo(), s.getName(), s.getClassName(), s.getId());
    }
    public void delete(long id) throws Exception { update("DELETE FROM students WHERE id=?", id); }
}
