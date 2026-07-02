package com.gov.chengdu.service;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.PutObjectRequest;
import com.aliyun.oss.model.OSSObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.io.InputStream;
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

    @PostConstruct
    public void init() {
        ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
        log.info("阿里云 OSS 客户端初始化成功，Bucket: {}", bucketName);
    }

    @PreDestroy
    public void destroy() {
        if (ossClient != null) {
            ossClient.shutdown();
            log.info("阿里云 OSS 客户端已关闭");
        }
    }

    /**
     * 上传文件到 OSS
     * @param file 上传的文件
     * @param folder 存储文件夹（如：material、avatar、attachment）
     * @return 文件访问 URL
     */
    public String uploadFile(MultipartFile file, String folder) {
        try {
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            // 生成唯一文件名
            String fileName = UUID.randomUUID().toString().replace("-", "") + extension;

            // 按日期分目录
            String dateDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            String objectKey = folder + "/" + dateDir + "/" + fileName;

            // 上传文件
            PutObjectRequest putObjectRequest = new PutObjectRequest(bucketName, objectKey, file.getInputStream());
            ossClient.putObject(putObjectRequest);

            // 返回访问 URL（公共读）
            String url = "https://" + bucketName + "." + endpoint + "/" + objectKey;
            log.info("文件上传成功: {}", url);

            return url;
        } catch (Exception e) {
            log.error("文件上传失败", e);
            throw new RuntimeException("文件上传失败: " + e.getMessage());
        }
    }

    /**
     * 删除 OSS 文件
     * @param fileUrl 文件 URL
     */
    public void deleteFile(String fileUrl) {
        try {
            // 从 URL 中提取 objectKey
            String prefix = "https://" + bucketName + "." + endpoint + "/";
            if (fileUrl.startsWith(prefix)) {
                String objectKey = fileUrl.substring(prefix.length());
                ossClient.deleteObject(bucketName, objectKey);
                log.info("文件删除成功: {}", objectKey);
            }
        } catch (Exception e) {
            log.error("文件删除失败", e);
        }
    }

    /**
     * 获取文件输入流（用于下载）
     * @param fileUrl 文件 URL
     * @return 文件输入流
     */
    public InputStream getFileStream(String fileUrl) {
        try {
            String prefix = "https://" + bucketName + "." + endpoint + "/";
            if (fileUrl.startsWith(prefix)) {
                String objectKey = fileUrl.substring(prefix.length());
                OSSObject ossObject = ossClient.getObject(bucketName, objectKey);
                return ossObject.getObjectContent();
            }
            throw new RuntimeException("无效的文件 URL");
        } catch (Exception e) {
            log.error("获取文件流失败", e);
            throw new RuntimeException("获取文件失败: " + e.getMessage());
        }
    }
}
