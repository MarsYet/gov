package com.gov.chengdu.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gov.chengdu.entity.BizComplaintLog;
import com.gov.chengdu.mapper.BizComplaintLogMapper;
import com.gov.chengdu.service.BizComplaintLogService;
import org.springframework.stereotype.Service;

@Service
public class BizComplaintLogServiceImpl extends ServiceImpl<BizComplaintLogMapper, BizComplaintLog> implements BizComplaintLogService {
}
