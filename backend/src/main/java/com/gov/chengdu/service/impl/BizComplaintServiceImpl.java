package com.gov.chengdu.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gov.chengdu.entity.BizComplaint;
import com.gov.chengdu.mapper.BizComplaintMapper;
import com.gov.chengdu.service.BizComplaintService;
import org.springframework.stereotype.Service;

@Service
public class BizComplaintServiceImpl extends ServiceImpl<BizComplaintMapper, BizComplaint> implements BizComplaintService {
}
