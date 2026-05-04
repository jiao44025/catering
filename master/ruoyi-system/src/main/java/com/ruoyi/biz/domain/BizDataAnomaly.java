package com.ruoyi.biz.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 异常数据处理工作台对象 biz_data_anomaly
 * 
 * @author 焦美
 * @date 2026-04-18
 */
public class BizDataAnomaly extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 异常记录ID */
    private Long anomalyId;

    /** 异常来源（订单、客流明细等） */
    @Excel(name = "异常来源", readConverterExp = "订=单、客流明细等")
    private String sourceType;

    /** 关联的具体问题数据ID */
    @Excel(name = "关联的具体问题数据ID")
    private Long sourceId;

    /** 触发的规则（如：金额&lt;=0, 重复订单） */
    @Excel(name = "触发的规则", readConverterExp = "如=：金额&lt;=0,,重=复订单")
    private String anomalyRule;

    /** 异常描述（明确标注出错误原因） */
    @Excel(name = "异常描述", readConverterExp = "明=确标注出错误原因")
    private String anomalyDesc;

    /** 处理状态（0待处理, 1已修正, 2已作废） */
    @Excel(name = "处理状态", readConverterExp = "0=待处理,,1=已修正,,2=已作废")
    private String status;

    /** 处理人 */
    @Excel(name = "处理人")
    private String handlerBy;

    /** 处理时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "处理时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date handleTime;

    /** 修正或归档的备注说明 */
    @Excel(name = "修正或归档的备注说明")
    private String handleRemark;

    public void setAnomalyId(Long anomalyId) 
    {
        this.anomalyId = anomalyId;
    }

    public Long getAnomalyId() 
    {
        return anomalyId;
    }

    public void setSourceType(String sourceType) 
    {
        this.sourceType = sourceType;
    }

    public String getSourceType() 
    {
        return sourceType;
    }

    public void setSourceId(Long sourceId) 
    {
        this.sourceId = sourceId;
    }

    public Long getSourceId() 
    {
        return sourceId;
    }

    public void setAnomalyRule(String anomalyRule) 
    {
        this.anomalyRule = anomalyRule;
    }

    public String getAnomalyRule() 
    {
        return anomalyRule;
    }

    public void setAnomalyDesc(String anomalyDesc) 
    {
        this.anomalyDesc = anomalyDesc;
    }

    public String getAnomalyDesc() 
    {
        return anomalyDesc;
    }

    public void setStatus(String status) 
    {
        this.status = status;
    }

    public String getStatus() 
    {
        return status;
    }

    public void setHandlerBy(String handlerBy) 
    {
        this.handlerBy = handlerBy;
    }

    public String getHandlerBy() 
    {
        return handlerBy;
    }

    public void setHandleTime(Date handleTime) 
    {
        this.handleTime = handleTime;
    }

    public Date getHandleTime() 
    {
        return handleTime;
    }

    public void setHandleRemark(String handleRemark) 
    {
        this.handleRemark = handleRemark;
    }

    public String getHandleRemark() 
    {
        return handleRemark;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("anomalyId", getAnomalyId())
            .append("sourceType", getSourceType())
            .append("sourceId", getSourceId())
            .append("anomalyRule", getAnomalyRule())
            .append("anomalyDesc", getAnomalyDesc())
            .append("status", getStatus())
            .append("handlerBy", getHandlerBy())
            .append("handleTime", getHandleTime())
            .append("handleRemark", getHandleRemark())
            .toString();
    }
}
