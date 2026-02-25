package com.rental.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.rental.common.Result;
import com.rental.entity.Notice;
import com.rental.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/notice")
public class NoticeController {

    @Autowired
    private NoticeService noticeService;

    // 1. 获取最新公告列表 (所有人可见)
    @GetMapping("/list")
    public Result list() {
        QueryWrapper<Notice> query = new QueryWrapper<>();
        query.orderByDesc("create_time");
        List<Notice> list = noticeService.list(query);
        return Result.success(list);
    }

    // 2. 发布公告 (管理员)
    @PostMapping("/add")
    public Result add(@RequestBody Notice notice) {
        notice.setCreateTime(LocalDateTime.now());
        boolean save = noticeService.save(notice);
        return save ? Result.success("发布成功") : Result.error("发布失败");
    }

    // 3. 删除公告 (管理员)
    @PostMapping("/delete")
    public Result delete(@RequestParam Long id) {
        boolean remove = noticeService.removeById(id);
        return remove ? Result.success("删除成功") : Result.error("删除失败");
    }
}