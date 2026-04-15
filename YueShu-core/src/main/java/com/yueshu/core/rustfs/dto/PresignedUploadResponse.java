package com.yueshu.core.rustfs.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 预签名上传：URL + 客户端 PUT 时必须携带的头（与签名一致，否则 403）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PresignedUploadResponse {
    private String url;
    /**
     * 非空时，PUT 必须带同名请求头 Cache-Control，值与本字段完全一致
     */
    private String putCacheControl;
}
