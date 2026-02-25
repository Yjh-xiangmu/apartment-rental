package com.rental.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class AppointmentVO extends Appointment {
    // 扩展字段：用于前端展示
    private String houseTitle;
    private String houseCover;
    private String landlordName;
    private String userName;     // 租客名字 (给房东看)
}