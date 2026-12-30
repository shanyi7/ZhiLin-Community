package com.zhilin.community.utils;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.zhilin.community.exception.BusinessException;
import com.zhilin.community.pojo.properties.AliOSSProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class AliOSSUtils {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            ".jpg", ".jpeg", ".png", ".gif", ".webp"
    );

    private final AliOSSProperties aliOSSProperties;

    @Value("${app.upload.local-dir:uploads}")
    private String localUploadDir;

    @Value("${app.upload.public-base-url:}")
    private String publicBaseUrl;

    public String upload(MultipartFile multipartFile) throws IOException {
        if (multipartFile == null || multipartFile.isEmpty()) {
            throw new BusinessException("INVALID_FILE", "上传文件不能为空");
        }

        String originalFilename = multipartFile.getOriginalFilename();
        String extension = extractExtension(originalFilename);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BusinessException("UNSUPPORTED_FILE_TYPE", "仅支持 JPG/PNG/GIF/WEBP 格式图片");
        }

        byte[] bytes = multipartFile.getBytes();
        if (!isValidImageSignature(bytes)) {
            throw new BusinessException("INVALID_IMAGE_CONTENT", "文件内容不是有效的图片格式");
        }

        String generatedName = UUID.randomUUID() + extension;
        if (isOssConfigured()) {
            return uploadToAliOss(bytes, "image/" + generatedName);
        }
        return saveToLocalStorage(bytes, generatedName);
    }

    private boolean isValidImageSignature(byte[] b) {
        if (b == null || b.length < 12) {
            return false;
        }
        // JPEG: FF D8 FF
        if ((b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF) {
            return true;
        }
        // PNG: 89 50 4E 47 0D 0A 1A 0A
        if ((b[0] & 0xFF) == 0x89 && b[1] == 0x50 && b[2] == 0x4E && b[3] == 0x47) {
            return true;
        }
        // GIF: GIF87a / GIF89a
        if (b[0] == 'G' && b[1] == 'I' && b[2] == 'F' && b[3] == '8') {
            return true;
        }
        // WEBP: RIFF....WEBP
        return b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P';
    }

    private boolean isOssConfigured() {
        return StringUtils.hasText(aliOSSProperties.getEndpoint())
                && StringUtils.hasText(aliOSSProperties.getAccessKeyId())
                && StringUtils.hasText(aliOSSProperties.getAccessKeySecret())
                && StringUtils.hasText(aliOSSProperties.getBucketName())
                && !aliOSSProperties.getAccessKeyId().startsWith("your_");
    }

    private String uploadToAliOss(byte[] bytes, String objectName) throws IOException {
        String endpoint = aliOSSProperties.getEndpoint();
        String bucketName = aliOSSProperties.getBucketName();
        OSS ossClient = new OSSClientBuilder().build(
                endpoint,
                aliOSSProperties.getAccessKeyId(),
                aliOSSProperties.getAccessKeySecret()
        );
        try (InputStream inputStream = new ByteArrayInputStream(bytes)) {
            ossClient.putObject(bucketName, objectName, inputStream);
            String[] parts = endpoint.split("//", 2);
            String scheme = parts.length == 2 ? parts[0] : "https:";
            String host = parts.length == 2 ? parts[1] : endpoint;
            return scheme + "//" + bucketName + "." + host + "/" + objectName;
        } finally {
            ossClient.shutdown();
        }
    }

    private String saveToLocalStorage(byte[] bytes, String generatedName) throws IOException {
        Path uploadRoot = Paths.get(localUploadDir).toAbsolutePath().normalize();
        Files.createDirectories(uploadRoot);
        Path target = uploadRoot.resolve(generatedName).normalize();
        try (InputStream inputStream = new ByteArrayInputStream(bytes)) {
            Files.copy(inputStream, target, StandardCopyOption.REPLACE_EXISTING);
        }
        String trimmedBase = StringUtils.hasText(publicBaseUrl) ? publicBaseUrl.trim() : "";
        String base = trimmedBase.endsWith("/") ? trimmedBase.substring(0, trimmedBase.length() - 1) : trimmedBase;
        String url = base + "/uploads/" + generatedName;
        log.info("未配置阿里云OSS，图片已保存到本地存储: {}", url);
        return url;
    }

    private String extractExtension(String filename) {
        if (!StringUtils.hasText(filename)) {
            return ".png";
        }
        int dotIndex = filename.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == filename.length() - 1) {
            return "";
        }
        return filename.substring(dotIndex).toLowerCase(Locale.ROOT);
    }
}
