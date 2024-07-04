import { setRequestHandlers } from '../api/request';

const PUBLIC_PATHS = ['/login', '/403', '/404'];

export function createRouterGuard({ store, message }) {
  return async (to, from, next) => {
    document.title = `${to.meta.title || '页面不存在'} | ${process.env.VUE_APP_TITLE || '智慧农业监控'}`;
    const authenticated = store.getters['auth/isAuthenticated'];

    if (to.path === '/login') {
      next(authenticated ? '/dashboard' : undefined);
      return;
    }

    if (!authenticated && !PUBLIC_PATHS.includes(to.path)) {
      next({ path: '/login', query: { redirect: to.fullPath } });
      return;
    }

    if (authenticated && !PUBLIC_PATHS.includes(to.path) && !store.state.menu.loaded) {
      try {
        await store.dispatch('menu/fetchMenus');
      } catch (error) {
        message.error(error.message || '初始化用户菜单失败');
        next(false);
        return;
      }
    }

    if (to.meta.permission && !store.getters['permission/hasPermission'](to.meta.permission)) {
      next('/403');
      return;
    }

    next();
  };
}

export function attachRequestHandlers({ store, router, message }) {
  setRequestHandlers({
    onUnauthorized: () => {
      store.dispatch('auth/forceLogout');
      if (router.currentRoute.path !== '/login') {
        router.replace({
          path: '/login',
          query: { redirect: router.currentRoute.fullPath }
        });
      }
    },
    onForbidden: () => {
      if (router.currentRoute.path !== '/403') {
        message.warning('当前操作超出账号权限范围');
      }
    }
  });
}
