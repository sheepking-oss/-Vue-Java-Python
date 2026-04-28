import request from '@/utils/request'

export function getMaterialList(params) {
  return request({
    url: '/material',
    method: 'get',
    params
  })
}

export function getMaterialById(id) {
  return request({
    url: `/material/${id}`,
    method: 'get'
  })
}

export function getMaterialsByPortfolio(portfolioId) {
  return request({
    url: `/material/portfolio/${portfolioId}`,
    method: 'get'
  })
}

export function createMaterial(data) {
  return request({
    url: '/material',
    method: 'post',
    data
  })
}

export function uploadMaterial(file, portfolioId) {
  const formData = new FormData()
  formData.append('file', file)
  if (portfolioId) {
    formData.append('portfolioId', portfolioId)
  }
  return request({
    url: '/material/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export function processMaterial(id) {
  return request({
    url: `/material/${id}/process`,
    method: 'post'
  })
}

export function updateMaterial(id, data) {
  return request({
    url: `/material/${id}`,
    method: 'put',
    data
  })
}

export function deleteMaterial(id) {
  return request({
    url: `/material/${id}`,
    method: 'delete'
  })
}

export function getMaterialStats() {
  return request({
    url: '/material/stats',
    method: 'get'
  })
}
