package com.gov.chengdu.service;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CacheWarmupService {

    private final OssService ossService;
    private final JdbcTemplate jdbcTemplate;

    @Value("${aliyun.oss.bucket-name}")
    private String bucketName;

    @Value("${aliyun.oss.endpoint}")
    private String endpoint;

    @Value("${file.upload.path:./uploads/}")
    private String localUploadPath;

    private Path cacheDir;

    @PostConstruct
    public void init() {
        this.cacheDir = Paths.get("./cache/images").toAbsolutePath().normalize();
        try {
            Files.createDirectories(cacheDir);
        } catch (Exception e) {
            log.warn("无法创建缓存目录: {}", e.getMessage());
        }
    }

    @EventListener(ApplicationReadyEvent.class)
    public void warmupCache() {
        log.info("开始图片缓存预热...");

        if (!ossService.isOssAvailable()) {
            log.warn("OSS 不可用，跳过缓存预热（将依赖已有本地缓存）");
            return;
        }

        List<String> allUrls = collectAllOssUrls();
        log.info("共发现 {} 个 OSS 文件需要预热", allUrls.size());

        int success = 0;
        int skip = 0;
        int fail = 0;

        for (String url : allUrls) {
            try {
                String objectKey = ossService.extractObjectKey(url);
                Path cachedFile = cacheDir.resolve(objectKey);

                if (Files.exists(cachedFile) && Files.size(cachedFile) > 0) {
                    skip++;
                    continue;
                }

                Files.createDirectories(cachedFile.getParent());
                try (InputStream stream = ossService.getFileStreamByKey(objectKey)) {
                    Files.copy(stream, cachedFile, StandardCopyOption.REPLACE_EXISTING);
                }
                success++;
            } catch (Exception e) {
                fail++;
                log.debug("预热失败 ({}): {}", url, e.getMessage());
            }
        }

        log.info("缓存预热完成: 成功={}, 跳过(已缓存)={}, 失败={}", success, skip, fail);
    }

    private List<String> collectAllOssUrls() {
        List<String> urls = new ArrayList<>();
        String ossPrefix = "https://" + bucketName + "." + endpoint;

        urls.addAll(queryUrls("SELECT avatar FROM sys_user WHERE avatar IS NOT NULL AND avatar != ''", ossPrefix));
        urls.addAll(queryUrls("SELECT electronic_cert_url FROM biz_certificate WHERE electronic_cert_url IS NOT NULL AND electronic_cert_url != ''", ossPrefix));
        urls.addAll(queryUrls("SELECT cover_url FROM cms_article WHERE cover_url IS NOT NULL AND cover_url != ''", ossPrefix));
        urls.addAll(queryUrls("SELECT file_url FROM cms_article_attachment WHERE file_url IS NOT NULL AND file_url != ''", ossPrefix));

        return urls;
    }

    private List<String> queryUrls(String sql, String ossPrefix) {
        List<String> urls = new ArrayList<>();
        try {
            List<String> rows = jdbcTemplate.queryForList(sql, String.class);
            for (String url : rows) {
                if (url != null && url.startsWith(ossPrefix)) {
                    urls.add(url);
                }
            }
        } catch (Exception e) {
            log.warn("查询 OSS URL 失败: {} — {}", sql, e.getMessage());
        }
        return urls;
    }
}
