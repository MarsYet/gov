package com.gov.chengdu.controller;

import com.gov.chengdu.annotation.RateLimit;
import com.gov.chengdu.common.Result;
import com.gov.chengdu.mq.MqProducer;
import com.gov.chengdu.service.OssService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@Slf4j
@RestController
@RequestMapping("/upload")
@RequiredArgsConstructor
public class UploadController {

    private final OssService ossService;
    private final MqProducer mqProducer;

    /**
     * 上传单个文件到 OSS
     * @param file 上传的文件
     * @param folder 存储文件夹（可选，默认 attachment）
     * @return 文件 URL 和原始文件名
     */
    @RateLimit(key = "upload", limit = 10, window = 60, message = "上传过于频繁，请1分钟后再试")
    @PostMapping("/image")
    public Result<Map<String, String>> uploadImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "folder", defaultValue = "attachment") String folder) {
        try {
            String originalName = file.getOriginalFilename();
            String url = ossService.uploadFile(file, folder);
            mqProducer.sendCacheWarm(url);
            return Result.ok(Map.of("url", url, "name", originalName != null ? originalName : "file"));
        } catch (Exception e) {
            log.error("文件上传失败", e);
            return Result.fail("上传失败：" + e.getMessage());
        }
    }

    /**
     * 批量上传文件到 OSS
     * @param files 上传的文件数组
     * @param folder 存储文件夹（可选，默认 attachment）
     * @return 文件 URL 列表
     */
    @PostMapping("/images")
    public Result<List<Map<String, String>>> uploadImages(
            @RequestParam("files") MultipartFile[] files,
            @RequestParam(value = "folder", defaultValue = "attachment") String folder) {
        try {
            List<Map<String, String>> results = new ArrayList<>();
            for (MultipartFile file : files) {
                String originalName = file.getOriginalFilename();
                String url = ossService.uploadFile(file, folder);
                results.add(Map.of("url", url, "name", originalName != null ? originalName : "file"));
                mqProducer.sendCacheWarm(url);
            }
            return Result.ok(results);
        } catch (Exception e) {
            log.error("批量文件上传失败", e);
            return Result.fail("上传失败：" + e.getMessage());
        }
    }

    /**
     * 上传材料文件（专门用于办件材料）
     * @param file 上传的文件
     * @return 文件 URL 和原始文件名
     */
    @RateLimit(key = "upload", limit = 10, window = 60, message = "上传过于频繁，请1分钟后再试")
    @PostMapping("/material")
    public Result<Map<String, String>> uploadMaterial(@RequestParam("file") MultipartFile file) {
        try {
            String originalName = file.getOriginalFilename();
            String url = ossService.uploadFile(file, "material");
            mqProducer.sendCacheWarm(url);
            return Result.ok(Map.of("url", url, "name", originalName != null ? originalName : "file"));
        } catch (Exception e) {
            log.error("材料上传失败", e);
            return Result.fail("材料上传失败：" + e.getMessage());
        }
    }

    /**
     * 上传头像文件
     * @param file 上传的文件
     * @return 文件 URL 和原始文件名
     */
    @RateLimit(key = "upload", limit = 5, window = 60, message = "上传过于频繁，请1分钟后再试")
    @PostMapping("/avatar")
    public Result<Map<String, String>> uploadAvatar(@RequestParam("file") MultipartFile file) {
        try {
            String originalName = file.getOriginalFilename();
            String url = ossService.uploadFile(file, "avatar");
            mqProducer.sendCacheWarm(url);
            return Result.ok(Map.of("url", url, "name", originalName != null ? originalName : "file"));
        } catch (Exception e) {
            log.error("头像上传失败", e);
            return Result.fail("头像上传失败：" + e.getMessage());
        }
    }
}
