package com.lms.common.util;

import org.slf4j.MDC;

import java.util.UUID;

/**
 * 追踪ID工具类
 */
public class TraceIdUtil {
    
    private static final String TRACE_ID_KEY = "traceId";
    
    /**
     * 生成追踪ID
     */
    public static String generateTraceId() {
        return UUID.randomUUID().toString().replace("-", "");
    }
    
    /**
     * 设置追踪ID到MDC
     */
    public static void setTraceId(String traceId) {
        MDC.put(TRACE_ID_KEY, traceId);
    }
    
    /**
     * 获取当前追踪ID
     */
    public static String getTraceId() {
        return MDC.get(TRACE_ID_KEY);
    }
    
    /**
     * 清除追踪ID
     */
    public static void clearTraceId() {
        MDC.remove(TRACE_ID_KEY);
    }
    
    /**
     * 清除所有MDC
     */
    public static void clearAll() {
        MDC.clear();
    }
    
    /**
     * 私有构造函数，防止实例化
     */
    private TraceIdUtil() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }
}
