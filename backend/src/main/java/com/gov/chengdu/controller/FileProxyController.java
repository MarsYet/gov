package com.gov.chengdu.controller;

import com.gov.chengdu.service.OssService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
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

/**
 * 图片代理控制器 —— OSS 图片本地缓存 + 浏览器强缓存，减少 OSS 流量
 */
@Slf4j
@RestController
@RequestMapping("/files")
@RequiredArgsConstructor
public class FileProxyController {

    private final OssService ossService;

    private static final Path CACHE_DIR = Paths.get("./cache/images");
    private static final long BROWSER_MAX_AGE_SECONDS = 365L * 24 * 60 * 60;

    @GetMapping("/image/**")
    public ResponseEntity<Resource> proxyImage(HttpServletRequest request) {
        String requestUri = request.getRequestURI();
        int idx = requestUri.indexOf("/image/");
        if (idx == -1) return ResponseEntity.notFound().build();
        String objectKey = requestUri.substring(idx + 7);
        if (objectKey.isEmpty()) return ResponseEntity.notFound().build();

        Path cachedFile = CACHE_DIR.resolve(objectKey);
        if (Files.exists(cachedFile)) {
            return serveFromCache(cachedFile, request, objectKey);
        }

        try {
            Files.createDirectories(cachedFile.getParent());
            try (InputStream ossStream = ossService.getFileStreamByKey(objectKey)) {
                Files.copy(ossStream, cachedFile, StandardCopyOption.REPLACE_EXISTING);
            }
            log.info("OSS image cached: {}", objectKey);
            return serveFromCache(cachedFile, request, objectKey);
        } catch (Exception e) {
            log.error("Proxy image failed: {}", objectKey, e);
            return ResponseEntity.notFound().build();
        }
    }

    private ResponseEntity<Resource> serveFromCache(Path file, HttpServletRequest request, String objectKey) {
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
