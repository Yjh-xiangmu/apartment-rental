package com.rental.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rental.common.Result;
import com.rental.entity.Appointment;
import com.rental.entity.AppointmentVO;
import com.rental.entity.House;
import com.rental.entity.User;
import com.rental.mapper.AppointmentMapper;
import com.rental.mapper.HouseMapper;
import com.rental.mapper.UserMapper;
import com.rental.service.AppointmentService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class AppointmentServiceImpl extends ServiceImpl<AppointmentMapper, Appointment> implements AppointmentService {

    @Autowired
    private HouseMapper houseMapper;

    @Autowired
    private UserMapper userMapper;

    // 1. 创建预约 (租客提交)
    @Override
    public Result createAppointment(Appointment appointment) {
        // 校验房源
        House house = houseMapper.selectById(appointment.getHouseId());
        if (house == null) {
            return Result.error("房源不存在");
        }

        // 补全信息
        appointment.setLandlordId(house.getLandlordId()); // 关联房东
        appointment.setStatus(0); // 默认: 待确认
        appointment.setCreateTime(LocalDateTime.now());

        boolean save = this.save(appointment);
        if (save) {
            return Result.success("预约申请已提交");
        }
        return Result.error("提交失败");
    }

    // 2. 查询我的预约 (租客端)
    @Override
    public List<AppointmentVO> getMyAppointments(Long userId) {
        // 查该用户的所有预约
        QueryWrapper<Appointment> query = new QueryWrapper<>();
        query.eq("user_id", userId);
        query.orderByDesc("create_time");
        List<Appointment> list = this.list(query);

        return convertToVO(list, "LANDLORD"); // 租客看房东名字
    }

    // 3. 查询房东收到的预约 (房东端)
    @Override
    public List<AppointmentVO> getLandlordAppointments(Long landlordId) {
        // 查该房东收到的所有预约
        QueryWrapper<Appointment> query = new QueryWrapper<>();
        query.eq("landlord_id", landlordId);
        query.orderByDesc("create_time");
        List<Appointment> list = this.list(query);

        return convertToVO(list, "USER"); // 房东看租客名字
    }

    // 4. 审核预约 (房东操作)
    @Override
    public Result auditAppointment(Long id, Integer status) {
        Appointment appointment = this.getById(id);
        if (appointment == null) {
            return Result.error("预约记录不存在");
        }
        appointment.setStatus(status); // 1-同意, 2-拒绝
        boolean update = this.updateById(appointment);
        return update ? Result.success("操作成功") : Result.error("操作失败");
    }

    // --- 辅助方法：将 Entity 转为 VO ---
    private List<AppointmentVO> convertToVO(List<Appointment> list, String targetRole) {
        List<AppointmentVO> voList = new ArrayList<>();

        for (Appointment app : list) {
            AppointmentVO vo = new AppointmentVO();
            BeanUtils.copyProperties(app, vo); // 复制基础属性

            // 填充房源信息
            House house = houseMapper.selectById(app.getHouseId());
            if (house != null) {
                vo.setHouseTitle(house.getTitle());
                vo.setHouseCover(house.getCoverImage());
            }

            // 填充对方名字
            if ("LANDLORD".equals(targetRole)) {
                // 如果是租客查，VO里填房东名字
                User landlord = userMapper.selectById(app.getLandlordId());
                if (landlord != null) {
                    vo.setLandlordName(landlord.getRealName() != null ? landlord.getRealName() : landlord.getUsername());
                }
            } else {
                // 如果是房东查，VO里填租客名字 (User字段复用 landlordName 或者新增 userName 字段)
                // 这里我们复用 AppointmentVO 里的 userName 字段
                User tenant = userMapper.selectById(app.getUserId());
                if (tenant != null) {
                    vo.setUserName(tenant.getRealName() != null ? tenant.getRealName() : tenant.getUsername());
                }
            }

            voList.add(vo);
        }
        return voList;
    }
}