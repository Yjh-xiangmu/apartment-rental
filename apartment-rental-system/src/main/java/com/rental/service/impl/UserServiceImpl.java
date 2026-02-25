package com.rental.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rental.common.Result;
import com.rental.entity.User;
import com.rental.mapper.UserMapper;
import com.rental.service.UserService;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Override
    public Result login(String username, String password) {
        // 1. 构建查询条件：用户名 && 密码
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        queryWrapper.eq("password", password); // 注意：实际项目中密码需要加密(如MD5)，这里为了演示方便暂且用明文

        // 2. 查询数据库
        User user = this.getOne(queryWrapper);

        // 3. 判断结果
        if (user == null) {
            return Result.error("用户名或密码错误");
        }

        // 登录成功，返回用户信息
        return Result.success("登录成功", user);
    }

    @Override
    public Result register(User user) {
        // 1. 检查用户名是否已存在
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", user.getUsername());

        long count = this.count(queryWrapper);
        if (count > 0) {
            return Result.error("用户名已存在，请更换");
        }

        // 2. 设置默认头像（如果没有的话）
        if (user.getAvatar() == null) {
            user.setAvatar("https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png"); // 默认头像
        }

        // 3. 保存到数据库
        boolean save = this.save(user);

        if (save) {
            return Result.success("注册成功", user);
        } else {
            return Result.error("注册失败，请稍后重试");
        }
    }
}