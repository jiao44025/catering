package com.ruoyi.biz.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.biz.mapper.BizDishMapper;
import com.ruoyi.biz.domain.BizDish;
import com.ruoyi.biz.service.IBizDishService;

/**
 * 菜品信息Service业务层处理
 * 
 * @author 焦美
 * @date 2026-04-18
 */
@Service
public class BizDishServiceImpl implements IBizDishService 
{
    @Autowired
    private BizDishMapper bizDishMapper;

    /**
     * 查询菜品信息
     * 
     * @param dishId 菜品信息主键
     * @return 菜品信息
     */
    @Override
    public BizDish selectBizDishByDishId(Long dishId)
    {
        return bizDishMapper.selectBizDishByDishId(dishId);
    }

    /**
     * 查询菜品信息列表
     * 
     * @param bizDish 菜品信息
     * @return 菜品信息
     */
    @Override
    public List<BizDish> selectBizDishList(BizDish bizDish)
    {
        return bizDishMapper.selectBizDishList(bizDish);
    }

    /**
     * 新增菜品信息
     * 
     * @param bizDish 菜品信息
     * @return 结果
     */
    @Override
    public int insertBizDish(BizDish bizDish)
    {
        bizDish.setCreateTime(DateUtils.getNowDate());
        return bizDishMapper.insertBizDish(bizDish);
    }

    /**
     * 修改菜品信息
     * 
     * @param bizDish 菜品信息
     * @return 结果
     */
    @Override
    public int updateBizDish(BizDish bizDish)
    {
        return bizDishMapper.updateBizDish(bizDish);
    }

    /**
     * 批量删除菜品信息
     * 
     * @param dishIds 需要删除的菜品信息主键
     * @return 结果
     */
    @Override
    public int deleteBizDishByDishIds(Long[] dishIds)
    {
        return bizDishMapper.deleteBizDishByDishIds(dishIds);
    }

    /**
     * 删除菜品信息信息
     * 
     * @param dishId 菜品信息主键
     * @return 结果
     */
    @Override
    public int deleteBizDishByDishId(Long dishId)
    {
        return bizDishMapper.deleteBizDishByDishId(dishId);
    }
}
