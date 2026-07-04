package com.smartlife.modules.media.service;

import com.smartlife.common.BusinessException;
import com.smartlife.common.ErrorCode;
import com.smartlife.config.SmartLifeProperties;
import com.smartlife.modules.media.dto.MediaUploadResponse;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class MediaStorageService {

    private static final DateTimeFormatter DIRECTORY_FORMAT = DateTimeFormatter.ofPattern("yyyyMM");

    private final SmartLifeProperties properties;

    public MediaStorageService(SmartLifeProperties properties) {
        this.properties = properties;
    }

    public MediaUploadResponse storePostMedia(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorCode.INVALID_ARGUMENT, "上传文件不能为空");
        }

        String mediaType = resolveMediaType(file.getContentType(), file.getOriginalFilename());
        String extension = resolveExtension(file.getOriginalFilename(), mediaType);
        String directory = "posts/" + LocalDate.now().format(DIRECTORY_FORMAT);
        String filename = UUID.randomUUID() + extension;
        Path rootPath = Paths.get(properties.getMedia().getPublicRoot()).toAbsolutePath().normalize();
        Path targetDirectory = rootPath.resolve(directory).normalize();
        Path targetFile = targetDirectory.resolve(filename).normalize();

        try {
            Files.createDirectories(targetDirectory);
            Files.copy(file.getInputStream(), targetFile, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException exception) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "媒体文件保存失败");
        }

        String mediaUrl = buildPublicUrl(directory + "/" + filename);
        return new MediaUploadResponse(mediaType, mediaUrl, "VIDEO".equals(mediaType) ? mediaUrl : mediaUrl);
    }

    private String buildPublicUrl(String relativePath) {
        String prefix = properties.getMedia().getPublicUrlPrefix();
        String normalizedPrefix = prefix.startsWith("/") ? prefix : "/" + prefix;
        return normalizedPrefix + "/" + relativePath.replace("\\", "/");
    }

    private String resolveMediaType(String contentType, String originalFilename) {
        String candidate = contentType == null ? "" : contentType.toLowerCase(Locale.ROOT);
        if (candidate.startsWith("image/")) {
            return "IMAGE";
        }
        if (candidate.startsWith("video/")) {
            return "VIDEO";
        }

        String filename = originalFilename == null ? "" : originalFilename.toLowerCase(Locale.ROOT);
        if (filename.endsWith(".mp4") || filename.endsWith(".mov") || filename.endsWith(".m4v")) {
            return "VIDEO";
        }
        if (filename.endsWith(".jpg") || filename.endsWith(".jpeg") || filename.endsWith(".png") || filename.endsWith(".webp")) {
            return "IMAGE";
        }
        throw new BusinessException(ErrorCode.INVALID_ARGUMENT, "仅支持图片或视频文件上传");
    }

    private String resolveExtension(String originalFilename, String mediaType) {
        if (originalFilename != null) {
            int dotIndex = originalFilename.lastIndexOf('.');
            if (dotIndex >= 0 && dotIndex < originalFilename.length() - 1) {
                return originalFilename.substring(dotIndex).toLowerCase(Locale.ROOT);
            }
        }
        return "VIDEO".equals(mediaType) ? ".mp4" : ".jpg";
    }
}
