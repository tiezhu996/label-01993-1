import axios from 'axios'
import { Message } from 'element-ui'

const service = axios.create({
  baseURL: process.env.VUE_APP_API_BASE || '/api',
  timeout: 30000
})

service.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 200) {
      Message({ message: res.message || '请求失败', type: 'error', duration: 3000 })
      return Promise.reject(new Error(res.message || '请求错误'))
    }
    return res
  },
  error => {
    const msg = error.response && error.response.data
      ? error.response.data.message || '网络异常'
      : '网络异常'
    Message({ message: msg, type: 'error', duration: 3000 })
    return Promise.reject(error)
  }
)

export default service
