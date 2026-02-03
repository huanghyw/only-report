package com.onlyreport.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.onlyreport.entity.User;

/**
 * 用户服务接口
 */
public interface UserService extends IService<User> {

    /**
     * 根据用户名查询用户
     */
    User getByUsername(String username);

    /**
     * 注册用户
     */
    void register(String username, String password, String nickname);

    /**
     * 修改密码
     */
    void changePassword(Long userId, String oldPassword, String newPassword);
}
