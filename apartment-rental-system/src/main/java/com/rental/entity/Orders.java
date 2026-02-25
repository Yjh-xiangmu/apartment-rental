package com.rental.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("orders")
public class Orders {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String orderNo;     // 订单号 (唯一)
    private Long userId;        // 租客ID
    private Long houseId;       // 房源ID
    private Long landlordId;    // 房东ID
    private BigDecimal amount;  // 租金金额

    // 状态: 0-待确认(待支付), 1-租赁中(已签约), 2-已到期/完成, 3-已取消
    private Integer status;

    private String contractUrl; // 合同文件链接

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate; // 起租日期

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;   // 结束日期

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}