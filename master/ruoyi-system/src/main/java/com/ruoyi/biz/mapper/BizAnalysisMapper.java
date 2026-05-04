package com.ruoyi.biz.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 数据分析与可视化大屏专用的 Mapper 接口
 *
 * @author 焦美
 */
@Mapper
public interface BizAnalysisMapper
{
    /**
     * 菜品销量排行分析 (热销 Top N 或 滞销 Bottom N)
     */
    public List<Map<String, Object>> selectDishSalesRanking(
            @Param("startDate") String startDate,
            @Param("endDate") String endDate,
            @Param("limit") int limit,
            @Param("sortStr") String sortStr);
    
    /**
     * 客流高峰时段计算及占比
     */
    public List<Map<String, Object>> selectCustomerFlowPeak(
            @Param("startDate") String startDate,
            @Param("endDate") String endDate);
    
    /**
     * 营收趋势与客流关联分析 (包含总营收、总客流、人均消费)
     */
    public List<Map<String, Object>> selectRevenueAndFlowTrend(
            @Param("startDate") String startDate,
            @Param("endDate") String endDate);
}