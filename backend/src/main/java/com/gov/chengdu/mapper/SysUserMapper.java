package com.gov.chengdu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gov.chengdu.entity.SysUser;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

    @Insert("INSERT INTO sys_sms_log (phone, code, type, ip) VALUES (#{phone}, #{code}, #{type}, #{ip})")
    void insertSmsLog(@Param("phone") String phone,
                      @Param("code") String code,
                      @Param("type") String type,
                      @Param("ip") String ip);
}
