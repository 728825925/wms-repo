package com.yueshu.core.util;

public class StringUtils {
    public static String camelToSnake(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }

        StringBuilder result = new StringBuilder();
        char[] chars = str.toCharArray();

        for (int i = 0; i < chars.length; i++) {
            char c = chars[i];

            // 如果是大写字母，且不是第一个字符，则添加下划线
            if (Character.isUpperCase(c)) {
                if (i > 0) {
                    result.append('_');
                }
                result.append(Character.toLowerCase(c));
            } else {
                result.append(c);
            }
        }

        return result.toString();
    }

    /**
     * 驼峰转下划线（支持连续大写字母）
     * 例如：
     * roleCode      → role_code
     * dataScope     → data_scope
     * XMLHttpServer → xml_http_server
     */
    public static String camelToUnderline(String camel) {
        if (camel == null || camel.isEmpty()) {
            return camel;
        }
        // 先处理连续大写字母：XMLHttpRequest → XML_Http_Request
        String withUnderscores = camel.replaceAll("([a-z0-9])([A-Z])", "$1_$2");
        // 再处理首字母大写：XML_Http → xml_http
        withUnderscores = withUnderscores.replaceAll("([A-Z]+)([A-Z][a-z])", "$1_$2");
        return withUnderscores.toLowerCase();
    }

}
