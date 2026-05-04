package com.ruoyi.biz.domain;

import java.math.BigDecimal;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 菜品信息对象 biz_dish
 * 
 * @author 焦美
 * @date 2026-04-18
 */
public class BizDish extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 菜品ID */
    private Long dishId;

    /** 菜品名称 */
    @Excel(name = "菜品名称")
    private String dishName;

    /** 菜品分类（如：热菜、凉菜、主食） */
    @Excel(name = "菜品分类", readConverterExp = "如=：热菜、凉菜、主食")
    private String category;

    /** 默认单价 */
    @Excel(name = "默认单价")
    private BigDecimal unitPrice;

    /** 菜品状态（0正常，1停售） */
    @Excel(name = "菜品状态", readConverterExp = "0=正常，1停售")
    private String status;

    public void setDishId(Long dishId) 
    {
        this.dishId = dishId;
    }

    public Long getDishId() 
    {
        return dishId;
    }

    public void setDishName(String dishName) 
    {
        this.dishName = dishName;
    }

    public String getDishName() 
    {
        return dishName;
    }

    public void setCategory(String category) 
    {
        this.category = category;
    }

    public String getCategory() 
    {
        return category;
    }

    public void setUnitPrice(BigDecimal unitPrice) 
    {
        this.unitPrice = unitPrice;
    }

    public BigDecimal getUnitPrice() 
    {
        return unitPrice;
    }

    public void setStatus(String status) 
    {
        this.status = status;
    }

    public String getStatus() 
    {
        return status;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("dishId", getDishId())
            .append("dishName", getDishName())
            .append("category", getCategory())
            .append("unitPrice", getUnitPrice())
            .append("status", getStatus())
            .append("createTime", getCreateTime())
            .toString();
    }
}
