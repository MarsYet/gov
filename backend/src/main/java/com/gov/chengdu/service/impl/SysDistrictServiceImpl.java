package com.gov.chengdu.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gov.chengdu.entity.SysDistrict;
import com.gov.chengdu.mapper.SysDistrictMapper;
import com.gov.chengdu.service.SysDistrictService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SysDistrictServiceImpl extends ServiceImpl<SysDistrictMapper, SysDistrict> implements SysDistrictService {

    @Override
    public List<SysDistrict> activeDistricts() {
        return lambdaQuery().eq(SysDistrict::getStatus, 1).orderByAsc(SysDistrict::getSortOrder).list();
    }
}
