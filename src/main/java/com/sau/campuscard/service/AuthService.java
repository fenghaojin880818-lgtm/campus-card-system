package com.sau.campuscard.service;

import com.sau.campuscard.dao.UserDao;
import com.sau.campuscard.model.User;
import com.sau.campuscard.util.PasswordUtil;

public class AuthService {
    private final UserDao userDao = new UserDao();
    /** 登录校验：账号存在、未停用、密码哈希一致。失败抛中文提示。 */
    public User login(String username, String password) throws Exception {
        User u = userDao.findByUsername(username);
        if (u == null || !PasswordUtil.matches(password, u.getPasswordHash())) {
            throw new IllegalArgumentException("账号或密码错误");
        }
        if (u.getStatus() == null || u.getStatus() != 1) {
            throw new IllegalArgumentException("该账号已被停用，请联系管理员");
        }
        return u;
    }
    public void changePassword(long userId, String oldPassword, String newPassword) throws Exception {
        User u = userDao.findById(userId);
        if (u == null || !PasswordUtil.matches(oldPassword, u.getPasswordHash())) {
            throw new IllegalArgumentException("原密码不正确");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw new IllegalArgumentException("新密码至少 6 位");
        }
        userDao.updatePassword(userId, PasswordUtil.hash(newPassword));
    }
}
