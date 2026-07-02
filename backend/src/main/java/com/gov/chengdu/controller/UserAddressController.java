package com.gov.chengdu.controller;

import com.gov.chengdu.common.Result;
import com.gov.chengdu.entity.SysUserAddress;
import com.gov.chengdu.security.JwtUtil;
import com.gov.chengdu.service.SysUserAddressService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user/address")
@RequiredArgsConstructor
public class UserAddressController {

    private final SysUserAddressService addressService;
    private final JwtUtil jwtUtil;

    private Long getUserId(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        return jwtUtil.getUserId(token);
    }

    @GetMapping("/list")
    public Result<List<SysUserAddress>> list(HttpServletRequest request) {
        Long userId = getUserId(request);
        return Result.ok(addressService.listByUserId(userId));
    }

    @PostMapping("/save")
    public Result<String> save(@RequestBody SysUserAddress address, HttpServletRequest request) {
        address.setUserId(getUserId(request));
        address.setIsDefault(0);
        addressService.save(address);
        return Result.ok("保存成功");
    }

    @PutMapping("/update")
    public Result<String> update(@RequestBody SysUserAddress address, HttpServletRequest request) {
        Long userId = getUserId(request);
        SysUserAddress existing = addressService.getById(address.getId());
        if (existing == null || !existing.getUserId().equals(userId)) {
            return Result.fail("地址不存在或无权操作");
        }
        existing.setContactName(address.getContactName());
        existing.setContactPhone(address.getContactPhone());
        existing.setProvince(address.getProvince());
        existing.setCity(address.getCity());
        existing.setDistrict(address.getDistrict());
        existing.setDetailAddress(address.getDetailAddress());
        existing.setPostalCode(address.getPostalCode());
        existing.setAddressTag(address.getAddressTag());
        addressService.update(existing);
        return Result.ok("修改成功");
    }

    @DeleteMapping("/delete/{id}")
    public Result<String> delete(@PathVariable Long id, HttpServletRequest request) {
        addressService.delete(id, getUserId(request));
        return Result.ok("删除成功");
    }

    @PutMapping("/default/{id}")
    public Result<String> setDefault(@PathVariable Long id, HttpServletRequest request) {
        addressService.setDefault(id, getUserId(request));
        return Result.ok("设置成功");
    }
}
