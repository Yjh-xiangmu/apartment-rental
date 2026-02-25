package com.rental.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.rental.entity.House;
import java.util.List;

public interface HouseService extends IService<House> {

    // 获取首页推荐房源 (限制数量)
    List<House> getRecommendHouses(int limit);

    // 获取最新上架房源 (限制数量)
    List<House> getLatestHouses(int limit);

    // 搜索房源 (支持分页 + 关键词)
    Page<House> searchHouses(Page<House> page, String keyword);
    List<House> getLandlordHouses(Long landlordId);
}