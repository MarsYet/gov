package com.gov.chengdu.controller;

import cn.hutool.json.JSONUtil;
import com.gov.chengdu.common.Result;
import com.gov.chengdu.entity.BizCertificate;
import com.gov.chengdu.security.SecurityUtil;
import com.gov.chengdu.service.BizCertificateService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

@RestController
@RequestMapping("/certificate")
@RequiredArgsConstructor
public class BizCertificateController {
    
    private final BizCertificateService certificateService;
    private final SecurityUtil securityUtil;
    
    @GetMapping("/my")
    public Result<List<Map<String, Object>>> getMyCertificates() {
        Long userId = securityUtil.currentUserId();
        List<BizCertificate> certificates = certificateService.getMyCertificates(userId);
        List<Map<String, Object>> result = new ArrayList<>();
        for (BizCertificate cert : certificates) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", cert.getId());
            map.put("certName", cert.getCertName());
            map.put("certNo", cert.getCertNo());
            map.put("userId", cert.getUserId());
            map.put("userName", cert.getUserName());
            map.put("holderName", cert.getHolderName() != null ? cert.getHolderName() : cert.getUserName());
            map.put("orderId", cert.getOrderId());
            map.put("orderNo", cert.getOrderNo());
            map.put("itemName", cert.getItemName());
            map.put("deptName", cert.getDeptName());
            map.put("issueDept", cert.getIssueDept() != null ? cert.getIssueDept() : "成都市政务服务中心");
            map.put("issueDate", cert.getIssueDate());
            map.put("expireDate", cert.getExpireDate());
            map.put("isExpired", cert.getIsExpired());
            map.put("status", cert.getStatus());
            map.put("electronicCertUrl", cert.getElectronicCertUrl());
            map.put("completeTime", cert.getCompleteTime());
            map.put("createTime", cert.getCreateTime());
            // Parse deliveryInfo JSON
            if (cert.getDeliveryInfo() != null) {
                try {
                    map.put("deliveryInfo", JSONUtil.parse(cert.getDeliveryInfo()));
                } catch (Exception e) {
                    map.put("deliveryInfo", null);
                }
            } else {
                map.put("deliveryInfo", null);
            }
            result.add(map);
        }
        return Result.ok(result);
    }
    
    @GetMapping("/{id}")
    public Result<BizCertificate> getCertificateDetail(@PathVariable Long id) {
        BizCertificate certificate = certificateService.getCertificateDetail(id);
        return Result.ok(certificate);
    }
}
