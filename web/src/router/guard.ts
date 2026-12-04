// 引入依赖
import { loadingBar } from '@minehub/ui'
import { isNavigationFailure, NavigationFailureType, type Router } from 'vue-router'

// 注册路由进度条守卫
function setupLoadingGuard(router: Router) {
  router.beforeEach(() => loadingBar.start())
  router.afterEach((_to, _from, failure) => {
    if (isNavigationFailure(failure, NavigationFailureType.cancelled)) return
    loadingBar.finish()
  })
  router.onError(() => loadingBar.error())
}

// 注册页面标题守卫
function setupTitleGuard(router: Router) {
  const appTitle = import.meta.env.VITE_DOCUMENT_TITLE

  // 根据路由标题更新浏览器标题
  function updateTitle(title: unknown) {
    document.title = typeof title === 'string' && title ? `${title} - ${appTitle}` : appTitle
  }

  router.afterEach((to, _from, failure) => {
    if (!failure) updateTitle(to.meta.title)
  })
}

// 组合路由守卫
export function setupGuard(router: Router) {
  setupLoadingGuard(router)
  setupTitleGuard(router)
}
