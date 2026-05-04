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
import com.ruoyi.biz.domain.BizCustomerFlow;
import com.ruoyi.biz.service.IBizCustomerFlowService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 客流数据Controller
 * 
 * @author 焦美
 * @date 2026-04-18
 */
@RestController
@RequestMapping("/biz/flow")
public class BizCustomerFlowController extends BaseController
{
    @Autowired
    private IBizCustomerFlowService bizCustomerFlowService;

    /**
     * 查询客流数据列表
     */
    @PreAuthorize("@ss.hasPermi('biz:flow:list')")
    @GetMapping("/list")
    public TableDataInfo list(BizCustomerFlow bizCustomerFlow)
    {
        startPage();
        List<BizCustomerFlow> list = bizCustomerFlowService.selectBizCustomerFlowList(bizCustomerFlow);
        return getDataTable(list);
    }

    /**
     * 导出客流数据列表
     */
    @PreAuthorize("@ss.hasPermi('biz:flow:export')")
    @Log(title = "客流数据", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, BizCustomerFlow bizCustomerFlow)
    {
        List<BizCustomerFlow> list = bizCustomerFlowService.selectBizCustomerFlowList(bizCustomerFlow);
        ExcelUtil<BizCustomerFlow> util = new ExcelUtil<BizCustomerFlow>(BizCustomerFlow.class);
        util.exportExcel(response, list, "客流数据数据");
    }

    /**
     * 获取客流数据详细信息
     */
    @PreAuthorize("@ss.hasPermi('biz:flow:query')")
    @GetMapping(value = "/{flowId}")
    public AjaxResult getInfo(@PathVariable("flowId") Long flowId)
    {
        return success(bizCustomerFlowService.selectBizCustomerFlowByFlowId(flowId));
    }

    /**
     * 新增客流数据
     */
    @PreAuthorize("@ss.hasPermi('biz:flow:add')")
    @Log(title = "客流数据", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody BizCustomerFlow bizCustomerFlow)
    {
        return toAjax(bizCustomerFlowService.insertBizCustomerFlow(bizCustomerFlow));
    }

    /**
     * 修改客流数据
     */
    @PreAuthorize("@ss.hasPermi('biz:flow:edit')")
    @Log(title = "客流数据", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody BizCustomerFlow bizCustomerFlow)
    {
        return toAjax(bizCustomerFlowService.updateBizCustomerFlow(bizCustomerFlow));
    }

    /**
     * 删除客流数据
     */
    @PreAuthorize("@ss.hasPermi('biz:flow:remove')")
    @Log(title = "客流数据", businessType = BusinessType.DELETE)
	@DeleteMapping("/{flowIds}")
    public AjaxResult remove(@PathVariable Long[] flowIds)
    {
        return toAjax(bizCustomerFlowService.deleteBizCustomerFlowByFlowIds(flowIds));
    }
}
