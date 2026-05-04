import request from '@/utils/request'

// 获取首页大屏所有统计数据
export function getDashboardData() {
  return request({
    url: '/biz/order/statistics/all',
    method: 'get'
  })
}
