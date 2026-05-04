package com.ruoyi.biz.task;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.system.domain.SysOperLog;
import com.ruoyi.system.service.ISysOperLogService;
import com.ruoyi.common.core.domain.AjaxResult;

/**
 * 系统日志自动备份与清理任务
 * 满足系统维护模块的审计需求，防止数据库体积过大
 * * @author 焦美
 */
@Component("logBackupTask")
public class LogBackupTask
{
    private static final Logger log = LoggerFactory.getLogger(LogBackupTask.class);
    
    @Autowired
    private ISysOperLogService operLogService;
    
    /**
     * 自动备份日志并清理数据库
     */
    public void autoBackupAndClean()
    {
        log.info("============== 开始执行系统操作日志自动备份 ==============");
        try {
            // 1. 查询当前系统中的所有操作日志
            SysOperLog query = new SysOperLog();
            List<SysOperLog> list = operLogService.selectOperLogList(query);
            
            if (list != null && !list.isEmpty()) {
                // 2. 利用若依原生工具，将日志数据写入到本地 Excel 文件中
                ExcelUtil<SysOperLog> util = new ExcelUtil<SysOperLog>(SysOperLog.class);
                // 该方法会在服务器本地（默认 C盘或服务器的 /home/ruoyi/uploadPath/download）生成 Excel 备份文件
                AjaxResult result = util.exportExcel(list, "系统操作日志历史备份");
                
                log.info("日志已成功备份到服务器硬盘：{}", result.get("msg"));
                
                // 3. 备份安全落地后，清空数据库历史日志表，释放数据库空间
                operLogService.cleanOperLog();
                log.info("============== 数据库历史日志已清空，系统性能已优化 ==============");
            } else {
                log.info("当前无日志需要备份");
            }
        } catch (Exception e) {
            log.error("日志备份任务执行异常: ", e);
        }
    }
}