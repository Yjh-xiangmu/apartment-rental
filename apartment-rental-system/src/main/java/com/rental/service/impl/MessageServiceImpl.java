package com.rental.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rental.entity.Message;
import com.rental.entity.User;
import com.rental.mapper.MessageMapper;
import com.rental.mapper.UserMapper;
import com.rental.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements MessageService {

    @Autowired
    private MessageMapper messageMapper;
    @Autowired
    private UserMapper userMapper;

    @Override
    public List<Map<String, Object>> getMyContacts(Long userId) {
        List<Long> contactIds = messageMapper.getContactIds(userId);
        List<Map<String, Object>> result = new ArrayList<>();

        for (Long cid : contactIds) {
            if (cid.equals(userId)) continue; // 排除自己

            User contactUser = userMapper.selectById(cid);
            if (contactUser == null) continue;

            Map<String, Object> map = new HashMap<>();
            map.put("contactId", cid);
            map.put("contactName", contactUser.getRealName());
            map.put("contactAvatar", contactUser.getAvatar());

            // 获取最新一条消息
            QueryWrapper<Message> query = new QueryWrapper<>();
            query.and(wrapper -> wrapper.eq("from_id", userId).eq("to_id", cid))
                    .or(wrapper -> wrapper.eq("from_id", cid).eq("to_id", userId));
            query.orderByDesc("create_time");
            query.last("LIMIT 1");

            Message lastMsg = this.getOne(query);
            map.put("lastMessage", lastMsg != null ? lastMsg.getContent() : "");
            map.put("lastTime", lastMsg != null ? lastMsg.getCreateTime() : null);

            result.add(map);
        }
        return result;
    }
}