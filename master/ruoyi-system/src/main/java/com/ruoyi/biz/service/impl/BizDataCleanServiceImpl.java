package com.ruoyi.biz.service.impl;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.biz.domain.BizOrder;
import com.ruoyi.biz.domain.BizCustomerFlow;
import com.ruoyi.biz.domain.BizDataAnomaly;
import com.ruoyi.biz.mapper.BizOrderMapper;
import com.ruoyi.biz.mapper.BizCustomerFlowMapper;
import com.ruoyi.biz.mapper.BizDataAnomalyMapper;
import com.ruoyi.biz.service.IBizDataCleanService;

/**
 * 数据清洗服务实现类
 */
@Service
public class BizDataCleanServiceImpl implements IBizDataCleanService {
    @Autowired
    private BizOrderMapper bizOrderMapper;
    
    @Autowired
    private BizCustomerFlowMapper bizCustomerFlowMapper;
    
    @Autowired
    private BizDataAnomalyMapper bizDataAnomalyMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startOrderDataClean() {
        BizOrder query = new BizOrder();
        List<BizOrder> orders = bizOrderMapper.selectBizOrderList(query);
        
        for (BizOrder order : orders) {
            if (order.getIsAnomaly() != null && order.getIsAnomaly() == 1) {
                continue;
            }
            
            boolean isError = false;
            String errorRule = "";
            String errorDesc = "";
            
            // 【规则 1】: 订单金额为负数 (最严重的数据错误)
            if (order.getTotalAmount() != null && order.getTotalAmount().compareTo(BigDecimal.ZERO) < 0) {
                isError = true;
                errorRule = "金额异常";
                errorDesc = "订单总金额为负数 (" + order.getTotalAmount() + ")，数据可能错乱";
            }
            // 🚀 修改【规则 2】: 只要就餐人数为0就是异常
            else if (order.getCustomerCount() != null && order.getCustomerCount() == 0) {
                isError = true;
                errorRule = "人数异常";
                errorDesc = "就餐人数为0，但产生了消费金额 (" + order.getTotalAmount() + " 元)";
            }
            // 【规则 3】: 天价订单防手滑 (超10000元)
            else if (order.getTotalAmount() != null && order.getTotalAmount().compareTo(new BigDecimal("10000")) > 0) {
                isError = true;
                errorRule = "天价订单";
                errorDesc = "单笔消费金额异常巨大 (" + order.getTotalAmount() + " 元)，需人工复核";
            }
            // 【规则 4】: 订单时间超限（晚于当前系统时间，即未来时间）
            else if (order.getOrderTime() != null && order.getOrderTime().after(DateUtils.getNowDate())) {
                isError = true;
                errorRule = "时间超限";
                errorDesc = "订单时间为未来时间，数据来源可疑";
            }
            
            // 若命中规则，执行标记和归档到工作台
            if (isError) {
                // 1. 更新源数据（订单表）为异常状态 1
                order.setIsAnomaly(1);
                bizOrderMapper.updateBizOrder(order);
                
                // 2. 写入异常工作台表
                BizDataAnomaly anomaly = new BizDataAnomaly();
                anomaly.setSourceType("订单");
                anomaly.setSourceId(order.getOrderId());
                anomaly.setAnomalyRule(errorRule);
                anomaly.setAnomalyDesc(errorDesc);
                anomaly.setStatus("0"); // 0=待处理
                anomaly.setCreateTime(DateUtils.getNowDate());
                bizDataAnomalyMapper.insertBizDataAnomaly(anomaly);
            }
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startCustomerFlowDataClean() {
        BizCustomerFlow query = new BizCustomerFlow();
        query.setIsAnomaly("0");
        List<BizCustomerFlow> flows = bizCustomerFlowMapper.selectBizCustomerFlowList(query);
        
        for (BizCustomerFlow flow : flows) {
            boolean isError = false;
            String errorRule = "";
            String errorDesc = "";
            
            if (flow.getHeadcount() == null || flow.getHeadcount() == 0) {
                isError = true;
                errorRule = "客流人数=0";
                errorDesc = flow.getMealPeriod() + "时段客流录入为0，需核实是否漏登";
            } else if (flow.getArrivalTime() != null && flow.getDepartureTime() != null
                    && flow.getArrivalTime().after(flow.getDepartureTime())) {
                isError = true;
                errorRule = "时间倒置";
                errorDesc = "离店时间早于到店时间，录入逻辑错误";
            }
            
            if (isError) {
                flow.setIsAnomaly("1");
                bizCustomerFlowMapper.updateBizCustomerFlow(flow);
                
                BizDataAnomaly anomaly = new BizDataAnomaly();
                anomaly.setSourceType("客流明细");
                anomaly.setSourceId(flow.getFlowId());
                anomaly.setAnomalyRule(errorRule);
                anomaly.setAnomalyDesc(errorDesc);
                anomaly.setStatus("0");
                anomaly.setCreateTime(DateUtils.getNowDate());
                bizDataAnomalyMapper.insertBizDataAnomaly(anomaly);
            }
        }
    }
}