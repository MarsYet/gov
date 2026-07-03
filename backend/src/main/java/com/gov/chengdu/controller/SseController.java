package com.gov.chengdu.controller;

import com.gov.chengdu.security.SecurityUtil;
import com.gov.chengdu.service.SseService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/sse")
@RequiredArgsConstructor
public class SseController {

    private final SseService sseService;
    private final SecurityUtil securityUtil;

    @GetMapping("/subscribe")
    public SseEmitter subscribe() {
        return sseService.subscribe(securityUtil.currentUserId());
    }
}
