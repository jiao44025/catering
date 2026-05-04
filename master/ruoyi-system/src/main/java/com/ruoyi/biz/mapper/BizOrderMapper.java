package com.ruoyi.biz.mapper;

import java.util.List;
import java.util.Map;

import com.ruoyi.biz.domain.BizOrder;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface BizOrderMapper {
    List<BizOrder> selectBizOrderList(BizOrder bizOrder);
    
    BizOrder selectBizOrderByOrderId(Long orderId);
    
    int insertBizOrder(BizOrder bizOrder);
    
    int updateBizOrder(BizOrder bizOrder);
    
    int deleteBizOrderByOrderId(Long orderId);
    
    int deleteBizOrderByOrderIds(Long[] orderIds);
    
    Map<String, Object> selectMainStatData();
    
    List<Map<String, Object>> selectSevenDayRevenue();
    
    List<Map<String, Object>> selectPlatformStat();
    
    public List<Map<String, Object>> selectHotDishStat();
}