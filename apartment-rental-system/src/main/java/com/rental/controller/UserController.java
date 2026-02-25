package com.rental.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.rental.common.Result;
import com.rental.entity.User;
import com.rental.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    // 1. 登录
    @PostMapping("/login")
    public Result login(@RequestBody User user) {
        QueryWrapper<User> query = new QueryWrapper<>();
        query.eq("username", user.getUsername());
        User one = userService.getOne(query);

        if (one == null) return Result.error("用户不存在");
        if (!one.getPassword().equals(user.getPassword())) return Result.error("密码错误");
        if (one.getStatus() == 1) return Result.error("账号已被封禁");

        return Result.success(one);
    }

    // 2. 注册
    @PostMapping("/register")
    public Result register(@RequestBody User user) {
        QueryWrapper<User> query = new QueryWrapper<>();
        query.eq("username", user.getUsername());
        if (userService.count(query) > 0) return Result.error("用户名已存在");

        user.setCreateTime(LocalDateTime.now());
        user.setStatus(0); // 默认正常
        userService.save(user);
        return Result.success(user);
    }

    // =========== 🔴 管理员接口补全 ===========

    // 3. 获取所有用户列表 (支持搜索)
    @GetMapping("/list")
    public Result list(@RequestParam(required = false) String query) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        if (query != null && !query.isEmpty()) {
            wrapper.like("username", query).or().like("real_name", query);
        }
        wrapper.orderByDesc("create_time");
        return Result.success(userService.list(wrapper));
    }

    // 4. 封禁/解封
    @PostMapping("/status")
    public Result updateStatus(@RequestParam Long id, @RequestParam Integer status) {
        User user = userService.getById(id);
        if (user == null) return Result.error("用户不存在");
        if ("ADMIN".equals(user.getRole())) return Result.error("无法封禁管理员");

        user.setStatus(status);
        userService.updateById(user);
        return Result.success("操作成功");
    }

    // 5. 删除用户
    @PostMapping("/delete")
    public Result delete(@RequestParam Long id) {
        User user = userService.getById(id);
        if ("ADMIN".equals(user.getRole())) return Result.error("无法删除管理员");
        userService.removeById(id);
        return Result.success("删除成功");
    }
    // 6. 修改个人资料
    @PostMapping("/update")
    public Result update(@RequestBody User user) {
        if (user.getId() == null) {
            return Result.error("用户ID不能为空");
        }
        // updateById 是 MyBatis-Plus 自带的方法，可以直接根据 ID 更新传过来的数据
        boolean success = userService.updateById(user);
        return success ? Result.success("资料更新成功") : Result.error("资料更新失败");
    }
}