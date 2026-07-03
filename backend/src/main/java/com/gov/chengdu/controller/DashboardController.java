package com.gov.chengdu.controller;


import org.springframework.cache.annotation.Cacheable;
import com.gov.chengdu.common.Result;
import com.gov.chengdu.security.SecurityUtil;
import com.gov.chengdu.service.BizWorkorderService;
import com.gov.chengdu.vo.DashboardVO;
import com.gov.chengdu.vo.StatisticsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final BizWorkorderService workorderService;
    private final SecurityUtil securityUtil;

    @GetMapping
    @Cacheable(value = "stats", key = "'dashboard'")
    public Result<DashboardVO> dashboard() {
        return Result.ok(workorderService.getDashboard(securityUtil.currentUserId()));
    }

    @GetMapping("/statistics")
    @Cacheable(value = "stats", key = "'statistics:' + (#districtId != null ? #districtId : 'all')")
    public Result<StatisticsVO> statistics(@RequestParam(required = false) Long districtId) {
        return Result.ok(workorderService.getStatistics(districtId));
    }
}
