package com.ruoyi.biz.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 客流数据对象 biz_customer_flow
 * 
 * @author 焦美
 * @date 2026-04-18
 */
public class BizCustomerFlow extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 客流记录ID */
    private Long flowId;

    /** 记录日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "记录日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date recordDate;

    /** 时段（早餐、午餐、晚餐、夜宵） */
    @Excel(name = "时段", readConverterExp = "早=餐、午餐、晚餐、夜宵")
    private String mealPeriod;

    /** 客流人数 */
    @Excel(name = "客流人数")
    private Long headcount;

    /** 到店时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "到店时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date arrivalTime;

    /** 离店时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "离店时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date departureTime;

    /** 录入人（关联数据操作员） */
    @Excel(name = "录入人", readConverterExp = "关=联数据操作员")
    private String entryUser;

    /** 异常标记（0正常，1异常） */
    @Excel(name = "异常标记", readConverterExp = "0=正常，1异常")
    private String isAnomaly;

    public void setFlowId(Long flowId) 
    {
        this.flowId = flowId;
    }

    public Long getFlowId() 
    {
        return flowId;
    }

    public void setRecordDate(Date recordDate) 
    {
        this.recordDate = recordDate;
    }

    public Date getRecordDate() 
    {
        return recordDate;
    }

    public void setMealPeriod(String mealPeriod) 
    {
        this.mealPeriod = mealPeriod;
    }

    public String getMealPeriod() 
    {
        return mealPeriod;
    }

    public void setHeadcount(Long headcount) 
    {
        this.headcount = headcount;
    }

    public Long getHeadcount() 
    {
        return headcount;
    }

    public void setArrivalTime(Date arrivalTime) 
    {
        this.arrivalTime = arrivalTime;
    }

    public Date getArrivalTime() 
    {
        return arrivalTime;
    }

    public void setDepartureTime(Date departureTime) 
    {
        this.departureTime = departureTime;
    }

    public Date getDepartureTime() 
    {
        return departureTime;
    }

    public void setEntryUser(String entryUser) 
    {
        this.entryUser = entryUser;
    }

    public String getEntryUser() 
    {
        return entryUser;
    }

    public void setIsAnomaly(String isAnomaly) 
    {
        this.isAnomaly = isAnomaly;
    }

    public String getIsAnomaly() 
    {
        return isAnomaly;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("flowId", getFlowId())
            .append("recordDate", getRecordDate())
            .append("mealPeriod", getMealPeriod())
            .append("headcount", getHeadcount())
            .append("arrivalTime", getArrivalTime())
            .append("departureTime", getDepartureTime())
            .append("entryUser", getEntryUser())
            .append("isAnomaly", getIsAnomaly())
            .append("createTime", getCreateTime())
            .toString();
    }
}
