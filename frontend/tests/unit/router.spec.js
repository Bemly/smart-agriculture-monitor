import router from '@/router';
import { createRouterGuard } from '@/router/guard';

const createContext = ({ token = '', permissions = [] } = {}) => {
  const store = {
    state: { menu: { loaded: true } },
    getters: {
      'auth/isAuthenticated': Boolean(token),
      'permission/hasPermission': (required) => permissions.includes(required)
    },
    dispatch: jest.fn()
  };
  return { store, router: {}, message: { error: jest.fn() } };
};

// 基础回归覆盖 404 循环、登录重定向与页面权限守卫。
describe('路由与守卫', () => {
  it('显式提供 404，通配符直接渲染错误页而不是循环重定向', () => {
    const routes = router.options.routes;
    expect(routes.some((route) => route.path === '/404')).toBe(true);
    const wildcard = routes.find((route) => route.path === '*');
    expect(wildcard.component).toBeDefined();
    expect(wildcard.redirect).toBeUndefined();
  });

  it('未登录访问受保护页面时携带来源地址', async () => {
    const context = createContext();
    const next = jest.fn();
    await createRouterGuard(context)(
      { path: '/userManager', fullPath: '/userManager', meta: { title: '用户管理' } },
      {},
      next
    );
    expect(next).toHaveBeenCalledWith({ path: '/login', query: { redirect: '/userManager' } });
  });

  it('已登录但缺少页面权限时跳转 403', async () => {
    const context = createContext({ token: 'present', permissions: [] });
    const next = jest.fn();
    await createRouterGuard(context)(
      { path: '/userManager', fullPath: '/userManager', meta: { title: '用户管理', permission: 'user:select' } },
      {},
      next
    );
    expect(next).toHaveBeenCalledWith('/403');
  });
});
