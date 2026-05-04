import request from '@/utils/request'

// 查询客流数据列表
export function listFlow(query) {
  return request({
    url: '/biz/flow/list',
    method: 'get',
    params: query
  })
}

// 查询客流数据详细
export function getFlow(flowId) {
  return request({
    url: '/biz/flow/' + flowId,
    method: 'get'
  })
}

// 新增客流数据
export function addFlow(data) {
  return request({
    url: '/biz/flow',
    method: 'post',
    data: data
  })
}

// 修改客流数据
export function updateFlow(data) {
  return request({
    url: '/biz/flow',
    method: 'put',
    data: data
  })
}

// 删除客流数据
export function delFlow(flowId) {
  return request({
    url: '/biz/flow/' + flowId,
    method: 'delete'
  })
}
