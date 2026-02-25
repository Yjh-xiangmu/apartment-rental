package com.rental.controller;

import com.rental.common.Result;
import com.rental.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/favorite")
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    // 添加收藏
    @PostMapping("/add")
    public Result add(@RequestParam Long userId, @RequestParam Long houseId) {
        return favoriteService.addFavorite(userId, houseId);
    }

    // 取消收藏
    @PostMapping("/cancel")
    public Result cancel(@RequestParam Long userId, @RequestParam Long houseId) {
        return favoriteService.cancelFavorite(userId, houseId);
    }

    // 检查状态
    @GetMapping("/check")
    public Result check(@RequestParam Long userId, @RequestParam Long houseId) {
        return Result.success(favoriteService.isFavorite(userId, houseId));
    }

    // 我的收藏列表
    @GetMapping("/my")
    public Result my(@RequestParam Long userId) {
        return Result.success(favoriteService.getMyFavorites(userId));
    }
    @GetMapping("/admin/list")
    public Result adminList() {
        return Result.success(favoriteService.list());
    }
}