package com.rental.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
public class FavoriteVO extends Favorite {
    // 冗余房源信息，用于列表展示
    private String houseTitle;
    private String houseCover;
    private BigDecimal rentPrice;
    private String address;
    private String houseType;
}