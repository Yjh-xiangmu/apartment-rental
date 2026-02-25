package com.rental.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.rental.common.Result;
import com.rental.entity.User;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
public interface UserService extends IService<User> {

    // 登录业务
    Result login(String username, String password);

    // 注册业务
    Result register(User user);

}