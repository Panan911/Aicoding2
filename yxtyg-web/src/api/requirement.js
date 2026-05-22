import request from '@/utils/request'

/**
 * 需求信息相关API
 */

// 分页查询需求列表
export function getRequirementList(params) {
  return request({
    url: '/requirement/list',
    method: 'get',
    params
  })
}

// 获取需求详情
export function getRequirementDetail(id) {
  return request({
    url: `/requirement/detail/${id}`,
    method: 'get'
  })
}

// 新增需求
export function addRequirement(data) {
  return request({
    url: '/requirement/add',
    method: 'post',
    data
  })
}

// 更新需求
export function updateRequirement(data) {
  return request({
    url: '/requirement/update',
    method: 'put',
    data
  })
}

// 删除需求
export function deleteRequirement(id) {
  return request({
    url: `/requirement/${id}`,
    method: 'delete'
  })
}

// 批量删除需求
export function batchDeleteRequirements(ids) {
  return request({
    url: '/requirement/batchDelete',
    method: 'post',
    data: ids
  })
}

// 填写最终核定工作量
export function fillFinalWorkload(id, finalWorkload) {
  return request({
    url: `/requirement/fillWorkload/${id}`,
    method: 'put',
    params: { finalWorkload }
  })
}

// 提交审核
export function submitReview(id) {
  return request({
    url: `/requirement/submitReview/${id}`,
    method: 'put'
  })
}

// 核定
export function approveRequirement(id) {
  return request({
    url: `/requirement/approve/${id}`,
    method: 'put'
  })
}
