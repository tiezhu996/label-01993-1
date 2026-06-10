import request from './request'

export function getUsers(params) {
  return request({ url: '/admin/users', method: 'get', params })
}

export function updateUserStatus(id, status) {
  return request({ url: '/admin/users/' + id + '/status', method: 'put', data: { status } })
}

export function getUsageLogs(params) {
  return request({ url: '/admin/logs', method: 'get', params })
}

export function getDashboard() {
  return request({ url: '/admin/dashboard', method: 'get' })
}
