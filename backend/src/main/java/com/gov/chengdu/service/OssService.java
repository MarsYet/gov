package com.gov.chengdu.service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.PutObjectRequest;
import com.aliyun.oss.model.OSSObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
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

    @Value("${file.upload.path:./uploads/}")
    private String localUploadPath;

    private OSS ossClient;
    private boolean ossAvailable = true;
    private Path resolvedUploadPath;

    @PostConstruct
    public void init() {
        // 解析为绝对路径，避免 Tomcat 临时目录问题
        this.resolvedUploadPath = Paths.get(localUploadPath).toAbsolutePath().normalize();
        try {
            Files.createDirectories(resolvedUploadPath);
            log.info("本地存储目录: {}", resolvedUploadPath);
        } catch (Exception e) {
            log.warn("无法创建本地存储目录: {}", e.getMessage());
        }

        try {
            ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
            ossClient.getBucketInfo(bucketName);
            ossAvailable = true;
            log.info("阿里云 OSS 客户端初始化成功，Bucket: {}", bucketName);
        } catch (Exception e) {
            ossAvailable = false;
            ossClient = null;
            log.warn("OSS 不可用（欠费/网络等原因），将使用本地存储兜底: {}", e.getMessage());
        }
    }

    @PreDestroy
    public void destroy() {
        if (ossClient != null) {
            ossClient.shutdown();
            log.info("阿里云 OSS 客户端已关闭");
        }
    }

    public boolean isOssAvailable() {
        return ossAvailable && ossClient != null;
    }

    /**
     * 上传文件到 OSS / 本地兜底
     */
    public String uploadFile(MultipartFile file, String folder) {
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String fileName = UUID.randomUUID().toString().replace("-", "") + extension;
        String dateDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String objectKey = folder + "/" + dateDir + "/" + fileName;

        if (!isOssAvailable()) {
            return uploadToLocal(file, fileName, dateDir, objectKey);
        }

        try {
            PutObjectRequest putObjectRequest = new PutObjectRequest(bucketName, objectKey, file.getInputStream());
            ossClient.putObject(putObjectRequest);
            String url = "https://" + bucketName + "." + endpoint + "/" + objectKey;
            log.info("文件上传成功: {}", url);
            return url;
        } catch (Exception e) {
            log.error("OSS 上传失败，回退到本地存储", e);
            return uploadToLocal(file, fileName, dateDir, objectKey);
        }
    }

    private String uploadToLocal(MultipartFile file, String fileName, String dateDir, String objectKey) {
        try {
            Path localDir = resolvedUploadPath.resolve(dateDir);
            Files.createDirectories(localDir);
            Path localFile = localDir.resolve(fileName);
            file.transferTo(localFile.toFile());
            String proxyUrl = "/files/local/" + objectKey;
            log.info("本地存储成功: {} -> {}", localFile, proxyUrl);
            return proxyUrl;
        } catch (Exception e) {
            log.error("本地存储失败", e);
            throw new RuntimeException("文件存储失败: " + e.getMessage());
        }
    }

    /**
     * 获取文件输入流（用于下载/代理）
     */
    public InputStream getFileStream(String fileUrl) {
        if (fileUrl != null && fileUrl.startsWith("/files/local/")) {
            String objectKey = fileUrl.replace("/files/local/", "");
            return getLocalFileStreamByKey(objectKey);
        }
        String objectKey = extractObjectKey(fileUrl);
        return getFileStreamByKey(objectKey);
    }

    public InputStream getFileStreamByKey(String objectKey) {
        try {
            if (!isOssAvailable()) {
                return getLocalFileStreamByKey(objectKey);
            }
            OSSObject ossObject = ossClient.getObject(bucketName, objectKey);
            return ossObject.getObjectContent();
        } catch (Exception e) {
            log.warn("OSS 获取文件失败，尝试本地缓存: {}", objectKey);
            return getLocalFileStreamByKey(objectKey);
        }
    }

    public InputStream getLocalFileStreamByKey(String objectKey) {
        Path localFile = resolvedUploadPath.resolve(objectKey);
        if (Files.exists(localFile)) {
            try {
                return Files.newInputStream(localFile);
            } catch (Exception e) {
                log.error("读取本地文件失败: {}", localFile, e);
            }
        }
        throw new RuntimeException("文件不存在（OSS欠费且本地无缓存）: " + objectKey);
    }

    public String extractObjectKey(String fileUrl) {
        String prefix = "https://" + bucketName + "." + endpoint + "/";
        if (fileUrl != null && fileUrl.startsWith(prefix)) {
            return fileUrl.substring(prefix.length());
        }
        throw new RuntimeException("无效的文件 URL: " + fileUrl);
    }

    public void deleteFile(String fileUrl) {
        try {
            String prefix = "https://" + bucketName + "." + endpoint + "/";
            if (fileUrl.startsWith(prefix)) {
                String objectKey = fileUrl.substring(prefix.length());
                if (isOssAvailable()) {
                    ossClient.deleteObject(bucketName, objectKey);
                }
                log.info("文件删除成功: {}", objectKey);
            }
        } catch (Exception e) {
            log.error("文件删除失败", e);
        }
    }
}
