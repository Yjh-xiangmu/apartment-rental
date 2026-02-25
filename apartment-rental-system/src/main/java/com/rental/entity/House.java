package com.rental.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("house")
public class House {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;       // 房源标题
    private Long landlordId;    // 房东ID
    private Long regionId;      // 地区ID
    private String address;     // 详细地址
    private BigDecimal rentPrice; // 租金
    private String houseType;   // 户型
    private String tags;        // 标签 (逗号分隔)
    private String description; // 描述
    private String coverImage;  // 封面图
    private String imageUrls;   // 轮播图 (逗号分隔)

    // 状态: 0-未发布, 1-已发布, 2-已出租, 3-下架
    private Integer status;
    private String certificateImage;
    // 是否推荐: 0-否, 1-是
    private Integer isRecommend;

    private LocalDateTime createTime;
}