package com.rental.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.rental.entity.Message;
import java.util.List;
import java.util.Map;

public interface MessageService extends IService<Message> {
    // 获取我的联系人列表（带最新一条消息）
    List<Map<String, Object>> getMyContacts(Long userId);
}