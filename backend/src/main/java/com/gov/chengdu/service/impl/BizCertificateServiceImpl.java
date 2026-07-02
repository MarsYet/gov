package com.gov.chengdu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gov.chengdu.entity.BizCertificate;
import com.gov.chengdu.mapper.BizCertificateMapper;
import com.gov.chengdu.service.BizCertificateService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BizCertificateServiceImpl extends ServiceImpl<BizCertificateMapper, BizCertificate> implements BizCertificateService {
    
    @Override
    public List<BizCertificate> getMyCertificates(Long userId) {
        LambdaQueryWrapper<BizCertificate> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizCertificate::getUserId, userId);
        wrapper.orderByDesc(BizCertificate::getCreateTime);
        return list(wrapper);
    }
    
    @Override
    public BizCertificate getCertificateDetail(Long id) {
        return getById(id);
    }
}
