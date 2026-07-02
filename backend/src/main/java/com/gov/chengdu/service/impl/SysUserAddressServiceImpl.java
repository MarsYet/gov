package com.gov.chengdu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gov.chengdu.entity.SysUserAddress;
import com.gov.chengdu.mapper.SysUserAddressMapper;
import com.gov.chengdu.service.SysUserAddressService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SysUserAddressServiceImpl implements SysUserAddressService {

    private final SysUserAddressMapper addressMapper;

    @Override
    public List<SysUserAddress> listByUserId(Long userId) {
        return addressMapper.selectList(
                new LambdaQueryWrapper<SysUserAddress>()
                        .eq(SysUserAddress::getUserId, userId)
                        .orderByDesc(SysUserAddress::getIsDefault)
                        .orderByDesc(SysUserAddress::getUpdateTime)
        );
    }

    @Override
    public SysUserAddress getById(Long id) {
        return addressMapper.selectById(id);
    }

    @Override
    @Transactional
    public void save(SysUserAddress address) {
        // Validate at most 5 addresses
        Long count = addressMapper.selectCount(
                new LambdaQueryWrapper<SysUserAddress>()
                        .eq(SysUserAddress::getUserId, address.getUserId())
        );
        if (count >= 5) {
            throw new RuntimeException("最多只能添加5个邮寄地址");
        }
        addressMapper.insert(address);
    }

    @Override
    @Transactional
    public void update(SysUserAddress address) {
        addressMapper.updateById(address);
    }

    @Override
    @Transactional
    public void delete(Long id, Long userId) {
        SysUserAddress addr = addressMapper.selectById(id);
        if (addr == null || !addr.getUserId().equals(userId)) {
            throw new RuntimeException("地址不存在或无权操作");
        }
        addressMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void setDefault(Long id, Long userId) {
        // First unset all defaults for this user
        List<SysUserAddress> addresses = listByUserId(userId);
        for (SysUserAddress addr : addresses) {
            if (addr.getIsDefault() == 1) {
                addr.setIsDefault(0);
                addressMapper.updateById(addr);
            }
        }
        // Set the new default
        SysUserAddress target = addressMapper.selectById(id);
        if (target == null || !target.getUserId().equals(userId)) {
            throw new RuntimeException("地址不存在或无权操作");
        }
        target.setIsDefault(1);
        addressMapper.updateById(target);
    }
}
