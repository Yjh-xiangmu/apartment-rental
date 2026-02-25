package com.rental.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("sys_user") // 👈 核心修改：这里改成你真实的表名 sys_user
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;
    private String password;
    private String realName; // 注意：数据库里应该是 real_name
    private String role;
    private String phone;
    private String avatar;

    private Integer status; // 0:正常, 1:封禁

    private LocalDateTime createTime; // 注意：数据库里应该是 create_time
}