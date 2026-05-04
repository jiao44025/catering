package com.ruoyi.biz.mapper;

import java.util.List;
import com.ruoyi.biz.domain.BizOrderDetail;
import org.apache.ibatis.annotations.Mapper;

/**
 * 订单明细Mapper接口
 * * @author 焦美
 */
@Mapper
public interface BizOrderDetailMapper
{
    /**
     * 查询订单明细列表
     * * @param bizOrderDetail 订单明细
     * @return 订单明细集合
     */
    public List<BizOrderDetail> selectBizOrderDetailList(BizOrderDetail bizOrderDetail);
    
    /**
     * 新增订单明细
     * * @param bizOrderDetail 订单明细
     * @return 结果
     */
    public int insertBizOrderDetail(BizOrderDetail bizOrderDetail);
    
    /**
     * 通过订单ID删除明细
     * * @param orderId 订单ID
     * @return 结果
     */
    public int deleteBizOrderDetailByOrderId(Long orderId);
}