package com.lms.domain.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 司机实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "lms_driver", indexes = {
    @Index(name = "idx_license_no", columnList = "license_no", unique = true),
    @Index(name = "idx_phone", columnList = "phone"),
    @Index(name = "idx_status", columnList = "status")
})
public class Driver extends BaseEntity {
    
    /**
     * 司机姓名
     */
    @NotBlank(message = "司机姓名不能为空")
    @Column(name = "name", nullable = false, length = 50)
    private String name;
    
    /**
     * 身份证号
     */
    @Pattern(regexp = "^[1-9]\\d{5}(18|19|20)\\d{2}((0[1-9])|(1[0-2]))(([0-2][1-9])|10|20|30|31)\\d{3}[0-9Xx]$", 
             message = "身份证号格式不正确")
    @Column(name = "id_card", length = 18)
    private String idCard;
    
    /**
     * 手机号
     */
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    @Column(name = "phone", nullable = false, length = 11)
    private String phone;
    
    /**
     * 驾驶证号
     */
    @NotBlank(message = "驾驶证号不能为空")
    @Column(name = "license_no", nullable = false, unique = true, length = 20)
    private String licenseNo;
    
    /**
     * 驾驶证类型：A1,A2,A3,B1,B2,C1,C2等
     */
    @NotBlank(message = "驾驶证类型不能为空")
    @Column(name = "license_type", nullable = false, length = 10)
    private String licenseType;
    
    /**
     * 驾驶证发证日期
     */
    @Column(name = "license_issue_date")
    private LocalDate licenseIssueDate;
    
    /**
     * 驾驶证到期日期
     */
    @Column(name = "license_expiry_date")
    private LocalDate licenseExpiryDate;
    
    /**
     * 从业资格证号
     */
    @Column(name = "qualification_no", length = 30)
    private String qualificationNo;
    
    /**
     * 从业资格证到期日期
     */
    @Column(name = "qualification_expiry_date")
    private LocalDate qualificationExpiryDate;
    
    /**
     * 紧急联系人
     */
    @Column(name = "emergency_contact", length = 50)
    private String emergencyContact;
    
    /**
     * 紧急联系人电话
     */
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "紧急联系人电话格式不正确")
    @Column(name = "emergency_phone", length = 11)
    private String emergencyPhone;
    
    /**
     * 家庭住址
     */
    @Column(name = "address", length = 200)
    private String address;
    
    /**
     * 入职日期
     */
    @Column(name = "hire_date")
    private LocalDate hireDate;
    
    /**
     * 司机状态：1-可用，2-执行任务中，3-休假，4-离职
     */
    @Column(name = "status", nullable = false)
    private Integer status = 1;
    
    /**
     * 驾驶经验年数
     */
    @Column(name = "experience_years")
    private Integer experienceYears;
    
    /**
     * 安全评分（0-100）
     */
    @Column(name = "safety_score")
    private Integer safetyScore = 100;
    
    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;
    
    /**
     * 司机状态枚举
     */
    public enum Status {
        AVAILABLE(1, "可用"),
        ON_DUTY(2, "执行任务中"),
        ON_LEAVE(3, "休假"),
        RESIGNED(4, "离职");
        
        private final Integer code;
        private final String desc;
        
        Status(Integer code, String desc) {
            this.code = code;
            this.desc = desc;
        }
        
        public Integer getCode() {
            return code;
        }
        
        public String getDesc() {
            return desc;
        }
    }
    
    /**
     * 检查是否可用
     */
    public boolean isAvailable() {
        return Status.AVAILABLE.getCode().equals(this.status);
    }
    
    /**
     * 检查驾驶证是否即将到期（30天内）
     */
    public boolean isLicenseExpiringSoon() {
        if (licenseExpiryDate == null) {
            return false;
        }
        return licenseExpiryDate.isBefore(LocalDate.now().plusDays(30));
    }
    
    /**
     * 检查从业资格证是否即将到期（30天内）
     */
    public boolean isQualificationExpiringSoon() {
        if (qualificationExpiryDate == null) {
            return false;
        }
        return qualificationExpiryDate.isBefore(LocalDate.now().plusDays(30));
    }
    
    /**
     * 脱敏手机号（显示前3位和后4位）
     */
    public String getMaskedPhone() {
        if (phone == null || phone.length() != 11) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }
    
    /**
     * 脱敏身份证号（显示前6位和后4位）
     */
    public String getMaskedIdCard() {
        if (idCard == null || idCard.length() != 18) {
            return idCard;
        }
        return idCard.substring(0, 6) + "********" + idCard.substring(14);
    }
}
