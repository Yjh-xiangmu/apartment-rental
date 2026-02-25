package com.rental.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rental.entity.House;
import com.rental.mapper.HouseMapper;
import com.rental.service.HouseService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class HouseServiceImpl extends ServiceImpl<HouseMapper, House> implements HouseService {

    @Override
    public List<House> getRecommendHouses(int limit) {
        QueryWrapper<House> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 1); // 必须是已发布状态
        wrapper.eq("is_recommend", 1); // 必须是推荐
        wrapper.orderByDesc("create_time"); // 按时间倒序
        wrapper.last("LIMIT " + limit); // 限制返回数量
        return this.list(wrapper);
    }

    @Override
    public List<House> getLatestHouses(int limit) {
        QueryWrapper<House> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 1); // 必须是已发布
        wrapper.orderByDesc("create_time"); // 按时间倒序
        wrapper.last("LIMIT " + limit);
        return this.list(wrapper);
    }

    @Override
    public Page<House> searchHouses(Page<House> page, String keyword) {
        QueryWrapper<House> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 1); // 只显示已发布的房源

        // 如果关键词不为空，则模糊查询 标题 或 地址
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like("title", keyword)
                    .or()
                    .like("address", keyword));
        }

        wrapper.orderByDesc("create_time"); // 默认按时间倒序
        return this.page(page, wrapper);
    }
    @Override
    public List<House> getLandlordHouses(Long landlordId) {
        QueryWrapper<House> wrapper = new QueryWrapper<>();
        wrapper.eq("landlord_id", landlordId);
        wrapper.orderByDesc("create_time");
        return this.list(wrapper);
    }
}