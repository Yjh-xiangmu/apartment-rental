package com.rental.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rental.common.Result;
import com.rental.entity.House;
import com.rental.entity.Orders;
import com.rental.entity.OrdersVO;
import com.rental.entity.User;
import com.rental.mapper.HouseMapper;
import com.rental.mapper.OrdersMapper;
import com.rental.mapper.UserMapper;
import com.rental.service.OrdersService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class OrdersServiceImpl extends ServiceImpl<OrdersMapper, Orders> implements OrdersService {

    @Autowired
    private HouseMapper houseMapper;
    @Autowired
    private UserMapper userMapper;

    // 1. 创建订单 (租客操作)
    @Override
    public Result createOrder(Orders orders) {
        House house = houseMapper.selectById(orders.getHouseId());
        if (house == null) return Result.error("房源不存在");

        // 生成订单号
        orders.setOrderNo(UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase());
        orders.setLandlordId(house.getLandlordId());
        orders.setAmount(house.getRentPrice());
        orders.setStatus(0); // 0: 待确认/待支付
        orders.setCreateTime(LocalDateTime.now());

        boolean save = this.save(orders);
        return save ? Result.success("订单创建成功") : Result.error("创建失败");
    }

    // 2. 查询我的订单 (租客)
    @Override
    public List<OrdersVO> getMyOrders(Long userId) {
        QueryWrapper<Orders> query = new QueryWrapper<>();
        query.eq("user_id", userId);
        query.orderByDesc("create_time");
        return convertToVO(this.list(query));
    }

    // 3. 查询房东收到的订单 (房东)
    @Override
    public List<OrdersVO> getLandlordOrders(Long landlordId) {
        QueryWrapper<Orders> query = new QueryWrapper<>();
        query.eq("landlord_id", landlordId);
        query.orderByDesc("create_time");
        return convertToVO(this.list(query));
    }

    // 4. 确认订单并生成电子合同 (房东操作)
    @Override
    public Result confirmOrder(Long id, String ignoredUrl) {
        Orders order = this.getById(id);
        if (order == null) return Result.error("订单不存在");

        House house = houseMapper.selectById(order.getHouseId());
        User landlord = userMapper.selectById(order.getLandlordId());
        User tenant = userMapper.selectById(order.getUserId());

        // A. 自动生成合同 HTML 内容
        String contractHtml = generateContractHtml(order, house, landlord, tenant);

        // B. 更新订单状态
        order.setStatus(1); // 1: 租赁中 (已生效)
        order.setContractUrl(contractHtml); // 将 HTML 内容直接存入 URL 字段 (或者你有专门的 content 字段)
        order.setStartDate(java.time.LocalDate.now());
        order.setEndDate(java.time.LocalDate.now().plusYears(1)); // 默认签1年
        this.updateById(order);

        // C. 更新房源状态为 "已出租"
        if (house != null) {
            house.setStatus(2); // 2: 已出租
            houseMapper.updateById(house);
        }

        return Result.success("订单已确认，电子合同自动生成完毕！");
    }

    // --- 内部辅助方法：生成漂亮的合同 HTML ---
    private String generateContractHtml(Orders order, House house, User landlord, User tenant) {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy年MM月dd日"));

        return "<div style='padding:40px; font-family: \"SimSun\", serif; line-height: 1.8; color: #333;'>" +
                "<h1 style='text-align:center; font-size: 24px; margin-bottom: 30px;'>房屋租赁电子合同</h1>" +

                "<div style='margin-bottom: 20px; border-bottom: 2px solid #333; padding-bottom: 20px;'>" +
                "<p><strong>合同编号：</strong>" + order.getOrderNo() + "</p>" +
                "<p><strong>签订日期：</strong>" + dateStr + "</p>" +
                "</div>" +

                "<table style='width: 100%; margin-bottom: 20px; border-collapse: collapse;'>" +
                "<tr><td style='padding: 8px 0;'><strong>出租方 (甲方)：</strong></td><td>" + (landlord != null ? landlord.getRealName() : "未知") + "</td></tr>" +
                "<tr><td style='padding: 8px 0;'><strong>承租方 (乙方)：</strong></td><td>" + (tenant != null ? tenant.getRealName() : "未知") + "</td></tr>" +
                "<tr><td style='padding: 8px 0;'><strong>房屋地址：</strong></td><td>" + (house != null ? house.getAddress() : "") + "</td></tr>" +
                "</table>" +

                "<h3>第一条 租赁基本信息</h3>" +
                "<p>1. 租赁期限：自 <strong>" + dateStr + "</strong> 起，至 <strong>" + java.time.LocalDate.now().plusYears(1) + "</strong> 止。</p>" +
                "<p>2. 房屋租金：<strong>¥ " + order.getAmount() + "</strong> 元/月。</p>" +
                "<p>3. 支付方式：押一付一，乙方应于每月 1 日前支付当月租金。</p>" +

                "<h3>第二条 双方权利义务</h3>" +
                "<p>1. 甲方应保证房屋符合居住使用要求，设施完好。</p>" +
                "<p>2. 乙方应爱护房屋及设施，不得擅自改变房屋结构。</p>" +
                "<p>3. 禁止在房屋内进行违法活动，禁止扰民。</p>" +

                "<h3>第三条 违约责任</h3>" +
                "<p>任何一方违约，需向对方支付相当于一个月租金的违约金。</p>" +

                "<br/><br/><br/>" +
                "<div style='display:flex; justify-content:space-between; margin-top: 50px;'>" +
                "<div style='text-align: center; width: 40%; border-top: 1px solid #ccc; padding-top: 10px;'>" +
                "<p style='font-size: 18px; font-family: cursive; color: #d93025;'>"+ (landlord != null ? landlord.getRealName() : "") +" (电子签章)</p>" +
                "<p>甲方签字</p>" +
                "</div>" +
                "<div style='text-align: center; width: 40%; border-top: 1px solid #ccc; padding-top: 10px;'>" +
                "<p style='font-size: 18px; font-family: cursive; color: #d93025;'>"+ (tenant != null ? tenant.getRealName() : "") +" (电子签章)</p>" +
                "<p>乙方签字</p>" +
                "</div>" +
                "</div>" +

                "<div style='text-align: center; margin-top: 50px; color: #999; font-size: 12px;'>" +
                "本合同由 温馨公寓系统 自动生成，具有法律效力" +
                "</div>" +
                "</div>";
    }

    private List<OrdersVO> convertToVO(List<Orders> list) {
        List<OrdersVO> voList = new ArrayList<>();
        for (Orders order : list) {
            OrdersVO vo = new OrdersVO();
            BeanUtils.copyProperties(order, vo);

            House house = houseMapper.selectById(order.getHouseId());
            if (house != null) {
                vo.setHouseTitle(house.getTitle());
                vo.setHouseCover(house.getCoverImage());
            }
            User landlord = userMapper.selectById(order.getLandlordId());
            if (landlord != null) vo.setLandlordName(landlord.getRealName());
            User user = userMapper.selectById(order.getUserId());
            if (user != null) vo.setUserName(user.getRealName());

            voList.add(vo);
        }
        return voList;
    }
}