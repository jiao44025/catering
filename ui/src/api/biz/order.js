import request from '@/utils/request'

// 查询营业订单列表
export function listOrder(query) {
  return request({
    url: '/biz/order/list',
    method: 'get',
    params: query
  })
}

// 查询营业订单详细
export function getOrder(orderId) {
  return request({
    url: '/biz/order/' + orderId,
    method: 'get'
  })
}

// 新增营业订单
export function addOrder(data) {
  return request({
    url: '/biz/order',
    method: 'post',
    data: data
  })
}

// 修改营业订单
export function updateOrder(data) {
  return request({
    url: '/biz/order',
    method: 'put',
    data: data
  })
}

// 删除营业订单
export function delOrder(orderId) {
  return request({
    url: '/biz/order/' + orderId,
    method: 'delete'
  })
}

export function getAllStatData() {
  return request({
    url: '/biz/statistics/allData',
    method: 'get'
  })
}

// 查询热销菜品排行榜统计数据
export function getHotDishStat() {
  return request({
    url: '/biz/order/hotDishStat',
    method: 'get'
  })
}
