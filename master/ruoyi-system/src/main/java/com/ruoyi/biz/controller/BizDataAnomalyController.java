package com.ruoyi.biz.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.biz.domain.BizDataAnomaly;
import com.ruoyi.biz.service.IBizDataAnomalyService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 异常数据处理工作台Controller
 * 
 * @author 焦美
 * @date 2026-04-18
 */
@RestController
@RequestMapping("/biz/anomaly")
public class BizDataAnomalyController extends BaseController
{
    @Autowired
    private IBizDataAnomalyService bizDataAnomalyService;

    /**
     * 查询异常数据处理工作台列表
     */
    @PreAuthorize("@ss.hasPermi('biz:anomaly:list')")
    @GetMapping("/list")
    public TableDataInfo list(BizDataAnomaly bizDataAnomaly)
    {
        startPage();
        List<BizDataAnomaly> list = bizDataAnomalyService.selectBizDataAnomalyList(bizDataAnomaly);
        return getDataTable(list);
    }

    /**
     * 导出异常数据处理工作台列表
     */
    @PreAuthorize("@ss.hasPermi('biz:anomaly:export')")
    @Log(title = "异常数据处理工作台", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, BizDataAnomaly bizDataAnomaly)
    {
        List<BizDataAnomaly> list = bizDataAnomalyService.selectBizDataAnomalyList(bizDataAnomaly);
        ExcelUtil<BizDataAnomaly> util = new ExcelUtil<BizDataAnomaly>(BizDataAnomaly.class);
        util.exportExcel(response, list, "异常数据处理工作台数据");
    }

    /**
     * 获取异常数据处理工作台详细信息
     */
    @PreAuthorize("@ss.hasPermi('biz:anomaly:query')")
    @GetMapping(value = "/{anomalyId}")
    public AjaxResult getInfo(@PathVariable("anomalyId") Long anomalyId)
    {
        return success(bizDataAnomalyService.selectBizDataAnomalyByAnomalyId(anomalyId));
    }

    /**
     * 新增异常数据处理工作台
     */
    @PreAuthorize("@ss.hasPermi('biz:anomaly:add')")
    @Log(title = "异常数据处理工作台", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody BizDataAnomaly bizDataAnomaly)
    {
        return toAjax(bizDataAnomalyService.insertBizDataAnomaly(bizDataAnomaly));
    }

    /**
     * 修改异常数据处理工作台
     */
    @PreAuthorize("@ss.hasPermi('biz:anomaly:edit')")
    @Log(title = "异常数据处理工作台", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody BizDataAnomaly bizDataAnomaly)
    {
        return toAjax(bizDataAnomalyService.updateBizDataAnomaly(bizDataAnomaly));
    }

    /**
     * 删除异常数据处理工作台
     */
    @PreAuthorize("@ss.hasPermi('biz:anomaly:remove')")
    @Log(title = "异常数据处理工作台", businessType = BusinessType.DELETE)
	@DeleteMapping("/{anomalyIds}")
    public AjaxResult remove(@PathVariable Long[] anomalyIds)
    {
        return toAjax(bizDataAnomalyService.deleteBizDataAnomalyByAnomalyIds(anomalyIds));
    }
}
