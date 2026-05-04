import request from '@/utils/request'

// 查询异常数据处理工作台列表
export function listAnomaly(query) {
  return request({
    url: '/biz/anomaly/list',
    method: 'get',
    params: query
  })
}

// 查询异常数据处理工作台详细
export function getAnomaly(anomalyId) {
  return request({
    url: '/biz/anomaly/' + anomalyId,
    method: 'get'
  })
}

// 新增异常数据处理工作台
export function addAnomaly(data) {
  return request({
    url: '/biz/anomaly',
    method: 'post',
    data: data
  })
}

// 修改异常数据处理工作台
export function updateAnomaly(data) {
  return request({
    url: '/biz/anomaly',
    method: 'put',
    data: data
  })
}

// 删除异常数据处理工作台
export function delAnomaly(anomalyId) {
  return request({
    url: '/biz/anomaly/' + anomalyId,
    method: 'delete'
  })
}
