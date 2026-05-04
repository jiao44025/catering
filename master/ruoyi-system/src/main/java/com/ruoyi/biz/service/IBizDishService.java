package com.ruoyi.biz.service;

import java.util.List;
import com.ruoyi.biz.domain.BizDish;

/**
 * 菜品信息Service接口
 * 
 * @author 焦美
 * @date 2026-04-18
 */
public interface IBizDishService 
{
    /**
     * 查询菜品信息
     * 
     * @param dishId 菜品信息主键
     * @return 菜品信息
     */
    public BizDish selectBizDishByDishId(Long dishId);

    /**
     * 查询菜品信息列表
     * 
     * @param bizDish 菜品信息
     * @return 菜品信息集合
     */
    public List<BizDish> selectBizDishList(BizDish bizDish);

    /**
     * 新增菜品信息
     * 
     * @param bizDish 菜品信息
     * @return 结果
     */
    public int insertBizDish(BizDish bizDish);

    /**
     * 修改菜品信息
     * 
     * @param bizDish 菜品信息
     * @return 结果
     */
    public int updateBizDish(BizDish bizDish);

    /**
     * 批量删除菜品信息
     * 
     * @param dishIds 需要删除的菜品信息主键集合
     * @return 结果
     */
    public int deleteBizDishByDishIds(Long[] dishIds);

    /**
     * 删除菜品信息信息
     * 
     * @param dishId 菜品信息主键
     * @return 结果
     */
    public int deleteBizDishByDishId(Long dishId);
}
