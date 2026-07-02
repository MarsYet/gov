package com.gov.chengdu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gov.chengdu.entity.SysDept;
import com.gov.chengdu.mapper.SysDeptMapper;
import com.gov.chengdu.service.SysDeptService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SysDeptServiceImpl extends ServiceImpl<SysDeptMapper, SysDept> implements SysDeptService {

    @Override
    public List<SysDept> listByDistrict(Long districtId) {
        LambdaQueryWrapper<SysDept> wrapper = new LambdaQueryWrapper<>();
        if (districtId != null) wrapper.eq(SysDept::getDistrictId, districtId);
        wrapper.orderByAsc(SysDept::getSortOrder);
        return list(wrapper);
    }

    @Override
    @Transactional
    public void createDept(SysDept dept) {
        save(dept);
    }

    @Override
    @Transactional
    public void updateDept(SysDept dept) {
        updateById(dept);
    }

    @Override
    @Transactional
    public void deleteDept(Long id) {
        removeById(id);
    }
}
