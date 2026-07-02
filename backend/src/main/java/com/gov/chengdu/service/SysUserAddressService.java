package com.gov.chengdu.service;

import com.gov.chengdu.entity.SysUserAddress;
import java.util.List;

public interface SysUserAddressService {
    List<SysUserAddress> listByUserId(Long userId);
    SysUserAddress getById(Long id);
    void save(SysUserAddress address);
    void update(SysUserAddress address);
    void delete(Long id, Long userId);
    void setDefault(Long id, Long userId);
}
