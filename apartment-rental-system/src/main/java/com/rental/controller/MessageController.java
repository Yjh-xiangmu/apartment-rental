package com.rental.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.rental.common.Result;
import com.rental.entity.Message;
import com.rental.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/message")
public class MessageController {

    @Autowired
    private MessageService messageService;

    // 1. 发送消息
    @PostMapping("/send")
    public Result send(@RequestBody Message message) {
        message.setCreateTime(LocalDateTime.now());
        messageService.save(message);
        return Result.success("发送成功");
    }

    // 2. 获取与某人的聊天记录
    @GetMapping("/detail")
    public Result getDetail(@RequestParam Long userId, @RequestParam Long contactId) {
        QueryWrapper<Message> query = new QueryWrapper<>();
        query.and(wrapper -> wrapper.eq("from_id", userId).eq("to_id", contactId))
                .or(wrapper -> wrapper.eq("from_id", contactId).eq("to_id", userId));
        query.orderByAsc("create_time"); // 按时间正序
        return Result.success(messageService.list(query));
    }

    // 3. 获取联系人列表
    @GetMapping("/contacts")
    public Result getContacts(@RequestParam Long userId) {
        return Result.success(messageService.getMyContacts(userId));
    }
}