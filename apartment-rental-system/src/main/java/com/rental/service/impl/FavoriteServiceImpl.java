package com.rental.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rental.common.Result;
import com.rental.entity.Favorite;
import com.rental.entity.FavoriteVO;
import com.rental.entity.House;
import com.rental.mapper.FavoriteMapper;
import com.rental.mapper.HouseMapper;
import com.rental.service.FavoriteService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class FavoriteServiceImpl extends ServiceImpl<FavoriteMapper, Favorite> implements FavoriteService {

    @Autowired
    private HouseMapper houseMapper;

    @Override
    public Result addFavorite(Long userId, Long houseId) {
        if (isFavorite(userId, houseId)) {
            return Result.error("已收藏，请勿重复操作");
        }
        Favorite fav = new Favorite();
        fav.setUserId(userId);
        fav.setHouseId(houseId);
        fav.setCreateTime(LocalDateTime.now());
        this.save(fav);
        return Result.success("收藏成功");
    }

    @Override
    public Result cancelFavorite(Long userId, Long houseId) {
        QueryWrapper<Favorite> query = new QueryWrapper<>();
        query.eq("user_id", userId);
        query.eq("house_id", houseId);
        this.remove(query);
        return Result.success("已取消收藏");
    }

    @Override
    public Boolean isFavorite(Long userId, Long houseId) {
        QueryWrapper<Favorite> query = new QueryWrapper<>();
        query.eq("user_id", userId);
        query.eq("house_id", houseId);
        return this.count(query) > 0;
    }

    @Override
    public List<FavoriteVO> getMyFavorites(Long userId) {
        QueryWrapper<Favorite> query = new QueryWrapper<>();
        query.eq("user_id", userId);
        query.orderByDesc("create_time");
        List<Favorite> list = this.list(query);

        List<FavoriteVO> voList = new ArrayList<>();
        for (Favorite fav : list) {
            FavoriteVO vo = new FavoriteVO();
            BeanUtils.copyProperties(fav, vo);

            // 填充房源信息
            House house = houseMapper.selectById(fav.getHouseId());
            if (house != null) {
                vo.setHouseTitle(house.getTitle());
                vo.setHouseCover(house.getCoverImage());
                vo.setRentPrice(house.getRentPrice());
                vo.setAddress(house.getAddress());
                vo.setHouseType(house.getHouseType());
            }
            voList.add(vo);
        }
        return voList;
    }
}