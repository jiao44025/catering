package com.ruoyi.biz.domain;

import java.math.BigDecimal;
import java.util.List;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 营业订单对象 biz_order
 *
 * @author 焦美
 * @date 2026-04-18
 */

public class BizOrder extends BaseEntity {
    private static final long serialVersionUID = 1L;
    
    /**
     * 订单内部ID
     */
    private Long orderId;
    
    /**
     * 订单流水号（POS机生成）
     */
    @Excel(name = "订单流水号")
    private String orderNo;
    
    /**
     * 平台（线下堂食、美团、饿了么等）
     */
    @Excel(name = "平台")
    private String platform;
    
    /**
     * 订单总金额
     */
    @Excel(name = "订单总金额")
    private BigDecimal totalAmount;
    
    /**
     * 就餐人数
     */
    @Excel(name = "就餐人数")
    private Long customerCount;
    
    /**
     * 下单/结账时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Excel(name = "下单/结账时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date orderTime;
    
    /**
     * 数据来源（POS对接/手动导入）
     */
    @Excel(name = "数据来源")
    private String dataSource;
    
    /**
     * 清洗模块标记位（0正常，1异常）
     */
    @Excel(name = "清洗模块标记位", readConverterExp = "0=正常，1=异常")
    private Integer isAnomaly;
    
    /**
     * 订单明细信息
     */
    private List<BizOrderDetail> bizOrderDetailList;
    
    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }
    
    public Long getOrderId() {
        return orderId;
    }
    
    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }
    
    public String getOrderNo() {
        return orderNo;
    }
    
    public void setPlatform(String platform) {
        this.platform = platform;
    }
    
    public String getPlatform() {
        return platform;
    }
    
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
    
    public void setCustomerCount(Long customerCount) {
        this.customerCount = customerCount;
    }
    
    public Long getCustomerCount() {
        return customerCount;
    }
    
    public void setOrderTime(Date orderTime) {
        this.orderTime = orderTime;
    }
    
    public Date getOrderTime() {
        return orderTime;
    }
    
    public void setDataSource(String dataSource) {
        this.dataSource = dataSource;
    }
    
    public String getDataSource() {
        return dataSource;
    }
    
    public void setIsAnomaly(Integer isAnomaly) {
        this.isAnomaly = isAnomaly;
    }
    
    public Integer getIsAnomaly() {
        return isAnomaly;
    }
    
    public List<BizOrderDetail> getBizOrderDetailList() {
        return bizOrderDetailList;
    }
    
    public void setBizOrderDetailList(List<BizOrderDetail> bizOrderDetailList) {
        this.bizOrderDetailList = bizOrderDetailList;
    }
    
    /**
     * 若依框架必须的 getId() 方法（已补全）
     */
    public Long getId() {
        return getOrderId();
    }
    
    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("orderId", getOrderId())
                .append("orderNo", getOrderNo())
                .append("platform", getPlatform())
                .append("totalAmount", getTotalAmount())
                .append("customerCount", getCustomerCount())
                .append("orderTime", getOrderTime())
                .append("dataSource", getDataSource())
                .append("isAnomaly", getIsAnomaly())
                .append("createTime", getCreateTime())
                .append("bizOrderDetailList", getBizOrderDetailList())
                .toString();
    }
}