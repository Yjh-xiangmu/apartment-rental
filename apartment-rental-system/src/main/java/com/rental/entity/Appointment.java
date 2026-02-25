package com.rental.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat; // 🔴 记得引入这个包
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("appointment")
public class Appointment {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;     // 租客ID
    private Long houseId;    // 房源ID
    private Long landlordId; // 房东ID

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime appointTime; // 预约时间

    private String message;            // 留言

    // 状态: 0-待确认, 1-已同意, 2-已拒绝, 3-已完成
    private Integer status;

    private LocalDateTime createTime;
}