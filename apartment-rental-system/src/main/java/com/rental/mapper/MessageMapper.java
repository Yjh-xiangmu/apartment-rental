package com.rental.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rental.entity.Message;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface MessageMapper extends BaseMapper<Message> {
    // 简单查询：找出所有与 userId 有过对话的人的ID (去重)
    @Select("SELECT DISTINCT from_id FROM sys_message WHERE to_id = #{userId} " +
            "UNION " +
            "SELECT DISTINCT to_id FROM sys_message WHERE from_id = #{userId}")
    List<Long> getContactIds(Long userId);
}