package com.ruoyi.biz.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.biz.mapper.BizAnalysisMapper;

/**
 * 核心数据分析与可视化大屏 Controller
 * 负责为前端 Echarts 图表提供格式化的 JSON 数据支撑
 *
 * @author 焦美
 */
@RestController
@RequestMapping("/biz/analysis")
public class BizAnalysisController extends BaseController
{
    @Autowired
    private BizAnalysisMapper bizAnalysisMapper;
    
    /**
     * 1. 菜品销量对比 (柱状图/饼图使用)
     * @param type 传 "hot" 查热销榜前10，传 "cold" 查滞销榜后5
     */
    @PreAuthorize("@ss.hasPermi('biz:analysis:list')")
    @GetMapping("/dish/ranking")
    public AjaxResult getDishRanking(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "hot") String type)
    {
        // 动态判定：hot=热销降序排前10，cold=滞销升序排前5
        String sortStr = "hot".equals(type) ? "DESC" : "ASC";
        int limit = "hot".equals(type) ? 10 : 5;
        
        return AjaxResult.success(bizAnalysisMapper.selectDishSalesRanking(startDate, endDate, limit, sortStr));
    }
    
    /**
     * 2. 客流时段峰值分析 (饼图/柱状图使用)
     */
    @PreAuthorize("@ss.hasPermi('biz:analysis:list')")
    @GetMapping("/flow/peak")
    public AjaxResult getFlowPeak(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate)
    {
        return AjaxResult.success(bizAnalysisMapper.selectCustomerFlowPeak(startDate, endDate));
    }
    
    /**
     * 3. 营收趋势与客流关联分析 (折线图/双Y轴混合图使用)
     * 能够直观呈现某段时间内的 总营收波动、客流波动 以及 计算出的人均营收
     */
    @PreAuthorize("@ss.hasPermi('biz:analysis:list')")
    @GetMapping("/revenue/trend")
    public AjaxResult getRevenueTrend(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate)
    {
        return AjaxResult.success(bizAnalysisMapper.selectRevenueAndFlowTrend(startDate, endDate));
    }
}