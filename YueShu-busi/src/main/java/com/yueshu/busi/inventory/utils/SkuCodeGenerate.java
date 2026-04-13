package com.yueshu.busi.inventory.utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

public class SkuCodeGenerate {
    // 2. 定义前缀
    private static final String PREFIX = "SK";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");


    /**
     * 生成 SKU 编码
     * 规则：SK + 年月日 + 4位随机数
     */
    public static String generateSkuCode() {
        String dateStr = LocalDateTime.now().format(DATE_FORMATTER);
        int randomNum = ThreadLocalRandom.current().nextInt(100000, 1000000);
        return PREFIX + dateStr + randomNum;
    }

}
