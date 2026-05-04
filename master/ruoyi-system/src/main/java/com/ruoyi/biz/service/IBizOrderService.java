package com.ruoyi.biz.service;

import java.util.List;
import java.util.Map;
import javax.servlet.http.HttpServletResponse;

import com.ruoyi.biz.domain.BizOrder;
import com.ruoyi.common.core.domain.AjaxResult;

/**
 * 营业订单Service接口
 */
public interface IBizOrderService {
    /**
     * 查询订单详情
     */
    public BizOrder selectBizOrderByOrderId(Long orderId);
    
    /**
     * 查询订单列表
     */
    public List<BizOrder> selectBizOrderList(BizOrder bizOrder);
    
    /**
     * 新增订单
     */
    public int insertBizOrder(BizOrder bizOrder);
    
    /**
     * 批量新增POS订单
     */
    public int insertBizOrderBatch(List<BizOrder> orderList);
    
    /**
     * 修改订单
     */
    public int updateBizOrder(BizOrder bizOrder);
    
    /**
     * 批量删除订单
     */
    public int deleteBizOrderByOrderIds(Long[] orderIds);
    
    /**
     * 删除订单信息
     */
    public int deleteBizOrderByOrderId(Long orderId);
    
    /**
     * 查询热销菜品统计
     */
    public List<Map<String, Object>> selectHotDishStat();
    
    /**
     * 导入订单数据 (解决Controller报错的关键)
     */
    public AjaxResult importOrderData(List<BizOrder> orderList, boolean updateSupport);
    
    /**
     * 创建异步导出任务
     */
    public String createExportTask(Long[] orderIds);
    
    /**
     * 获取导出进度
     */
    public int getExportProgress(String taskId);
    
    /**
     * 批量导出打包
     */
    public void exportBatchZip(HttpServletResponse response, Long[] orderIds);
}