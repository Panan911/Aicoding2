import request from '@/utils/request'

/**
 * 催办相关API
 */

// 催办
export function urgeRequirement(requirementId, content) {
  return request({
    url: `/urge/urge/${requirementId}`,
    method: 'post',
    params: { content }
  })
}

// 查询催办记录
export function getUrgeList(requirementId) {
  return request({
    url: `/urge/list/${requirementId}`,
    method: 'get'
  })
}
