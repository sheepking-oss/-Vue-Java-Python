import request from '@/utils/request'

export function getPortfolioList(params) {
  return request({
    url: '/portfolio',
    method: 'get',
    params
  })
}

export function getPortfolioById(id) {
  return request({
    url: `/portfolio/${id}`,
    method: 'get'
  })
}

export function getPortfoliosByStudent(studentId) {
  return request({
    url: `/portfolio/student/${studentId}`,
    method: 'get'
  })
}

export function createPortfolio(data) {
  return request({
    url: '/portfolio',
    method: 'post',
    data
  })
}

export function updatePortfolio(id, data) {
  return request({
    url: `/portfolio/${id}`,
    method: 'put',
    data
  })
}

export function submitPortfolio(id, userId) {
  return request({
    url: `/portfolio/${id}/submit`,
    method: 'put',
    params: { userId }
  })
}

export function reviewPortfolio(id, data) {
  return request({
    url: `/portfolio/${id}/review`,
    method: 'put',
    params: data
  })
}

export function archivePortfolio(id) {
  return request({
    url: `/portfolio/${id}/archive`,
    method: 'put'
  })
}

export function deletePortfolio(id) {
  return request({
    url: `/portfolio/${id}`,
    method: 'delete'
  })
}

export function getPortfolioStats() {
  return request({
    url: '/portfolio/stats',
    method: 'get'
  })
}
