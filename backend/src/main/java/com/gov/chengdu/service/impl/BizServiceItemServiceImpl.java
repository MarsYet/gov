package com.gov.chengdu.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gov.chengdu.entity.BizServiceItem;
import com.gov.chengdu.mapper.BizServiceItemMapper;
import com.gov.chengdu.service.BizServiceItemService;
import org.springframework.stereotype.Service;

@Service
public class BizServiceItemServiceImpl extends ServiceImpl<BizServiceItemMapper, BizServiceItem> implements BizServiceItemService {
}
