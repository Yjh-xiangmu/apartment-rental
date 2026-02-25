package com.rental.service.impl;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rental.entity.Notice;
import com.rental.mapper.NoticeMapper;
import com.rental.service.NoticeService;
import org.springframework.stereotype.Service;

@Service
public class NoticeServiceImpl extends ServiceImpl<NoticeMapper, Notice> implements NoticeService {
}