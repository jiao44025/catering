package com.ruoyi.biz.service;

import java.util.List;
import com.ruoyi.biz.domain.BizDataAnomaly;

/**
 * 异常数据处理工作台Service接口
 * 
 * @author 焦美
 * @date 2026-04-18
 */
public interface IBizDataAnomalyService 
{
    /**
     * 查询异常数据处理工作台
     * 
     * @param anomalyId 异常数据处理工作台主键
     * @return 异常数据处理工作台
     */
    public BizDataAnomaly selectBizDataAnomalyByAnomalyId(Long anomalyId);

    /**
     * 查询异常数据处理工作台列表
     * 
     * @param bizDataAnomaly 异常数据处理工作台
     * @return 异常数据处理工作台集合
     */
    public List<BizDataAnomaly> selectBizDataAnomalyList(BizDataAnomaly bizDataAnomaly);

    /**
     * 新增异常数据处理工作台
     * 
     * @param bizDataAnomaly 异常数据处理工作台
     * @return 结果
     */
    public int insertBizDataAnomaly(BizDataAnomaly bizDataAnomaly);

    /**
     * 修改异常数据处理工作台
     * 
     * @param bizDataAnomaly 异常数据处理工作台
     * @return 结果
     */
    public int updateBizDataAnomaly(BizDataAnomaly bizDataAnomaly);

    /**
     * 批量删除异常数据处理工作台
     * 
     * @param anomalyIds 需要删除的异常数据处理工作台主键集合
     * @return 结果
     */
    public int deleteBizDataAnomalyByAnomalyIds(Long[] anomalyIds);

    /**
     * 删除异常数据处理工作台信息
     * 
     * @param anomalyId 异常数据处理工作台主键
     * @return 结果
     */
    public int deleteBizDataAnomalyByAnomalyId(Long anomalyId);
}
