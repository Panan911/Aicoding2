import Vue from 'vue'
import VueRouter from 'vue-router'

Vue.use(VueRouter)

const routes = [
  {
    path: '/',
    redirect: '/requirement'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/requirement',
    name: 'Requirement',
    component: () => import('../views/Requirement.vue'),
    meta: { title: '需求管理', requireAuth: true }
  },
  {
    path: '/user-management',
    name: 'UserManagement',
    component: () => import('../views/UserManagement.vue'),
    meta: { title: '用户管理', requireAuth: true, roles: ['SYSTEM_ADMIN'] }
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('../views/Dashboard.vue'),
    meta: { title: '月度看板', requireAuth: true }
  },
  {
    path: '/review',
    name: 'Review',
    component: () => import('../views/Review.vue'),
    meta: { title: '评审统计', requireAuth: true }
  },
  {
    path: '/training',
    name: 'Training',
    component: () => import('../views/Training.vue'),
    meta: { title: '转培上报', requireAuth: true }
  },
  {
    path: '/experimenter',
    name: 'Experimenter',
    component: () => import('../views/Experimenter.vue'),
    meta: { title: '体验官管理', requireAuth: true }
  },
  {
    path: '/workorder',
    name: 'WorkOrder',
    component: () => import('../views/WorkOrder.vue'),
    meta: { title: '需求提单', requireAuth: true }
  },
  {
    path: '/model-config',
    name: 'ModelConfig',
    component: () => import('../views/ModelConfig.vue'),
    meta: { title: '大模型设置', requireAuth: true }
  },
  {
    path: '/embedding-config',
    name: 'EmbeddingConfig',
    component: () => import('../views/EmbeddingConfig.vue'),
    meta: { title: '向量化模型配置', requireAuth: true }
  },
  {
    path: '/agent-config',
    name: 'AgentConfig',
    component: () => import('../views/AgentConfig.vue'),
    meta: { title: '智能体参数', requireAuth: true }
  },
  {
    path: '/smart-recommend',
    name: 'SmartRecommend',
    component: () => import('../views/SmartRecommend.vue'),
    meta: { title: '智能推荐', requireAuth: true }
  },
  {
    path: '/vector-search',
    name: 'VectorSearch',
    component: () => import('../views/VectorSearch.vue'),
    meta: { title: '向量搜索', requireAuth: true }
  }
]

const router = new VueRouter({
  routes
})

router.beforeEach((to, from, next) => {
  if (to.meta.title) {
    document.title = to.meta.title + ' - 一线体验官专项数据分析系统'
  }

  // 路由守卫：检查登录状态
  const userInfoStr = localStorage.getItem('user_info')

  if (to.meta.requireAuth) {
    if (!userInfoStr) {
      // 未登录，跳转到登录页
      next({ path: '/login', query: { redirect: to.fullPath } })
      return
    }

    // 检查角色权限
    if (to.meta.roles) {
      try {
        const userInfo = JSON.parse(userInfoStr)
        if (!to.meta.roles.includes(userInfo.role)) {
          // 没有权限，跳转到需求管理
          next({ path: '/requirement' })
          return
        }
      } catch (e) {
        next({ path: '/login' })
        return
      }
    }
  } else {
    // 已登录用户访问登录页，跳转到需求管理
    if (to.path === '/login' && userInfoStr) {
      next({ path: '/requirement' })
      return
    }
  }

  next()
})

export default router
