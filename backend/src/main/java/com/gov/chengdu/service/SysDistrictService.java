package com.gov.chengdu.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gov.chengdu.entity.SysDistrict;

import java.util.List;

public interface SysDistrictService extends IService<SysDistrict> {
    List<SysDistrict> activeDistricts();
}
