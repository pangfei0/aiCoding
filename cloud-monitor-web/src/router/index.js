import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { noAuth: true }
  },
  {
    path: '/',
    component: () => import('@/views/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '工作台' }
      },
      {
        path: 'resource/pool',
        name: 'ResourcePool',
        component: () => import('@/views/resource/pool/index.vue'),
        meta: { title: '资源池管理' }
      },
      {
        path: 'resource/server',
        name: 'ResourceServer',
        component: () => import('@/views/resource/server/index.vue'),
        meta: { title: '服务器管理' }
      },
      {
        path: 'operation/compute',
        name: 'OperationCompute',
        component: () => import('@/views/operation/compute/index.vue'),
        meta: { title: '计算资源运营' }
      },
      {
        path: 'operation/storage',
        name: 'OperationStorage',
        component: () => import('@/views/operation/storage/index.vue'),
        meta: { title: '存储资源运营' }
      },
      {
        path: 'operation/instance',
        name: 'OperationInstance',
        component: () => import('@/views/operation/instance/index.vue'),
        meta: { title: '云电脑实例运营' }
      },
      {
        path: 'monitor/dashboard',
        name: 'MonitorDashboard',
        component: () => import('@/views/monitor/dashboard/index.vue'),
        meta: { title: '监控大屏' }
      },
      {
        path: 'monitor/alert-rule',
        name: 'MonitorAlertRule',
        component: () => import('@/views/monitor/alert-rule/index.vue'),
        meta: { title: '告警规则' }
      },
      {
        path: 'monitor/alert-record',
        name: 'MonitorAlertRecord',
        component: () => import('@/views/monitor/alert-record/index.vue'),
        meta: { title: '告警记录' }
      },
      {
        path: 'system/user',
        name: 'SystemUser',
        component: () => import('@/views/system/user/index.vue'),
        meta: { title: '用户管理' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (!token && !to.meta.noAuth) {
    next('/login')
  } else if (token && to.path === '/login') {
    next('/')
  } else {
    next()
  }
})

export default router
