package com.ruoyi.biz.service.impl;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;
import javax.servlet.http.HttpServletResponse;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.redis.RedisCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.biz.mapper.BizOrderMapper;
import com.ruoyi.biz.mapper.BizOrderDetailMapper;
import com.ruoyi.biz.mapper.BizCustomerFlowMapper;
import com.ruoyi.biz.domain.BizOrder;
import com.ruoyi.biz.domain.BizOrderDetail;
import com.ruoyi.biz.domain.BizCustomerFlow;
import com.ruoyi.biz.service.IBizOrderService;

@Service
public class BizOrderServiceImpl implements IBizOrderService {
    
    @Autowired
    private BizOrderMapper bizOrderMapper;
    
    @Autowired
    private BizOrderDetailMapper bizOrderDetailMapper;
    
    @Autowired
    private BizCustomerFlowMapper bizCustomerFlowMapper;
    
    @Autowired
    private RedisCache redisCache;
    
    @Override
    public List<BizOrder> selectBizOrderList(BizOrder bizOrder) {
        List<BizOrder> list = bizOrderMapper.selectBizOrderList(bizOrder);
        for (BizOrder order : list) {
            BizOrderDetail query = new BizOrderDetail();
            query.setOrderId(order.getOrderId());
            order.setBizOrderDetailList(bizOrderDetailMapper.selectBizOrderDetailList(query));
        }
        return list;
    }
    
    @Override
    public BizOrder selectBizOrderByOrderId(Long orderId) {
        BizOrder order = bizOrderMapper.selectBizOrderByOrderId(orderId);
        if (order != null) {
            BizOrderDetail query = new BizOrderDetail();
            query.setOrderId(orderId);
            order.setBizOrderDetailList(bizOrderDetailMapper.selectBizOrderDetailList(query));
        }
        return order;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertBizOrder(BizOrder bizOrder) {
        bizOrder.setCreateTime(DateUtils.getNowDate());
        // 自动规则引擎：判断异常
        if (bizOrder.getIsAnomaly() == null) {
            bizOrder.setIsAnomaly(isOrderAnomalous(bizOrder) ? 1 : 0);
        }
        int rows = bizOrderMapper.insertBizOrder(bizOrder);
        insertBizOrderDetail(bizOrder);
        syncCustomerFlow(bizOrder); // 同步客流
        return rows;
    }
    
    /**
     * 解决Controller报错：实现导入逻辑
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AjaxResult importOrderData(List<BizOrder> orderList, boolean updateSupport) {
        if (orderList == null || orderList.isEmpty()) {
            return AjaxResult.error("导入数据不能为空");
        }
        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        
        for (BizOrder order : orderList) {
            try {
                BizOrder query = new BizOrder();
                query.setOrderNo(order.getOrderNo());
                List<BizOrder> existList = bizOrderMapper.selectBizOrderList(query);
                
                if (existList.isEmpty()) {
                    order.setDataSource("Excel导入");
                    this.insertBizOrder(order);
                    successNum++;
                } else if (updateSupport) {
                    order.setOrderId(existList.get(0).getOrderId());
                    this.updateBizOrder(order);
                    successNum++;
                } else {
                    failureNum++;
                    failureMsg.append("<br/>流水号 ").append(order.getOrderNo()).append(" 已存在");
                }
            } catch (Exception e) {
                failureNum++;
                failureMsg.append("<br/>流水号 ").append(order.getOrderNo()).append(" 错误:").append(e.getMessage());
            }
        }
        if (failureNum > 0) {
            return AjaxResult.error("共失败" + failureNum + "条：" + failureMsg.toString());
        }
        return AjaxResult.success("成功导入" + successNum + "条数据");
    }
    
    @Override
    public String createExportTask(Long[] orderIds) {
        String taskId = UUID.randomUUID().toString();
        redisCache.setCacheObject("export_progress:" + taskId, 0, 10, TimeUnit.MINUTES);
        // 异步更新进度
        new Thread(() -> {
            try {
                for (int i = 0; i < orderIds.length; i++) {
                    Thread.sleep(200); // 模拟耗时
                    int progress = (int) (((double) (i + 1) / orderIds.length) * 100);
                    redisCache.setCacheObject("export_progress:" + taskId, progress, 10, TimeUnit.MINUTES);
                }
            } catch (Exception ignored) {}
        }).start();
        return taskId;
    }
    
    @Override
    public int getExportProgress(String taskId) {
        Integer progress = redisCache.getCacheObject("export_progress:" + taskId);
        return progress == null ? 0 : progress;
    }
    
    @Override
    public void exportBatchZip(HttpServletResponse response, Long[] orderIds) {
        // 逻辑由前端调用PDF生成并打包，后端此处留空或做记录
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertBizOrderBatch(List<BizOrder> orderList) {
        int rows = 0;
        for (BizOrder order : orderList) {
            rows += this.insertBizOrder(order);
        }
        return rows;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateBizOrder(BizOrder bizOrder) {
        bizOrderDetailMapper.deleteBizOrderDetailByOrderId(bizOrder.getOrderId());
        insertBizOrderDetail(bizOrder);
        return bizOrderMapper.updateBizOrder(bizOrder);
    }
    
    @Override
    public int deleteBizOrderByOrderId(Long orderId) {
        bizOrderDetailMapper.deleteBizOrderDetailByOrderId(orderId);
        return bizOrderMapper.deleteBizOrderByOrderId(orderId);
    }
    
    @Override
    public int deleteBizOrderByOrderIds(Long[] orderIds) {
        for (Long id : orderIds) {
            bizOrderDetailMapper.deleteBizOrderDetailByOrderId(id);
        }
        return bizOrderMapper.deleteBizOrderByOrderIds(orderIds);
    }
    
    @Override
    public List<Map<String, Object>> selectHotDishStat() {
        return bizOrderMapper.selectHotDishStat();
    }
    
    // ================= 私有逻辑 =================
    
    private void insertBizOrderDetail(BizOrder bizOrder) {
        List<BizOrderDetail> list = bizOrder.getBizOrderDetailList();
        if (list != null && !list.isEmpty()) {
            for (BizOrderDetail d : list) {
                d.setOrderId(bizOrder.getOrderId());
                bizOrderDetailMapper.insertBizOrderDetail(d);
            }
        }
    }
    
    private void syncCustomerFlow(BizOrder order) {
        if (!"堂食".equals(order.getPlatform()) || order.getCustomerCount() == null) return;
        BizCustomerFlow flow = new BizCustomerFlow();
        flow.setRecordDate(order.getOrderTime());
        flow.setArrivalTime(order.getOrderTime());
        flow.setHeadcount(Long.valueOf(order.getCustomerCount()));
        flow.setEntryUser("系统自动");
        flow.setRemark("订单关联:" + order.getOrderNo());
        bizCustomerFlowMapper.insertBizCustomerFlow(flow);
    }
    
    private boolean isOrderAnomalous(BizOrder order) {
        if (order.getTotalAmount() == null) return false;
        return order.getTotalAmount().compareTo(BigDecimal.ZERO) < 0 || order.getTotalAmount().compareTo(new BigDecimal("10000")) > 0;
    }
}