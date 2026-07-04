package com.gov.chengdu.controller;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.ShearCaptcha;
import cn.hutool.core.util.IdUtil;
import com.gov.chengdu.common.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class CaptchaController {

    private final StringRedisTemplate stringRedisTemplate;

    @GetMapping("/captcha")
    public Result<Map<String, String>> captcha() {
        ShearCaptcha captcha = CaptchaUtil.createShearCaptcha(130, 48, 4, 4);
        String code = captcha.getCode();
        String captchaKey = IdUtil.fastSimpleUUID();

        stringRedisTemplate.opsForValue().set("captcha:" + captchaKey, code, 5, TimeUnit.MINUTES);

        String base64 = captcha.getImageBase64Data();
        return Result.ok(Map.of("captchaKey", captchaKey, "captchaImage", base64));
    }
}
