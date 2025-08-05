package com.lms.common.constant;

/**
 * 通用常量定义
 */
public class CommonConstants {
    
    /**
     * 系统默认编码
     */
    public static final String DEFAULT_CHARSET = "UTF-8";
    
    /**
     * 默认分页大小
     */
    public static final int DEFAULT_PAGE_SIZE = 20;
    
    /**
     * 最大分页大小
     */
    public static final int MAX_PAGE_SIZE = 1000;
    
    /**
     * 成功状态码
     */
    public static final int SUCCESS_CODE = 0;
    
    /**
     * 失败状态码
     */
    public static final int ERROR_CODE = -1;
    
    /**
     * JWT Token前缀
     */
    public static final String TOKEN_PREFIX = "Bearer ";
    
    /**
     * JWT Token请求头
     */
    public static final String TOKEN_HEADER = "Authorization";
    
    /**
     * 追踪ID请求头
     */
    public static final String TRACE_ID_HEADER = "X-Trace-Id";
    
    /**
     * 用户ID上下文键
     */
    public static final String USER_ID_KEY = "userId";
    
    /**
     * 用户名上下文键
     */
    public static final String USERNAME_KEY = "username";
    
    /**
     * 私有构造函数，防止实例化
     */
    private CommonConstants() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }
}
