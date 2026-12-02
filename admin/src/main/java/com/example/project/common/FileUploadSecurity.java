package com.example.project.common;

import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Security guardrails for file upload and download endpoints.
 * Enforces extension allowlists, byte size limits, and canonical root-directory containment
 * to prevent arbitrary file upload and path-traversal downloads.
 */
public final class FileUploadSecurity {
    public static final long MAX_FILE_BYTES = 10L * 1024L * 1024L; // 10 MiB
    public static final long MAX_IMAGE_BYTES = 5L * 1024L * 1024L; // 5 MiB

    public static final Set<String> ALLOWED_IMAGE_EXTS = Set.of(
            "png", "jpg", "jpeg", "webp", "gif"
    );

    public static final Set<String> ALLOWED_FILE_EXTS = Set.of(
            "png", "jpg", "jpeg", "webp", "gif",
            "pdf", "txt", "csv", "xlsx", "xls", "docx", "doc", "mp4"
    );

    private static final Pattern SAFE_FILENAME = Pattern.compile("^[A-Za-z0-9._-]{1,128}$");

    private FileUploadSecurity() {
    }

    public static String validateUpload(String originalFilename, long sizeBytes, boolean imageOnly) {
        if (originalFilename == null || originalFilename.trim().isEmpty()) {
            throw new IllegalArgumentException("文件名不能为空");
        }
        long maxBytes = imageOnly ? MAX_IMAGE_BYTES : MAX_FILE_BYTES;
        if (sizeBytes <= 0) {
            throw new IllegalArgumentException("上传文件不能为空");
        }
        if (sizeBytes > maxBytes) {
            throw new IllegalArgumentException("文件大小超出限制（最大 " + (maxBytes / (1024 * 1024)) + " MB）");
        }
        String baseName = originalFilename.replace('\\', '/');
        int slash = baseName.lastIndexOf('/');
        if (slash >= 0) {
            baseName = baseName.substring(slash + 1);
        }
        int dot = baseName.lastIndexOf('.');
        if (dot <= 0 || dot == baseName.length() - 1) {
            throw new IllegalArgumentException("文件缺少合法扩展名");
        }
        String ext = baseName.substring(dot + 1).toLowerCase(Locale.ROOT);
        Set<String> allowlist = imageOnly ? ALLOWED_IMAGE_EXTS : ALLOWED_FILE_EXTS;
        if (!allowlist.contains(ext)) {
            throw new IllegalArgumentException("不支持的文件类型: ." + ext);
        }
        return ext;
    }

    public static Path resolveSafeDownloadPath(Path baseDir, String requestedName) {
        if (requestedName == null || !SAFE_FILENAME.matcher(requestedName).matches()
                || requestedName.contains("..")) {
            throw new IllegalArgumentException("非法文件名");
        }
        Path root = baseDir.toAbsolutePath().normalize();
        Path resolved = root.resolve(requestedName).normalize();
        if (!resolved.startsWith(root) || resolved.equals(root)) {
            throw new SecurityException("禁止越权访问目录外文件");
        }
        return resolved;
    }
}
