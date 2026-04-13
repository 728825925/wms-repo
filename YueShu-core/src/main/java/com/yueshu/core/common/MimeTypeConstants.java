package com.yueshu.core.common;

import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.List;

@Data
public class MimeTypeConstants {

    // --- 图片类 (Images) ---
    public static final String IMAGE_JPEG = "image/jpeg";
    public static final String IMAGE_PNG = "image/png";
    public static final String IMAGE_GIF = "image/gif";
    public static final String IMAGE_WEBP = "image/webp";
    public static final String IMAGE_SVG = "image/svg+xml";
    public static final String IMAGE_BMP = "image/bmp";

    // --- 文档类 (Documents) ---
    public static final String APPLICATION_PDF = "application/pdf";
    public static final String APPLICATION_MS_WORD = "application/msword";
    public static final String APPLICATION_MS_WORD_OPENXML = "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
    public static final String APPLICATION_MS_EXCEL = "application/vnd.ms-excel";
    public static final String APPLICATION_MS_EXCEL_OPENXML = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    public static final String APPLICATION_MS_POWERPOINT = "application/vnd.ms-powerpoint";
    public static final String APPLICATION_MS_POWERPOINT_OPENXML = "application/vnd.openxmlformats-officedocument.presentationml.presentation";
    public static final String TEXT_PLAIN = "text/plain";
    public static final String TEXT_CSV = "text/csv";

    // --- 视频类 (Video) ---
    public static final String VIDEO_MP4 = "video/mp4";
    public static final String VIDEO_WEBM = "video/webm";
    public static final String VIDEO_OGG = "video/ogg";
    public static final String VIDEO_QUICKTIME = "video/quicktime";

    // --- 音频类 (Audio) ---
    public static final String AUDIO_MPEG = "audio/mpeg";
    public static final String AUDIO_WAV = "audio/wav";
    public static final String AUDIO_OGG = "audio/ogg";
    public static final String AUDIO_AAC = "audio/aac";

    // --- 压缩包 (Archives) ---
    public static final String APPLICATION_ZIP = "application/zip";
    public static final String APPLICATION_X_RAR_COMPRESSED = "application/vnd.rar";
    public static final String APPLICATION_GZIP = "application/gzip";
    public static final String APPLICATION_X_7Z_COMPRESSED = "application/x-7z-compressed";

    // --- 危险类型黑名单 (永远拒绝) ---
    private static final List<String> BLACKLIST = Arrays.asList(
            "text/html",
            "text/javascript",
            "application/javascript",
            "application/x-javascript",
            "application/x-shockwave-flash",
            "application/x-msdownload", // .exe, .dll
            "application/x-executable",
            "application/octet-stream", // 建议拒绝未知二进制流，强制明确类型
            "image/svg+xml" // 注意：如果业务不需要 SVG 编辑，建议加入黑名单防止 XSS。如果需要，请从黑名单移除并在下方白名单保留
    );

    // --- 精确白名单 (针对 application/ 和 text/) ---
    private static final List<String> ALLOWED_APPLICATION_AND_TEXT = Arrays.asList(
            APPLICATION_PDF,
            APPLICATION_MS_WORD,
            APPLICATION_MS_WORD_OPENXML,
            APPLICATION_MS_EXCEL,
            APPLICATION_MS_EXCEL_OPENXML,
            APPLICATION_MS_POWERPOINT,
            APPLICATION_MS_POWERPOINT_OPENXML,
            TEXT_PLAIN,
            TEXT_CSV,
            APPLICATION_ZIP,
            APPLICATION_X_RAR_COMPRESSED,
            APPLICATION_GZIP,
            APPLICATION_X_7Z_COMPRESSED
    );

    /**
     * 校验 MIME Type 是否合法
     * 策略：
     * 1. 拒绝黑名单中的类型。
     * 2. 允许 image/, video/, audio/ 开头的所有类型 (除了黑名单)。
     * 3. application/ 和 text/ 必须在精确白名单中。
     *
     * @param mimeType 传入的 MIME Type
     * @return true 如果合法，false 如果非法
     */
    public static boolean checkMimeType(String mimeType) {
        if (StringUtils.isBlank(mimeType)) {
            return false;
        }

        // 统一转为小写并去除首尾空格
        String type = mimeType.trim().toLowerCase();

        // 1. 黑名单检查 (最高优先级)
        // 即使它是 image/svg+xml，如果在黑名单里也直接拒绝
        if (BLACKLIST.contains(type)) {
            return false;
        }

        // 2. 媒体类型通配符检查 (image/, video/, audio/)
        if (type.startsWith("image/") ||
                type.startsWith("video/") ||
                type.startsWith("audio/")) {
            return true;
        }

        // 3. 严格白名单检查 (application/, text/)
        if (type.startsWith("application/") || type.startsWith("text/")) {
            return ALLOWED_APPLICATION_AND_TEXT.contains(type);
        }

        // 4. 其他未知类型一律拒绝
        return false;
    }
}