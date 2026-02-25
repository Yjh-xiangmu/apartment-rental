package com.rental.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.rental.common.Result;
import com.rental.entity.Appointment;
import com.rental.entity.AppointmentVO;
import com.rental.entity.House;
import com.rental.entity.User;
import com.rental.mapper.HouseMapper;
import com.rental.mapper.UserMapper;
import com.rental.service.AppointmentService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/appointment")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    // 注入 Mapper 以便为管理员组装详细信息
    @Autowired
    private HouseMapper houseMapper;
    @Autowired
    private UserMapper userMapper;

    // ================== 租客接口 ==================

    // 1. 发起预约 (租客)
    @PostMapping("/add")
    public Result add(@RequestBody Appointment appointment) {
        if (appointment.getUserId() == null || appointment.getHouseId() == null) {
            return Result.error("参数不完整");
        }

        // 自动补全房东ID
        House house = houseMapper.selectById(appointment.getHouseId());
        if (house == null) return Result.error("房源不存在");

        appointment.setLandlordId(house.getLandlordId());
        appointment.setCreateTime(LocalDateTime.now());
        appointment.setStatus(0); // 0: 待确认

        boolean save = appointmentService.save(appointment);
        return save ? Result.success("预约提交成功") : Result.error("提交失败");
    }

    // 2. 查询我的预约 (租客)
    @GetMapping("/my")
    public Result myAppointments(@RequestParam Long userId) {
        List<AppointmentVO> list = appointmentService.getMyAppointments(userId);
        return Result.success(list);
    }

    // ================== 房东接口 ==================

    // 3. 查询收到的预约 (房东)
    @GetMapping("/landlord")
    public Result landlordAppointments(@RequestParam Long landlordId) {
        List<AppointmentVO> list = appointmentService.getLandlordAppointments(landlordId);
        return Result.success(list);
    }

    // 4. 审核预约 (房东: 1同意, 2拒绝)
    @PostMapping("/audit")
    public Result audit(@RequestParam Long id, @RequestParam Integer status) {
        Appointment appointment = appointmentService.getById(id);
        if (appointment == null) return Result.error("预约不存在");

        appointment.setStatus(status);
        appointmentService.updateById(appointment);
        return Result.success("操作成功");
    }

    // ================== 管理员接口 (Admin) ==================

    // 5. 查看全平台预约记录 (用于监管)
    @GetMapping("/admin/list")
    public Result adminList() {
        // 1. 查出所有预约
        QueryWrapper<Appointment> query = new QueryWrapper<>();
        query.orderByDesc("create_time");
        List<Appointment> list = appointmentService.list(query);

        // 2. 转换为 VO (让管理员看到具体的人名和房源名)
        List<AppointmentVO> voList = new ArrayList<>();
        for (Appointment app : list) {
            AppointmentVO vo = new AppointmentVO();
            BeanUtils.copyProperties(app, vo);

            // 补全房源信息
            House house = houseMapper.selectById(app.getHouseId());
            if (house != null) {
                vo.setHouseTitle(house.getTitle());
                vo.setHouseCover(house.getCoverImage());
            }

            // 补全房东信息
            User landlord = userMapper.selectById(app.getLandlordId());
            if (landlord != null) {
                vo.setLandlordName(landlord.getRealName());
            }

            // 补全租客信息
            User tenant = userMapper.selectById(app.getUserId());
            if (tenant != null) {
                vo.setUserName(tenant.getRealName());
            }

            voList.add(vo);
        }

        return Result.success(voList);
    }
}