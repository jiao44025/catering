package com.ruoyi.biz.mapper;

import java.util.List;
import com.ruoyi.biz.domain.BizCustomerFlow;
import org.apache.ibatis.annotations.Mapper;

/**
 * 客流数据Mapper接口
 * 
 * @author 焦美
 * @date 2026-04-18
 */
@Mapper
public interface BizCustomerFlowMapper 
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
     * 删除客流数据
     * 
     * @param flowId 客流数据主键
     * @return 结果
     */
    public int deleteBizCustomerFlowByFlowId(Long flowId);

    /**
     * 批量删除客流数据
     * 
     * @param flowIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteBizCustomerFlowByFlowIds(Long[] flowIds);
}
