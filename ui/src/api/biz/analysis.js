import request from '@/utils/request'

// 1. 获取菜品销量排行 (热销/滞销)
export function getDishRanking(query) {
  return request({
    url: '/biz/analysis/dish/ranking',
    method: 'get',
    params: query
  })
}

// 2. 获取客流高峰时段分布
export function getFlowPeak(query) {
  return request({
    url: '/biz/analysis/flow/peak',
    method: 'get',
    params: query
  })
}

// 3. 获取营收与客流趋势关联分析
export function getRevenueTrend(query) {
  return request({
    url: '/biz/analysis/revenue/trend',
    method: 'get',
    params: query
  })
}
