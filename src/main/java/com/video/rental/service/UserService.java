package com.video.rental.service;

import com.video.rental.dao.UserDao;
import com.video.rental.model.User;

/** 用户登录业务：用户名密码校验，演示环境使用明文比对。 */
public class UserService {
    private final UserDao userDao = new UserDao();

    public User login(String username, String password) {
        if (username == null || username.trim().isEmpty()
                || password == null || password.isEmpty()) {
            return null;
        }
        User u = userDao.findByUsername(username.trim());
        if (u != null && u.getPassword().equals(password)) {
            return u;
        }
        return null;
    }
}
