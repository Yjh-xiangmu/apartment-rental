package com.rental.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.rental.common.Result;
import com.rental.entity.Orders;
import com.rental.entity.OrdersVO;
import java.util.List;

public interface OrdersService extends IService<Orders> {
    // 创建订单
    Result createOrder(Orders orders);

    // 查询我的订单 (租客)
    List<OrdersVO> getMyOrders(Long userId);

    // 查询房东的订单 (房东)
    List<OrdersVO> getLandlordOrders(Long landlordId);

    // 确认订单并上传合同 (核心修改)
    Result confirmOrder(Long id, String contractUrl);
}