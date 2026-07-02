package com.gov.chengdu.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gov.chengdu.entity.SysDept;

import java.util.List;

public interface SysDeptService extends IService<SysDept> {
    List<SysDept> listByDistrict(Long districtId);
    void createDept(SysDept dept);
    void updateDept(SysDept dept);
    void deleteDept(Long id);
}
