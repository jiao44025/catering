package com.ruoyi.biz.domain;

import java.math.BigDecimal;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 订单明细对象 biz_order_detail
 * 
 * @author 焦美
 * @date 2026-04-18
 */
public class BizOrderDetail extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 明细ID */
    private Long detailId;

    /** 关联订单ID */
    @Excel(name = "关联订单ID")
    private Long orderId;

    /** 关联菜品ID（可为空，用于异常记录） */
    @Excel(name = "关联菜品ID", readConverterExp = "可=为空，用于异常记录")
    private Long dishId;

    /** 采集过来的菜品名称 */
    @Excel(name = "采集过来的菜品名称")
    private String dishName;

    /** 销售数量 */
    @Excel(name = "销售数量")
    private Long quantity;

    /** 实际销售单价 */
    @Excel(name = "实际销售单价")
    private BigDecimal actualPrice;

    /** 该明细总价 */
    @Excel(name = "该明细总价")
    private BigDecimal totalPrice;

    public void setDetailId(Long detailId) 
    {
        this.detailId = detailId;
    }

    public Long getDetailId() 
    {
        return detailId;
    }
    public void setOrderId(Long orderId) 
    {
        this.orderId = orderId;
    }

    public Long getOrderId() 
    {
        return orderId;
    }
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
    public void setQuantity(Long quantity) 
    {
        this.quantity = quantity;
    }

    public Long getQuantity() 
    {
        return quantity;
    }
    public void setActualPrice(BigDecimal actualPrice) 
    {
        this.actualPrice = actualPrice;
    }

    public BigDecimal getActualPrice() 
    {
        return actualPrice;
    }
    public void setTotalPrice(BigDecimal totalPrice) 
    {
        this.totalPrice = totalPrice;
    }

    public BigDecimal getTotalPrice() 
    {
        return totalPrice;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("detailId", getDetailId())
            .append("orderId", getOrderId())
            .append("dishId", getDishId())
            .append("dishName", getDishName())
            .append("quantity", getQuantity())
            .append("actualPrice", getActualPrice())
            .append("totalPrice", getTotalPrice())
            .toString();
    }
}
