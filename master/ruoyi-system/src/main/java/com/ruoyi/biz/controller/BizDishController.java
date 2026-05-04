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
import com.ruoyi.biz.domain.BizDish;
import com.ruoyi.biz.service.IBizDishService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 菜品信息Controller
 * 
 * @author 焦美
 * @date 2026-04-18
 */
@RestController
@RequestMapping("/biz/dish")
public class BizDishController extends BaseController
{
    @Autowired
    private IBizDishService bizDishService;

    /**
     * 查询菜品信息列表
     */
    @PreAuthorize("@ss.hasPermi('biz:dish:list')")
    @GetMapping("/list")
    public TableDataInfo list(BizDish bizDish)
    {
        startPage();
        List<BizDish> list = bizDishService.selectBizDishList(bizDish);
        return getDataTable(list);
    }

    /**
     * 导出菜品信息列表
     */
    @PreAuthorize("@ss.hasPermi('biz:dish:export')")
    @Log(title = "菜品信息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, BizDish bizDish)
    {
        List<BizDish> list = bizDishService.selectBizDishList(bizDish);
        ExcelUtil<BizDish> util = new ExcelUtil<BizDish>(BizDish.class);
        util.exportExcel(response, list, "菜品信息数据");
    }

    /**
     * 获取菜品信息详细信息
     */
    @PreAuthorize("@ss.hasPermi('biz:dish:query')")
    @GetMapping(value = "/{dishId}")
    public AjaxResult getInfo(@PathVariable("dishId") Long dishId)
    {
        return success(bizDishService.selectBizDishByDishId(dishId));
    }

    /**
     * 新增菜品信息
     */
    @PreAuthorize("@ss.hasPermi('biz:dish:add')")
    @Log(title = "菜品信息", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody BizDish bizDish)
    {
        return toAjax(bizDishService.insertBizDish(bizDish));
    }

    /**
     * 修改菜品信息
     */
    @PreAuthorize("@ss.hasPermi('biz:dish:edit')")
    @Log(title = "菜品信息", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody BizDish bizDish)
    {
        return toAjax(bizDishService.updateBizDish(bizDish));
    }

    /**
     * 删除菜品信息
     */
    @PreAuthorize("@ss.hasPermi('biz:dish:remove')")
    @Log(title = "菜品信息", businessType = BusinessType.DELETE)
	@DeleteMapping("/{dishIds}")
    public AjaxResult remove(@PathVariable Long[] dishIds)
    {
        return toAjax(bizDishService.deleteBizDishByDishIds(dishIds));
    }
}
