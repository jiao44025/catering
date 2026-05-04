package com.ruoyi.biz.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.biz.mapper.BizDataAnomalyMapper;
import com.ruoyi.biz.domain.BizDataAnomaly;
import com.ruoyi.biz.service.IBizDataAnomalyService;

/**
 * 异常数据处理工作台Service业务层处理
 * 
 * @author 焦美
 * @date 2026-04-18
 */
@Service
public class BizDataAnomalyServiceImpl implements IBizDataAnomalyService 
{
    @Autowired
    private BizDataAnomalyMapper bizDataAnomalyMapper;

    /**
     * 查询异常数据处理工作台
     * 
     * @param anomalyId 异常数据处理工作台主键
     * @return 异常数据处理工作台
     */
    @Override
    public BizDataAnomaly selectBizDataAnomalyByAnomalyId(Long anomalyId)
    {
        return bizDataAnomalyMapper.selectBizDataAnomalyByAnomalyId(anomalyId);
    }

    /**
     * 查询异常数据处理工作台列表
     * 
     * @param bizDataAnomaly 异常数据处理工作台
     * @return 异常数据处理工作台
     */
    @Override
    public List<BizDataAnomaly> selectBizDataAnomalyList(BizDataAnomaly bizDataAnomaly)
    {
        return bizDataAnomalyMapper.selectBizDataAnomalyList(bizDataAnomaly);
    }

    /**
     * 新增异常数据处理工作台
     * 
     * @param bizDataAnomaly 异常数据处理工作台
     * @return 结果
     */
    @Override
    public int insertBizDataAnomaly(BizDataAnomaly bizDataAnomaly)
    {
        return bizDataAnomalyMapper.insertBizDataAnomaly(bizDataAnomaly);
    }

    /**
     * 修改异常数据处理工作台
     * 
     * @param bizDataAnomaly 异常数据处理工作台
     * @return 结果
     */
    @Override
    public int updateBizDataAnomaly(BizDataAnomaly bizDataAnomaly)
    {
        return bizDataAnomalyMapper.updateBizDataAnomaly(bizDataAnomaly);
    }

    /**
     * 批量删除异常数据处理工作台
     * 
     * @param anomalyIds 需要删除的异常数据处理工作台主键
     * @return 结果
     */
    @Override
    public int deleteBizDataAnomalyByAnomalyIds(Long[] anomalyIds)
    {
        return bizDataAnomalyMapper.deleteBizDataAnomalyByAnomalyIds(anomalyIds);
    }

    /**
     * 删除异常数据处理工作台信息
     * 
     * @param anomalyId 异常数据处理工作台主键
     * @return 结果
     */
    @Override
    public int deleteBizDataAnomalyByAnomalyId(Long anomalyId)
    {
        return bizDataAnomalyMapper.deleteBizDataAnomalyByAnomalyId(anomalyId);
    }
}
