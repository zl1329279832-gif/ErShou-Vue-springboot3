import router from './router'
import store from './store'
import { Message } from 'element-ui'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'
import { getToken } from '@/utils/auth'
import { isPathMatch } from '@/utils/validate'
import { isRelogin } from '@/utils/request'
import { getRoleHomePath, isBackendPath, isFrontPath, isFrontUser, isOperator, isSuperAdmin } from '@/utils/roleAccess'

NProgress.configure({ showSpinner: false })

const whiteList = ['/login', '/register']

const isWhiteList = (path) => {
  return whiteList.some(pattern => isPathMatch(pattern, path))
}

const isAnonymousRoute = (to) => {
  return to.matched.some(record => record.meta && record.meta.anonymous === true)
}

const getRoleRedirect = (path, roles) => {
  if (isSuperAdmin(roles)) {
    return ''
  }
  if (isOperator(roles) && isFrontPath(path)) {
    return getRoleHomePath(roles)
  }
  if (isFrontUser(roles) && isBackendPath(path)) {
    return getRoleHomePath(roles)
  }
  return ''
}

router.beforeEach((to, from, next) => {
  NProgress.start()
  if (getToken()) {
    to.meta.title && store.dispatch('settings/setTitle', to.meta.title)
    const isLock = store.getters.isLock
    /* has token*/
    if (to.path === '/login') {
      next({ path: getRoleHomePath(store.getters.roles || []) })
      NProgress.done()
    } else if (isWhiteList(to.path)) {
      next()
    } else if (isLock && to.path !== '/lock') {
      next({ path: '/lock' })
      NProgress.done()
    } else if (!isLock && to.path === '/lock') {
      next({ path: '/' })
      NProgress.done()
    } else {
      if (store.getters.roles.length === 0) {
        isRelogin.show = true
        // 判断当前用户是否已拉取完user_info信息
        store.dispatch('GetInfo').then(() => {
          isRelogin.show = false
          store.dispatch('GenerateRoutes').then(accessRoutes => {
            // 根据roles权限生成可访问的路由表
            router.addRoutes(accessRoutes) // 动态添加可访问路由表
            const redirectPath = getRoleRedirect(to.path, store.getters.roles || [])
            next(redirectPath ? { path: redirectPath, replace: true } : { ...to, replace: true }) // hack方法 确保addRoutes已完成
          })
        }).catch(err => {
            store.dispatch('LogOut').then(() => {
              Message.error(err)
              next({ path: '/login' })
            })
          })
      } else {
        const redirectPath = getRoleRedirect(to.path, store.getters.roles || [])
        if (redirectPath) {
          next({ path: redirectPath, replace: true })
          NProgress.done()
        } else {
          next()
        }
      }
    }
  } else {
    // 没有token
    if (isWhiteList(to.path) || isAnonymousRoute(to)) {
      next()
    } else {
      next(`/login?redirect=${encodeURIComponent(to.fullPath)}`)
      NProgress.done()
    }
  }
})

router.afterEach(() => {
  NProgress.done()
})
