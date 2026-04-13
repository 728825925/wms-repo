package com.yueshu.core.system.constant;

public class RegexPatterns {
    /**
     * 租户code
     */
    public static final String TENANT_CODE = "^TENANT_[0-9]{4,15}$";

    /** 通用名称（中文、英文、数字、中划线、下划线） */
    public static final String GENERAL_NAME = "^[\\u4e00-\\u9fa5a-zA-Z0-9_-]{2,50}$";

    /**
     * 用户名：4-20位字母、数字、下划线，不能以_开头或结尾
     */
    public static final String USERNAME = "^(?!_)(?!.*?_$)[a-zA-Z0-9_]{4,20}$";

    public static final String USERNAME_VALID_FAIL_MSG = "必须使用4-20位字母、数字、下划线，不能以_开头或结尾";

    /**
     * 昵称：2-20位中文、字母、数字、下划线
     */
    public static final String NICKNAME = "^[\u4e00-\u9fa5a-zA-Z0-9_]{2,20}$";

    /**
     * 真实姓名：2-10位中文或英文姓名（支持空格）
     */
    public static final String REAL_NAME = "^[\u4e00-\u9fa5a-zA-Z][\u4e00-\u9fa5a-zA-Z\\s]{1,9}$";

    /**
     * 密码强度（中等）：至少8位，包含字母和数字
     */
    public static final String PASSWORD_MEDIUM = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d@$!%*#?&]{8,}$";

    public static final String PASSWORD_MEDIUM_VALID_FAIL_MSG  = "密码强度（中等）：至少8位，包含字母和数字";

    /**
     * 密码强度（强）：至少8位，包含大小写字母、数字、特殊字符
     */
    public static final String PASSWORD_STRONG = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*#?&])[A-Za-z\\d@$!%*#?&]{8,}$";

    /**
     * 手机号（中国大陆）
     */
    public static final String PHONE = "^1[3-9]\\d{9}$";

    public static final String PHONE_VALID_FAIL_MSG = "请输入正确的手机号";

    /**
     * 邮箱
     */
    public static final String EMAIL = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@" +
            "(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";

    // ==================== 数字相关 ====================

    /**
     * 正整数（不包含0）
     */
    public static final String POSITIVE_INTEGER = "^[1-9]\\d*$";

    /**
     * 非负整数（包含0）
     */
    public static final String NON_NEGATIVE_INTEGER = "^\\d+$";

    /**
     * 浮点数（正负均可）
     */
    public static final String FLOAT = "^[-+]?([1-9]\\d*\\.\\d*|0\\.\\d*[1-9]\\d*|\\d+)$";

    /**
     * 金额（最多两位小数，如：123.45）
     */
    public static final String AMOUNT = "^\\d+(\\.\\d{1,2})?$";

    // ==================== 身份证与证件 ====================

    /**
     * 身份证号（18位，最后一位可能是X）
     */
    public static final String ID_CARD = "^\\d{17}[\\dXx]$";

    /**
     * 护照号码（通常为字母+数字，6-20位）
     */
    public static final String PASSPORT = "^[a-zA-Z0-9]{6,20}$";

    // ==================== 地址与编码 ====================

    /**
     * 邮政编码（6位数字）
     */
    public static final String ZIP_CODE = "^\\d{6}$";

    /**
     * IP 地址（IPv4）
     */
    public static final String IP_V4 = "^((25[0-5]|2[0-4]\\d|[01]?\\d\\d?)\\.){3}(25[0-5]|2[0-4]\\d|[01]?\\d\\d?)$";

    /**
     * 域名（支持子域名）
     */
    public static final String DOMAIN = "^(?:[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?\\.)+[a-zA-Z]{2,}$";

    /**
     * URL（支持 http, https, ftp）
     */
    public static final String URL = "^(https?|ftp)://[\\w.-]+(?:\\.[\\w\\.-]+)+[/\\w\\.-]*[?\\w&=\\+\\-%]*$";

    // ==================== 日期时间 ====================

    /**
     * 日期格式：yyyy-MM-dd
     */
    public static final String DATE = "^\\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12]\\d|3[01])$";

    /**
     * 时间格式：HH:mm:ss
     */
    public static final String TIME = "^([01]\\d|2[0-3]):[0-5]\\d:[0-5]\\d$";

    /**
     * 日期时间：yyyy-MM-dd HH:mm:ss
     */
    public static final String DATE_TIME = "^\\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12]\\d|3[01]) " +
            "([01]\\d|2[0-3]):[0-5]\\d:[0-5]\\d$";

    // ==================== 其他 ====================

    /**
     * 中文字符
     */
    public static final String CHINESE = "[\\u4e00-\\u9fa5]+";

    /**
     * 只包含汉字、字母、数字、下划线、中划线、点
     */
    public static final String SAFE_TEXT = "^[\\u4e00-\u9fa5a-zA-Z0-9_.-]+$";

    /**
     * HTML 标签（用于过滤或匹配）
     */
    public static final String HTML_TAG = "<[^>]+>";

    /**
     * UUID（标准格式）
     */
    public static final String UUID = "^[a-fA-F0-9]{8}-[a-fA-F0-9]{4}-[1-5][a-fA-F0-9]{3}-[89abAB][a-fA-F0-9]{3}-[a-fA-F0-9]{12}$";

}
