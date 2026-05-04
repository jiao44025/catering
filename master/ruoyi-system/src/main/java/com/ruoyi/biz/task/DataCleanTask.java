package com.ruoyi.biz.task;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.ruoyi.biz.service.IBizDataCleanService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 数据自动清洗定时任务
 * 在若依定时任务页面添加执行目标：dataCleanTask.autoCleanAll()
 * * @author 焦美
 */
@Component("dataCleanTask")
public class DataCleanTask
{
    private static final Logger log = LoggerFactory.getLogger(DataCleanTask.class);
    
    @Autowired
    private IBizDataCleanService bizDataCleanService;
    
    /**
     * 自动执行全量业务数据清洗
     */
    public void autoCleanAll()
    {
        log.info("============== 数据清洗定时任务开始 ==============");
        
        try {
            // 1. 清洗营业订单
            bizDataCleanService.startOrderDataClean();
            log.info("订单数据清洗完成");
            
            // 2. 清洗客流明细
            bizDataCleanService.startCustomerFlowDataClean();
            log.info("客流数据清洗完成");
            
        } catch (Exception e) {
            log.error("数据清洗任务执行异常: ", e);
        }
        
        log.info("============== 数据清洗定时任务结束 ==============");
    }
}