package com.rental.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rental.common.Result;
import com.rental.entity.House;
import com.rental.service.HouseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/house")
public class HouseController {

    @Autowired
    private HouseService houseService;

    // ================== 公共/租客接口 ==================

    // 1. 获取首页推荐房源 (status=1 且 is_recommend=1)
    @GetMapping("/recommend")
    public Result getRecommend() {
        QueryWrapper<House> query = new QueryWrapper<>();
        query.eq("status", 1); // 必须是已上架
        query.eq("is_recommend", 1);
        query.last("LIMIT 4");
        return Result.success(houseService.list(query));
    }

    // 2. 获取首页最新房源 (status=1)
    @GetMapping("/latest")
    public Result getLatest() {
        QueryWrapper<House> query = new QueryWrapper<>();
        query.eq("status", 1); // 必须是已上架
        query.orderByDesc("create_time");
        query.last("LIMIT 8");
        return Result.success(houseService.list(query));
    }

    // 3. 搜索房源 (租房大厅 - 仅显示 status=1 已审核且未出租的)
    @GetMapping("/list")
    public Result search(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "8") Integer size,
            @RequestParam(required = false) String keyword
    ) {
        Page<House> pageParam = new Page<>(page, size);
        QueryWrapper<House> wrapper = new QueryWrapper<>();

        // 🔴 关键：只显示审核通过且在架的房源
        wrapper.eq("status", 1);

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like("title", keyword).or().like("address", keyword));
        }
        wrapper.orderByDesc("create_time");
        return Result.success(houseService.page(pageParam, wrapper));
    }

    // 4. 获取房源详情
    @GetMapping("/detail/{id}")
    public Result getDetail(@PathVariable Long id) {
        House house = houseService.getById(id);
        if (house == null) return Result.error("房源不存在");
        return Result.success(house);
    }

    // ================== 房东接口 ==================

    // 5. 房东查询自己的房源
    @GetMapping("/my")
    public Result myHouses(@RequestParam Long landlordId) {
        List<House> list = houseService.getLandlordHouses(landlordId);
        return Result.success(list);
    }

    // 6. 发布或更新房源 (状态处理)
    @PostMapping("/save")
    public Result save(@RequestBody House house) {

        // 🌟 按照你的绝佳建议：统一给个默认的地区 ID：1
        if (house.getRegionId() == null) {
            house.setRegionId(1L);
        }

        if (house.getId() == null) {
            // 新增
            house.setCreateTime(LocalDateTime.now());
            house.setIsRecommend(0);
            // 🔴 新发布的房源，默认状态为 0 (待审核)
            house.setStatus(0);
        } else {
            // 修改房源后，也需要重新审核，重置为 0
            house.setStatus(0);
        }

        boolean success = houseService.saveOrUpdate(house);
        return success ? Result.success("提交成功，请等待管理员审核") : Result.error("保存失败");
    }

    // 7. 删除房源
    @PostMapping("/delete")
    public Result delete(@RequestParam Long id) {
        boolean success = houseService.removeById(id);
        return success ? Result.success("已删除") : Result.error("删除失败");
    }

    // ================== 管理员接口 (Admin) ==================

    // 8. 管理员获取所有房源 (用于审核)
    @GetMapping("/admin/list")
    public Result adminList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String query
    ) {
        Page<House> pageParam = new Page<>(page, size);
        QueryWrapper<House> wrapper = new QueryWrapper<>();
        if (query != null && !query.isEmpty()) {
            wrapper.like("title", query);
        }
        // 把待审核(0)排在最前面，方便管理员看到
        wrapper.orderByAsc("status");
        wrapper.orderByDesc("create_time");

        return Result.success(houseService.page(pageParam, wrapper));
    }

    // 9. 房源审核 (Admin)
    @PostMapping("/admin/audit")
    public Result auditHouse(@RequestParam Long id, @RequestParam Integer status) {
        // status: 1=通过, 2=拒绝
        House house = houseService.getById(id);
        if (house == null) return Result.error("房源不存在");

        house.setStatus(status);
        houseService.updateById(house);
        return Result.success(status == 1 ? "审核通过" : "已拒绝");
    }

    // 10. 设置推荐
    @PostMapping("/admin/recommend")
    public Result setRecommend(@RequestParam Long id, @RequestParam Integer isRecommend) {
        House house = houseService.getById(id);
        if (house == null) return Result.error("房源不存在");
        house.setIsRecommend(isRecommend);
        houseService.updateById(house);
        return Result.success("操作成功");
    }
}