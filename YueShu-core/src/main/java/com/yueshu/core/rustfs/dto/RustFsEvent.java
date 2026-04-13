package com.yueshu.core.rustfs.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

/**
 * @author yuetao
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class RustFsEvent {
    @JsonProperty("Records")
    private Record[] records;

    public Record getFirstRecord() {
        if (records != null && records.length > 0) {
            return records[0];
        }
        return null;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Record {
        @JsonProperty("s3")
        public S3Info s3;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class S3Info {
        @JsonProperty("object")
        public S3Object object;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class S3Object {
        @JsonProperty("key")
        public String key;

        @JsonProperty("size")
        public long size;

        @JsonProperty("contentType")
        public String contentType;

        // --- 辅助方法：获取解码后的真实路径 ---
        public String getDecodedKey() {
            if (key == null) return null;
            try {
                return URLDecoder.decode(key, StandardCharsets.UTF_8);
            } catch (Exception e) {
                return key; // 解码失败返回原值
            }
        }
    }
}
