import request from '@/utils/request'

export function login(data) {
  return request({
    url: '/auth/login',
    method: 'post',
    data
  })
}

export function register(data) {
  return request({
    url: '/auth/register',
    method: 'post',
    data
  })
}

export function getUserInfo() {
  return request({
    url: '/auth/me',
    method: 'get'
  })
}

export function logout() {
  return request({
    url: '/auth/logout',
    method: 'post'
  })
}

export function getUserList(params) {
  return request({
    url: '/portfolio',
    method: 'get',
    params
  })
}

export function getUserById(id) {
  return request({
    url: `/portfolio/${id}`,
    method: 'get'
  })
}

export function createUser(data) {
  return request({
    url: '/auth/register',
    method: 'post',
    data
  })
}

export function updateUser(id, data) {
  return request({
    url: `/portfolio/${id}`,
    method: 'put',
    data
  })
}

export function deleteUser(id) {
  return request({
    url: `/portfolio/${id}`,
    method: 'delete'
  })
}
