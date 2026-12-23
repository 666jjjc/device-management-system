package com.dms.device.service;

import com.dms.device.common.BusinessException;
import com.dms.device.config.MinioConfig;
import io.minio.BucketExistsArgs;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.SetBucketPolicyArgs;
import io.minio.http.Method;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * MinIO 文件上传服务（头像、设备图片）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileService {

    private static final Set<String> IMAGE_EXT = Set.of("jpg", "jpeg", "png", "gif", "webp", "bmp");
    private static final Set<String> DOC_EXT = Set.of("pdf", "doc", "docx", "xls", "xlsx", "txt", "md");

    private final MinioClient minioClient;
    private final MinioConfig minioConfig;
    private volatile boolean bucketReady = false;

    /**
     * 上传文件
     *
     * @param file   文件
     * @param module 业务目录：avatar / device / common
     */
    public Map<String, String> upload(MultipartFile file, String module) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要上传的文件");
        }
        String original = file.getOriginalFilename() == null ? "file" : file.getOriginalFilename();
        String ext = original.contains(".")
                ? original.substring(original.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT)
                : "";
        if (!IMAGE_EXT.contains(ext) && !DOC_EXT.contains(ext)) {
            throw new BusinessException("不支持的文件类型：" + ext + "，仅支持图片/文档");
        }
        if (file.getSize() > 10 * 1024 * 1024) {
            throw new BusinessException("文件大小不能超过 10MB");
        }

        String biz = (module == null || module.isBlank()) ? "common" : module.replaceAll("[^a-zA-Z0-9_-]", "");
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String objectName = biz + "/" + datePath + "/" + UUID.randomUUID().toString().replace("-", "")
                + (ext.isEmpty() ? "" : "." + ext);

        try {
            ensureBucket();
            try (InputStream in = file.getInputStream()) {
                minioClient.putObject(PutObjectArgs.builder()
                        .bucket(minioConfig.getBucket())
                        .object(objectName)
                        .stream(in, file.getSize(), -1)
                        .contentType(file.getContentType() == null ? "application/octet-stream" : file.getContentType())
                        .build());
            }
            String url = publicUrl(objectName);
            log.info("文件上传成功: {} -> {}", original, url);
            return Map.of("url", url, "objectName", objectName, "name", original);
        } catch (Exception e) {
            log.error("MinIO 上传失败", e);
            throw new BusinessException("文件上传失败，请检查 MinIO 服务（" + minioConfig.getEndpoint()
                    + "）是否启动、桶权限是否正确。原因：" + e.getMessage());
        }
    }

    /** 删除对象（按 URL 或 objectName） */
    public void delete(String objectNameOrUrl) {
        if (objectNameOrUrl == null || objectNameOrUrl.isBlank()) {
            return;
        }
        String objectName = objectNameOrUrl;
        String marker = "/" + minioConfig.getBucket() + "/";
        int idx = objectName.indexOf(marker);
        if (idx >= 0) {
            objectName = objectName.substring(idx + marker.length());
        }
        try {
            minioClient.removeObject(RemoveObjectArgs.builder()
                    .bucket(minioConfig.getBucket())
                    .object(objectName)
                    .build());
        } catch (Exception e) {
            log.warn("删除 MinIO 对象失败: {}", e.getMessage());
        }
    }

    /** 生成带签名的临时访问地址（桶未公开读时可用） */
    public String presignedUrl(String objectName) {
        try {
            return minioClient.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
                    .method(Method.GET)
                    .bucket(minioConfig.getBucket())
                    .object(objectName)
                    .expiry((int) Math.min(minioConfig.getPresignedExpiry(), Integer.MAX_VALUE))
                    .build());
        } catch (Exception e) {
            throw new BusinessException("生成文件访问地址失败：" + e.getMessage());
        }
    }

    private String publicUrl(String objectName) {
        String base = minioConfig.getPublicBaseUrl() == null || minioConfig.getPublicBaseUrl().isBlank()
                ? minioConfig.getEndpoint()
                : minioConfig.getPublicBaseUrl();
        return base.replaceAll("/$", "") + "/" + minioConfig.getBucket() + "/" + objectName;
    }

    /** 桶不存在则创建，并设置为公开只读，保证图片可直接访问 */
    private void ensureBucket() throws Exception {
        if (bucketReady) {
            return;
        }
        synchronized (this) {
            if (bucketReady) {
                return;
            }
            String bucket = minioConfig.getBucket();
            boolean exists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
            if (!exists) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
                log.info("已创建 MinIO 桶: {}", bucket);
            }
            String policy = """
                    {
                      "Version": "2012-10-17",
                      "Statement": [
                        {
                          "Effect": "Allow",
                          "Principal": {"AWS": ["*"]},
                          "Action": ["s3:GetObject"],
                          "Resource": ["arn:aws:s3:::%s/*"]
                        }
                      ]
                    }
                    """.formatted(bucket);
            minioClient.setBucketPolicy(SetBucketPolicyArgs.builder().bucket(bucket).config(policy).build());
            bucketReady = true;
        }
    }
}
