package com.ruoyi.biz.service;

import java.util.List;
import com.ruoyi.biz.domain.BizCustomerFlow;

/**
 * 客流数据Service接口
 * 
 * @author 焦美
 * @date 2026-04-18
 */
public interface IBizCustomerFlowService 
{
    /**
     * 查询客流数据
     * 
     * @param flowId 客流数据主键
     * @return 客流数据
     */
    public BizCustomerFlow selectBizCustomerFlowByFlowId(Long flowId);

    /**
     * 查询客流数据列表
     * 
     * @param bizCustomerFlow 客流数据
     * @return 客流数据集合
     */
    public List<BizCustomerFlow> selectBizCustomerFlowList(BizCustomerFlow bizCustomerFlow);

    /**
     * 新增客流数据
     * 
     * @param bizCustomerFlow 客流数据
     * @return 结果
     */
    public int insertBizCustomerFlow(BizCustomerFlow bizCustomerFlow);

    /**
     * 修改客流数据
     * 
     * @param bizCustomerFlow 客流数据
     * @return 结果
     */
    public int updateBizCustomerFlow(BizCustomerFlow bizCustomerFlow);

    /**
     * 批量删除客流数据
     * 
     * @param flowIds 需要删除的客流数据主键集合
     * @return 结果
     */
    public int deleteBizCustomerFlowByFlowIds(Long[] flowIds);

    /**
     * 删除客流数据信息
     * 
     * @param flowId 客流数据主键
     * @return 结果
     */
    public int deleteBizCustomerFlowByFlowId(Long flowId);
}
