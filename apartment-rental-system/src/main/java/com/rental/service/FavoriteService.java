package com.rental.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.rental.common.Result;
import com.rental.entity.Favorite;
import com.rental.entity.FavoriteVO;
import java.util.List;

public interface FavoriteService extends IService<Favorite> {
    // 添加收藏
    Result addFavorite(Long userId, Long houseId);

    // 取消收藏
    Result cancelFavorite(Long userId, Long houseId);

    // 检查是否已收藏
    Boolean isFavorite(Long userId, Long houseId);

    // 查询我的收藏列表
    List<FavoriteVO> getMyFavorites(Long userId);
}