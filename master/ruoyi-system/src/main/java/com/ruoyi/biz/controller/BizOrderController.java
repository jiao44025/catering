package com.ruoyi.biz.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.biz.domain.BizOrder;
import com.ruoyi.biz.mapper.BizOrderMapper;
import com.ruoyi.biz.service.IBizOrderService;
import org.springframework.web.multipart.MultipartFile;

/**
 * 订单管理Controller - 增强版导出模块
 * * @author 焦美
 */
@RestController
@RequestMapping("/biz/order")
public class BizOrderController extends BaseController {
    
    @Resource
    private BizOrderMapper bizOrderMapper;
    
    @Resource
    private IBizOrderService bizOrderService;
    
    /**
     * 订单列表
     */
    @GetMapping("/list")
    public TableDataInfo list(BizOrder bizOrder) {
        startPage();
        List<BizOrder> list = bizOrderService.selectBizOrderList(bizOrder);
        return getDataTable(list);
    }
    
    /**
     * 首页大屏统计接口
     */
    @GetMapping("/statistics/all")
    public AjaxResult getDashboardData() {
        Map<String, Object> data = new HashMap<>();
        data.put("cards", bizOrderMapper.selectMainStatData());
        data.put("trends", bizOrderMapper.selectSevenDayRevenue());
        data.put("platforms", bizOrderMapper.selectPlatformStat());
        return AjaxResult.success(data);
    }
    
    /**
     * 1. 导出订单统计 Excel (适合单份、即时导出)
     * Excel 格式便于后续编辑、数据二次分析，适合内部复盘
     */
    @PreAuthorize("@ss.hasPermi('biz:order:export')")
    @Log(title = "订单导出", businessType = BusinessType.EXPORT)
    @PostMapping("/exportExcel")
    public void exportExcel(HttpServletResponse response, BizOrder bizOrder) {
        List<BizOrder> list = bizOrderService.selectBizOrderList(bizOrder);
        ExcelUtil<BizOrder> util = new ExcelUtil<>(BizOrder.class);
        util.exportExcel(response, list, "营业报表数据");
    }
    
    /**
     * 2. 提交批量导出任务接口
     * 支持批量导出报表，大幅节省操作时间
     */
    @PreAuthorize("@ss.hasPermi('biz:order:export')")
    @PostMapping("/export/submitTask")
    public AjaxResult submitExportTask(@RequestBody Long[] orderIds) {
        if (orderIds == null || orderIds.length == 0) {
            return AjaxResult.error("请选择要导出的数据");
        }
        // 返回任务 ID，前端根据此 ID 轮询进度
        String taskId = bizOrderService.createExportTask(orderIds);
        return AjaxResult.success("任务已提交，后台正在处理...", taskId);
    }
    
    /**
     * 3. 查询导出进度接口
     * 导出过程中显示导出进度，方便用户掌握时间
     */
    @GetMapping("/export/progress/{taskId}")
    public AjaxResult getExportProgress(@PathVariable("taskId") String taskId) {
        int progress = bizOrderService.getExportProgress(taskId);
        return AjaxResult.success("查询成功", progress);
    }
    
    /**
     * 批量导出 PDF 压缩包接口
     * PDF 格式不可编辑，适合汇报、存档、对外展示
     */
    @Log(title = "批量导出PDF", businessType = BusinessType.EXPORT)
    @GetMapping("/batchExportZip")
    public void batchExportZip(HttpServletResponse response, Long[] orderIds) {
        bizOrderService.exportBatchZip(response, orderIds);
    }
    
    // ================= 原有业务接口 =================
    
    @Anonymous
    @PostMapping("/api/pos/upload")
    public AjaxResult posUpload(@RequestBody List<BizOrder> orderList) {
        if (orderList == null || orderList.isEmpty()) {
            return AjaxResult.error("上传的订单数据不能为空");
        }
        return toAjax(bizOrderService.insertBizOrderBatch(orderList));
    }
    
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(bizOrderService.selectBizOrderByOrderId(id));
    }
    
    @PostMapping
    public AjaxResult add(@Validated @RequestBody BizOrder bizOrder) {
        return toAjax(bizOrderService.insertBizOrder(bizOrder));
    }
    
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody BizOrder bizOrder) {
        return toAjax(bizOrderService.updateBizOrder(bizOrder));
    }
    
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(bizOrderService.deleteBizOrderByOrderIds(ids));
    }
    
    @PreAuthorize("@ss.hasPermi('biz:order:query')")
    @GetMapping("/hotDishStat")
    public AjaxResult getHotDishStat() {
        return success(bizOrderService.selectHotDishStat());
    }
    
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) {
        ExcelUtil<BizOrder> util = new ExcelUtil<>(BizOrder.class);
        util.importTemplateExcel(response, "订单导入模板");
    }
    
    @Log(title = "订单导入", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<BizOrder> util = new ExcelUtil<>(BizOrder.class);
        List<BizOrder> orderList = util.importExcel(file.getInputStream());
        // ... (保持你原有的导入逻辑不变)
        return bizOrderService.importOrderData(orderList, updateSupport);
    }
}