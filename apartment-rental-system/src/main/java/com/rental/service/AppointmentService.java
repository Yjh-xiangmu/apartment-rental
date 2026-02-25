package com.rental.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.rental.common.Result;
import com.rental.entity.Appointment;
import com.rental.entity.AppointmentVO; // 引入 VO
import java.util.List;

public interface AppointmentService extends IService<Appointment> {
    Result createAppointment(Appointment appointment);

    // 新增：查询某用户的预约列表 (包含房源信息)
    List<AppointmentVO> getMyAppointments(Long userId);
    List<AppointmentVO> getLandlordAppointments(Long landlordId);

    // 新增：审核预约 (id: 预约ID, status: 1同意/2拒绝)
    Result auditAppointment(Long id, Integer status);
}