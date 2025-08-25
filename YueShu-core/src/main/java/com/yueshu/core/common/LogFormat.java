package com.yueshu.core.common;

public class LogFormat {
    private static final String SYS_INFO = "【系统信息】: ";
    // 定义ANSI转义序列
    private static final String ANSI_RESET = "\u001B[0m";
    private static final String ANSI_GREEN = "\u001B[32m"; // 绿色文字
    private static final String ANSI_BOLD = "\u001B[1m"; // 加粗文本

    public static String buildSysInfo(String message){
        return ANSI_BOLD + ANSI_GREEN + SYS_INFO + message + ANSI_RESET;
    }
}
