package com.ruoyi.biz.service;

/**
 * 数据清洗服务接口
 * 负责扫描业务数据，识别并标记异常，生成待处理的异常记录
 * * @author 焦美
 */
public interface IBizDataCleanService
{
    /**
     * 执行订单数据的异常清洗检测
     */
    public void startOrderDataClean();
    
    /**
     * 执行客流数据的异常清洗检测
     */
    public void startCustomerFlowDataClean();
}