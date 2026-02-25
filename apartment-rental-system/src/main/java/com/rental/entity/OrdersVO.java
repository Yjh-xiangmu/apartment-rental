package com.rental.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class OrdersVO extends Orders {
    private String houseTitle;
    private String houseCover;
    private String landlordName; // 房东名
    private String userName;     // 租客名
}