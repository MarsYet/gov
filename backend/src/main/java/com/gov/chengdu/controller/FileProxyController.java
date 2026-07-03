package com.gov.chengdu.controller;

import com.gov.chengdu.service.OssService;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.concurrent.TimeUnit;

@Slf4j
@RestController
@RequestMapping("/files")
@RequiredArgsConstructor
public class FileProxyController {

    private final OssService ossService;

    @Value("${file.upload.path:./uploads/}")
    private String localUploadPath;

    private Path resolvedUploadPath;
    private Path cacheDir;
    private static final long BROWSER_MAX_AGE_SECONDS = 365L * 24 * 60 * 60;

    @PostConstruct
    public void init() {
        this.resolvedUploadPath = Paths.get(localUploadPath).toAbsolutePath().normalize();
        this.cacheDir = Paths.get("./cache/images").toAbsolutePath().normalize();
        try {
            Files.createDirectories(cacheDir);
            log.info("图片缓存目录: {}", cacheDir);
        } catch (Exception e) {
            log.warn("无法创建缓存目录: {}", e.getMessage());
        }
    }

    @GetMapping("/image/**")
    public ResponseEntity<Resource> proxyImage(HttpServletRequest request) {
        String requestUri = request.getRequestURI();
        int idx = requestUri.indexOf("/image/");
        if (idx == -1) return ResponseEntity.notFound().build();
        String objectKey = requestUri.substring(idx + 7);
        if (objectKey.isEmpty()) return ResponseEntity.notFound().build();
        return serveOssImage(objectKey, request);
    }

    @GetMapping("/local/**")
    public ResponseEntity<Resource> proxyLocal(HttpServletRequest request) {
        String requestUri = request.getRequestURI();
        int idx = requestUri.indexOf("/local/");
        if (idx == -1) return ResponseEntity.notFound().build();
        String objectKey = requestUri.substring(idx + 7);
        if (objectKey.isEmpty()) return ResponseEntity.notFound().build();

        Path localFile = resolvedUploadPath.resolve(objectKey);
        if (!Files.exists(localFile)) {
            return ResponseEntity.notFound().build();
        }
        return serveFromFile(localFile, request, objectKey);
    }

    @GetMapping("/proxy")
    public ResponseEntity<Resource> proxyByUrl(@RequestParam("url") String url, HttpServletRequest request) {
        if (url == null || url.isEmpty()) return ResponseEntity.notFound().build();
        try {
            String objectKey = ossService.extractObjectKey(url);
            return serveOssImage(objectKey, request);
        } catch (Exception e) {
            log.warn("URL 解析失败: {}", url);
            return ResponseEntity.notFound().build();
        }
    }

    private ResponseEntity<Resource> serveOssImage(String objectKey, HttpServletRequest request) {
        // 1. cache/images 缓存
        Path cachedFile = cacheDir.resolve(objectKey);
        if (Files.exists(cachedFile)) {
            return serveFromFile(cachedFile, request, objectKey);
        }

        // 2. uploads 本地目录
        Path localFile = resolvedUploadPath.resolve(objectKey);
        if (Files.exists(localFile)) {
            return serveFromFile(localFile, request, objectKey);
        }

        // 3. OSS 拉取并缓存
        if (ossService.isOssAvailable()) {
            try {
                Files.createDirectories(cachedFile.getParent());
                try (InputStream ossStream = ossService.getFileStreamByKey(objectKey)) {
                    Files.copy(ossStream, cachedFile, StandardCopyOption.REPLACE_EXISTING);
                }
                log.info("OSS image cached: {}", objectKey);
                return serveFromFile(cachedFile, request, objectKey);
            } catch (Exception e) {
                log.error("Proxy image failed: {}", objectKey, e);
            }
        }

        log.warn("Image not found: {}", objectKey);
        return ResponseEntity.notFound().build();
    }

    private ResponseEntity<Resource> serveFromFile(Path file, HttpServletRequest request, String objectKey) {
        try {
            long fileSize = Files.size(file);
            long lastModified = Files.getLastModifiedTime(file).toMillis();

            String ifModifiedSince = request.getHeader(HttpHeaders.IF_MODIFIED_SINCE);
            if (ifModifiedSince != null) {
                try {
                    ZonedDateTime ims = ZonedDateTime.parse(ifModifiedSince, DateTimeFormatter.RFC_1123_DATE_TIME);
                    if (lastModified <= ims.toInstant().toEpochMilli()) {
                        return ResponseEntity.status(304)
                                .cacheControl(cacheControl())
                                .lastModified(lastModified)
                                .build();
                    }
                } catch (DateTimeParseException ignored) {}
            }

            MediaType mediaType = MediaTypeFactory.getMediaType(objectKey)
                    .orElse(MediaType.APPLICATION_OCTET_STREAM);

            InputStreamResource resource = new InputStreamResource(Files.newInputStream(file));
            return ResponseEntity.ok()
                    .contentType(mediaType)
                    .contentLength(fileSize)
                    .cacheControl(cacheControl())
                    .lastModified(lastModified)
                    .eTag("\"" + fileSize + "-" + lastModified + "\"")
                    .body(resource);
        } catch (IOException e) {
            log.error("Read cache failed: {}", objectKey, e);
            return ResponseEntity.notFound().build();
        }
    }

    private CacheControl cacheControl() {
        return CacheControl.maxAge(BROWSER_MAX_AGE_SECONDS, TimeUnit.SECONDS)
                .cachePublic()
                .immutable();
    }
}
