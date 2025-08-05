package com.lms.application.dto.finance;

import lombok.Data;

/**
 * 费用结算查询请求
 */
@Data
public class FinanceQueryRequest {
    
    /**
     * 页码
     */
    private Integer page = 1;
    
    /**
     * 页大小
     */
    private Integer size = 10;
    
    /**
     * 结算单号
     */
    private String settlementNo;
    
    /**
     * 订单号
     */
    private String orderNo;
    
    /**
     * 客户名称
     */
    private String customerName;
    
    /**
     * 结算类型
     */
    private Integer settlementType;
    
    /**
     * 结算状态
     */
    private Integer settlementStatus;
    
    /**
     * 开始日期
     */
    private String startDate;
    
    /**
     * 结束日期
     */
    private String endDate;
    
    /**
     * 最小金额
     */
    private String minAmount;
    
    /**
     * 最大金额
     */
    private String maxAmount;
    
    /**
     * 是否逾期
     */
    private Boolean overdue;
    
    /**
     * 排序字段
     */
    private String sortField = "createdAt";
    
    /**
     * 排序方向
     */
    private String sortDirection = "desc";
}
