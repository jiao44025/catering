package com.ruoyi.biz.service.impl;

import java.util.List;

import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.exception.ServiceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.biz.mapper.BizCustomerFlowMapper;
import com.ruoyi.biz.domain.BizCustomerFlow;
import com.ruoyi.biz.service.IBizCustomerFlowService;

/**
 * 客流数据Service业务层处理
 * * @author 焦美
 *
 * @date 2026-04-18
 */
@Service
public class BizCustomerFlowServiceImpl implements IBizCustomerFlowService {
    @Autowired
    private BizCustomerFlowMapper bizCustomerFlowMapper;
    
    /**
     * 校验客流数据录入逻辑
     */
    private void validateCustomerFlow(BizCustomerFlow flow) {
        if (flow.getHeadcount() == null || flow.getHeadcount() <= 0) {
            throw new ServiceException("录入失败：客流人数必须为正整数");
        }
        if (flow.getArrivalTime() != null && flow.getDepartureTime() != null
                && flow.getArrivalTime().after(flow.getDepartureTime())) {
            throw new ServiceException("录入失败：离店时间不能早于到店时间");
        }
    }
    
    /**
     * 查询客流数据
     * * @param flowId 客流数据主键
     *
     * @return 客流数据
     */
    @Override
    public BizCustomerFlow selectBizCustomerFlowByFlowId(Long flowId) {
        return bizCustomerFlowMapper.selectBizCustomerFlowByFlowId(flowId);
    }
    
    /**
     * 查询客流数据列表
     * * @param bizCustomerFlow 客流数据
     *
     * @return 客流数据
     */
    @Override
    public List<BizCustomerFlow> selectBizCustomerFlowList(BizCustomerFlow bizCustomerFlow) {
        return bizCustomerFlowMapper.selectBizCustomerFlowList(bizCustomerFlow);
    }
    
    /**
     * 新增客流数据
     * * @param bizCustomerFlow 客流数据
     *
     * @return 结果
     */
    @Override
    public int insertBizCustomerFlow(BizCustomerFlow bizCustomerFlow) {
        // 插入前进行基础业务逻辑校验
        validateCustomerFlow(bizCustomerFlow);
        bizCustomerFlow.setCreateTime(DateUtils.getNowDate());
        return bizCustomerFlowMapper.insertBizCustomerFlow(bizCustomerFlow);
    }
    
    /**
     * 修改客流数据
     * * @param bizCustomerFlow 客流数据
     *
     * @return 结果
     */
    @Override
    public int updateBizCustomerFlow(BizCustomerFlow bizCustomerFlow) {
        // 更新前进行基础业务逻辑校验
        validateCustomerFlow(bizCustomerFlow);
        return bizCustomerFlowMapper.updateBizCustomerFlow(bizCustomerFlow);
    }
    
    /**
     * 批量删除客流数据
     * * @param flowIds 需要删除的客流数据主键
     *
     * @return 结果
     */
    @Override
    public int deleteBizCustomerFlowByFlowIds(Long[] flowIds) {
        return bizCustomerFlowMapper.deleteBizCustomerFlowByFlowIds(flowIds);
    }
    
    /**
     * 删除客流数据信息
     * * @param flowId 客流数据主键
     *
     * @return 结果
     */
    @Override
    public int deleteBizCustomerFlowByFlowId(Long flowId) {
        return bizCustomerFlowMapper.deleteBizCustomerFlowByFlowId(flowId);
    }
}