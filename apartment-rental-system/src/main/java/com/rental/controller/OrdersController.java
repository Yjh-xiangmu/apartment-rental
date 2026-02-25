package com.rental.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.rental.common.Result;
import com.rental.entity.House;
import com.rental.entity.Orders;
import com.rental.entity.OrdersVO;
import com.rental.entity.User;
import com.rental.mapper.HouseMapper;
import com.rental.mapper.UserMapper;
import com.rental.service.HouseService;
import com.rental.service.OrdersService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrdersController {

    @Autowired
    private OrdersService ordersService;

    @Autowired
    private HouseService houseService; // 用于退租时更新房源状态

    // 注入 Mapper 用于组装 VO
    @Autowired
    private HouseMapper houseMapper;
    @Autowired
    private UserMapper userMapper;

    // 1. 创建订单 (租客申请)
    @PostMapping("/add")
    public Result add(@RequestBody Orders orders) {
        if (orders.getUserId() == null || orders.getHouseId() == null) {
            return Result.error("参数不完整");
        }
        return ordersService.createOrder(orders);
    }

    // 2. 查询我的订单 (租客)
    @GetMapping("/my")
    public Result myOrders(@RequestParam Long userId) {
        List<OrdersVO> list = ordersService.getMyOrders(userId);
        return Result.success(list);
    }

    // 3. 查询房东订单 (房东)
    @GetMapping("/landlord")
    public Result landlordOrders(@RequestParam Long landlordId) {
        List<OrdersVO> list = ordersService.getLandlordOrders(landlordId);
        return Result.success(list);
    }

    // 4. 房东确认并签署合同
    @PostMapping("/confirm")
    public Result confirm(@RequestParam Long id, @RequestParam(required = false) String contractUrl) {
        return ordersService.confirmOrder(id, contractUrl);
    }

    // ================== 退租逻辑 ==================

    // 5. 租客申请退租
    @PostMapping("/terminate/apply")
    public Result applyTerminate(@RequestParam Long id) {
        Orders order = ordersService.getById(id);
        if (order == null) return Result.error("订单不存在");
        if (order.getStatus() != 1) return Result.error("非租赁中订单无法退租");

        order.setStatus(4); // 4 = 申请退租中
        ordersService.updateById(order);
        return Result.success("退租申请已提交");
    }

    // 6. 房东审核退租
    @PostMapping("/terminate/audit")
    public Result auditTerminate(@RequestParam Long id, @RequestParam Boolean pass) {
        Orders order = ordersService.getById(id);
        if (order == null) return Result.error("订单不存在");

        if (pass) {
            order.setStatus(5); // 5 = 已退租
            // 🔴 关键：房源回归市场 (Status设为1:已上架)
            House house = houseService.getById(order.getHouseId());
            if (house != null) {
                house.setStatus(1);
                houseService.updateById(house);
            }
        } else {
            order.setStatus(1); // 拒绝退租，状态回滚到租赁中
        }
        ordersService.updateById(order);
        return Result.success("操作成功");
    }

    // ================== 管理员接口 ==================

    // 7. 管理员查看所有订单 (带详细信息)
    @GetMapping("/admin/list")
    public Result adminList() {
        QueryWrapper<Orders> query = new QueryWrapper<>();
        query.orderByDesc("create_time");
        List<Orders> allOrders = ordersService.list(query);

        List<OrdersVO> voList = new ArrayList<>();
        for (Orders order : allOrders) {
            OrdersVO vo = new OrdersVO();
            BeanUtils.copyProperties(order, vo);

            House house = houseMapper.selectById(order.getHouseId());
            if (house != null) {
                vo.setHouseTitle(house.getTitle());
                vo.setHouseCover(house.getCoverImage());
            }

            User landlord = userMapper.selectById(order.getLandlordId());
            if (landlord != null) vo.setLandlordName(landlord.getRealName());

            User tenant = userMapper.selectById(order.getUserId());
            if (tenant != null) vo.setUserName(tenant.getRealName());

            voList.add(vo);
        }
        return Result.success(voList);
    }
}