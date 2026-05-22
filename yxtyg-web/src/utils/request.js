import axios from 'axios'
import { Message, Notification } from 'element-ui'

// 创建axios实例
const service = axios.create({
  baseURL: '/api',
  timeout: 60000,
  headers: {
    'Content-Type': 'application/json;charset=utf-8'
  }
})

// 请求拦截器
service.interceptors.request.use(
  config => {
    // 自动添加用户信息头
    try {
      const userInfoStr = localStorage.getItem('user_info')
      if (userInfoStr) {
        const userInfo = JSON.parse(userInfoStr)
        if (userInfo.id) {
          config.headers['X-User-Id'] = userInfo.id
        }
        if (userInfo.role) {
          config.headers['X-User-Role'] = userInfo.role
        }
        if (userInfo.realName) {
          // 中文需要编码，否则 XMLHttpRequest 报错
          config.headers['X-User-Name'] = encodeURIComponent(userInfo.realName)
        }
      }
    } catch (e) {
      console.error('读取用户信息失败', e)
    }
    return config
  },
  error => {
    console.error('请求错误：', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 200) {
      // 业务错误（非200），使用顶部通知框提示，3秒后消失
      Notification({
        title: '提示',
        message: res.message || '请求失败',
        type: 'warning',
        duration: 3000
      })
      // 返回数据，让调用方自行处理
      return res
    }
    return res
  },
  error => {
    console.error('响应错误：', error)
    // 系统错误（网络错误、服务器500等），使用消息框提示
    Message.error(error.message || '网络错误')
    return Promise.reject(error)
  }
)

export default service
