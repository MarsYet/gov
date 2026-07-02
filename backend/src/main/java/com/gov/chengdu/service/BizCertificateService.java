package com.gov.chengdu.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gov.chengdu.entity.BizCertificate;
import java.util.List;

public interface BizCertificateService extends IService<BizCertificate> {
    List<BizCertificate> getMyCertificates(Long userId);
    BizCertificate getCertificateDetail(Long id);
}
