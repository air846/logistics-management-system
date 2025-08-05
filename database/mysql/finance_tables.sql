-- 费用结算相关表

-- 1. 费用类型表
CREATE TABLE IF NOT EXISTS lms_expense_type (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    type_code VARCHAR(32) NOT NULL UNIQUE COMMENT '费用类型编码',
    type_name VARCHAR(100) NOT NULL COMMENT '费用类型名称',
    category INT NOT NULL COMMENT '费用分类: 1-运输费用 2-仓储费用 3-包装费用 4-保险费用 5-其他费用',
    unit VARCHAR(20) COMMENT '计费单位',
    description VARCHAR(500) COMMENT '描述',
    is_active BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否启用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_by VARCHAR(50),
    INDEX idx_type_code (type_code),
    INDEX idx_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='费用类型表';

-- 2. 费用结算单表
CREATE TABLE IF NOT EXISTS lms_expense_settlement (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    settlement_no VARCHAR(32) NOT NULL UNIQUE COMMENT '结算单号',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    order_no VARCHAR(32) NOT NULL COMMENT '订单号',
    customer_id BIGINT COMMENT '客户ID',
    customer_name VARCHAR(100) COMMENT '客户名称',
    settlement_type INT NOT NULL COMMENT '结算类型: 1-应收 2-应付',
    settlement_status INT NOT NULL DEFAULT 1 COMMENT '结算状态: 1-待结算 2-部分结算 3-已结算 4-已取消',
    total_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '总金额',
    settled_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '已结算金额',
    remaining_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '剩余金额',
    settlement_date DATE COMMENT '结算日期',
    due_date DATE COMMENT '到期日期',
    currency VARCHAR(10) DEFAULT 'CNY' COMMENT '币种',
    exchange_rate DECIMAL(10,4) DEFAULT 1.0000 COMMENT '汇率',
    tax_rate DECIMAL(5,4) DEFAULT 0.0000 COMMENT '税率',
    tax_amount DECIMAL(12,2) DEFAULT 0.00 COMMENT '税额',
    discount_amount DECIMAL(12,2) DEFAULT 0.00 COMMENT '折扣金额',
    remark VARCHAR(500) COMMENT '备注',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_by VARCHAR(50),
    version BIGINT DEFAULT 0,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    INDEX idx_settlement_no (settlement_no),
    INDEX idx_order_id (order_id),
    INDEX idx_order_no (order_no),
    INDEX idx_customer_id (customer_id),
    INDEX idx_settlement_type (settlement_type),
    INDEX idx_settlement_status (settlement_status),
    INDEX idx_settlement_date (settlement_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='费用结算单表';

-- 3. 费用明细表
CREATE TABLE IF NOT EXISTS lms_expense_detail (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    settlement_id BIGINT NOT NULL COMMENT '结算单ID',
    expense_type_id BIGINT NOT NULL COMMENT '费用类型ID',
    expense_type_code VARCHAR(32) NOT NULL COMMENT '费用类型编码',
    expense_type_name VARCHAR(100) NOT NULL COMMENT '费用类型名称',
    quantity DECIMAL(10,2) DEFAULT 1.00 COMMENT '数量',
    unit_price DECIMAL(10,2) NOT NULL COMMENT '单价',
    amount DECIMAL(12,2) NOT NULL COMMENT '金额',
    tax_rate DECIMAL(5,4) DEFAULT 0.0000 COMMENT '税率',
    tax_amount DECIMAL(12,2) DEFAULT 0.00 COMMENT '税额',
    description VARCHAR(500) COMMENT '费用描述',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_settlement_id (settlement_id),
    INDEX idx_expense_type_id (expense_type_id),
    INDEX idx_expense_type_code (expense_type_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='费用明细表';

-- 4. 收付款记录表
CREATE TABLE IF NOT EXISTS lms_payment_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    payment_no VARCHAR(32) NOT NULL UNIQUE COMMENT '收付款单号',
    settlement_id BIGINT NOT NULL COMMENT '结算单ID',
    settlement_no VARCHAR(32) NOT NULL COMMENT '结算单号',
    payment_type INT NOT NULL COMMENT '收付款类型: 1-收款 2-付款',
    payment_method INT NOT NULL COMMENT '付款方式: 1-现金 2-银行转账 3-支票 4-承兑汇票 5-其他',
    amount DECIMAL(12,2) NOT NULL COMMENT '金额',
    payment_date DATE NOT NULL COMMENT '收付款日期',
    bank_account VARCHAR(100) COMMENT '银行账户',
    reference_no VARCHAR(100) COMMENT '参考号/凭证号',
    remark VARCHAR(500) COMMENT '备注',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_by VARCHAR(50),
    INDEX idx_payment_no (payment_no),
    INDEX idx_settlement_id (settlement_id),
    INDEX idx_settlement_no (settlement_no),
    INDEX idx_payment_type (payment_type),
    INDEX idx_payment_date (payment_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收付款记录表';

-- 插入费用类型基础数据
INSERT INTO lms_expense_type (type_code, type_name, category, unit, description, created_by) VALUES
('TRANSPORT_FEE', '运输费', 1, '公里', '按公里计算的运输费用', 'system'),
('FUEL_FEE', '燃油费', 1, '升', '车辆燃油费用', 'system'),
('TOLL_FEE', '过路费', 1, '次', '高速公路通行费', 'system'),
('STORAGE_FEE', '仓储费', 2, '天', '货物仓储费用', 'system'),
('HANDLING_FEE', '装卸费', 2, '吨', '货物装卸费用', 'system'),
('PACKAGING_FEE', '包装费', 3, '件', '货物包装费用', 'system'),
('INSURANCE_FEE', '保险费', 4, '单', '货物运输保险费', 'system'),
('OTHER_FEE', '其他费用', 5, '项', '其他杂项费用', 'system');

-- 插入测试结算单数据
INSERT INTO lms_expense_settlement (settlement_no, order_id, order_no, customer_id, customer_name, 
    settlement_type, settlement_status, total_amount, settled_amount, remaining_amount, 
    settlement_date, due_date, created_by) VALUES
('ST001', 1, 'ORD001', 1, '北京科技有限公司', 1, 1, 5800.00, 0.00, 5800.00, '2024-06-21', '2024-07-21', 'system'),
('ST002', 2, 'ORD002', 2, '上海贸易公司', 1, 2, 3200.00, 1600.00, 1600.00, '2024-06-21', '2024-07-21', 'system'),
('ST003', 3, 'ORD003', 3, '广州物流公司', 1, 3, 4500.00, 4500.00, 0.00, '2024-06-20', '2024-07-20', 'system'),
('ST004', 4, 'ORD004', 4, '深圳制造企业', 2, 1, 2800.00, 0.00, 2800.00, '2024-06-21', '2024-07-21', 'system'),
('ST005', 5, 'ORD005', 5, '成都商贸公司', 2, 2, 3600.00, 1800.00, 1800.00, '2024-06-21', '2024-07-21', 'system');
