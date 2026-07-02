package com.gov.chengdu.service;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.OSSObject;
import com.aliyun.oss.model.PutObjectRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Slf4j
@Service
public class OssService {

    @Value("${aliyun.oss.endpoint}")
    private String endpoint;

    @Value("${aliyun.oss.access-key-id}")
    private String accessKeyId;

    @Value("${aliyun.oss.access-key-secret}")
    private String accessKeySecret;

    @Value("${aliyun.oss.bucket-name}")
    private String bucketName;

    private OSS ossClient;

    /** 本地文件缓存根目录 */
    private static final String LOCAL_CACHE_ROOT = "./cache/files/";

    /** OSS URL 前缀，用于识别和转换 */
    public String getOssUrlPrefix() {
        return "https://" + bucketName + "." + endpoint + "/";
    }

    @PostConstruct
    public void init() {
        try {
            ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
            log.info("阿里云 OSS 客户端初始化成功，Bucket: {}", bucketName);
        } catch (Exception e) {
            log.warn("阿里云 OSS 客户端初始化失败（OSS欠费或网络不通），将仅使用本地缓存: {}", e.getMessage());
            ossClient = null;
        }
        // 确保本地缓存目录存在
        try {
            Files.createDirectories(Paths.get(LOCAL_CACHE_ROOT));
        } catch (IOException e) {
            log.error("创建本地缓存目录失败", e);
        }
    }

    @PreDestroy
    public void destroy() {
        if (ossClient != null) {
            ossClient.shutdown();
            log.info("阿里云 OSS 客户端已关闭");
        }
    }

    /**
     * 上传文件（本地缓存优先，OSS 容错）
     * @param file 上传的文件
     * @param folder 存储文件夹（如：material、avatar、attachment、article）
     * @return 本地访问 URL（/api/files/...）
     */
    public String uploadFile(MultipartFile file, String folder) {
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }

        // 生成唯一文件名
        String fileName = UUID.randomUUID().toString().replace("-", "") + extension;

        // 按日期分目录（与 OSS 保持一致的 objectKey 结构）
        String dateDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String objectKey = folder + "/" + dateDir + "/" + fileName;

        // 1. 保存到本地缓存（优先保证）
        Path localFile = Paths.get(LOCAL_CACHE_ROOT, objectKey);
        try {
            Files.createDirectories(localFile.getParent());
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, localFile, StandardCopyOption.REPLACE_EXISTING);
            }
            log.info("文件已保存到本地缓存: {}", localFile);
        } catch (IOException e) {
            log.error("保存到本地缓存失败", e);
            throw new RuntimeException("文件保存失败: " + e.getMessage());
        }

        // 2. 尝试上传到 OSS（非阻塞，失败不影响本地缓存）
        if (ossClient != null) {
            try {
                PutObjectRequest putObjectRequest = new PutObjectRequest(bucketName, objectKey, localFile.toFile());
                ossClient.putObject(putObjectRequest);
                log.info("文件已上传到 OSS: {}", objectKey);
            } catch (Exception e) {
                log.warn("上传 OSS 失败（可能欠费），文件仅保存在本地缓存: {}", e.getMessage());
            }
        }

        // 返回本地访问 URL
        return "/api/files/" + objectKey;
    }

    /**
     * 获取本地缓存文件路径
     */
    public Path getLocalCachePath(String objectKey) {
        return Paths.get(LOCAL_CACHE_ROOT, objectKey);
    }

    /**
     * 检查本地缓存中是否存在
     */
    public boolean existsLocally(String objectKey) {
        return Files.exists(getLocalCachePath(objectKey));
    }

    /**
     * 从 OSS 下载文件到本地缓存，返回本地路径
     */
    public Path downloadToLocalCache(String objectKey) {
        if (ossClient == null) {
            throw new RuntimeException("OSS 不可用，无法下载文件");
        }
        Path localFile = getLocalCachePath(objectKey);
        try {
            Files.createDirectories(localFile.getParent());
            OSSObject ossObject = ossClient.getObject(bucketName, objectKey);
            try (InputStream inputStream = ossObject.getObjectContent()) {
                Files.copy(inputStream, localFile, StandardCopyOption.REPLACE_EXISTING);
            }
            log.info("从 OSS 下载到本地缓存成功: {}", objectKey);
            return localFile;
        } catch (Exception e) {
            log.error("从 OSS 下载文件失败: {}", objectKey, e);
            throw new RuntimeException("从 OSS 下载文件失败: " + e.getMessage());
        }
    }

    /**
     * 获取或下载到本地缓存（先查本地，没有则从 OSS 下载）
     */
    public Path getOrCache(String objectKey) {
        Path localFile = getLocalCachePath(objectKey);
        if (Files.exists(localFile)) {
            return localFile;
        }
        return downloadToLocalCache(objectKey);
    }

    /**
     * 从完整 OSS URL 中提取 objectKey
     */
    public String extractObjectKey(String fileUrl) {
        String prefix = getOssUrlPrefix();
        if (fileUrl != null && fileUrl.startsWith(prefix)) {
            return fileUrl.substring(prefix.length());
        }
        throw new RuntimeException("无效的文件 URL: " + fileUrl);
    }

    /**
     * 判断 URL 是否为本系统的 OSS URL
     */
    public boolean isOssUrl(String url) {
        return url != null && url.startsWith(getOssUrlPrefix());
    }

    /**
     * 删除文件（本地缓存 + OSS）
     */
    public void deleteFile(String fileUrl) {
        try {
            String prefix = getOssUrlPrefix();
            if (fileUrl.startsWith(prefix)) {
                String objectKey = fileUrl.substring(prefix.length());
                // 删除本地缓存
                Path localFile = getLocalCachePath(objectKey);
                try {
                    Files.deleteIfExists(localFile);
                } catch (IOException ignored) {}
                // 删除 OSS 文件
                if (ossClient != null) {
                    ossClient.deleteObject(bucketName, objectKey);
                }
                log.info("文件删除成功: {}", objectKey);
            }
        } catch (Exception e) {
            log.error("文件删除失败", e);
        }
    }

    /**
     * 获取文件输入流（先查本地缓存，没有则从 OSS 获取）
     */
    public InputStream getFileStream(String fileUrl) {
        String objectKey = extractObjectKey(fileUrl);
        return getFileStreamByKey(objectKey);
    }

    /**
     * 根据 objectKey 获取文件流（先本地，后 OSS）
     */
    public InputStream getFileStreamByKey(String objectKey) {
        // 先查本地缓存
        Path localFile = getLocalCachePath(objectKey);
        if (Files.exists(localFile)) {
            try {
                return new FileInputStream(localFile.toFile());
            } catch (IOException e) {
                log.warn("读取本地缓存失败，回退到 OSS: {}", objectKey);
            }
        }
        // 从 OSS 获取
        if (ossClient == null) {
            throw new RuntimeException("OSS 不可用且本地缓存不存在: " + objectKey);
        }
        try {
            OSSObject ossObject = ossClient.getObject(bucketName, objectKey);
            return ossObject.getObjectContent();
        } catch (Exception e) {
            log.error("获取文件流失败: {}", objectKey, e);
            throw new RuntimeException("获取文件失败: " + e.getMessage());
        }
    }
}
