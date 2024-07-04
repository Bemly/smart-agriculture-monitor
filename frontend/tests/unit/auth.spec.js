jest.mock('@/api', () => ({ authApi: { login: jest.fn(), logout: jest.fn() }, menuApi: {} }));

import Vue from 'vue';
import Vuex from 'vuex';
import Cookies from 'js-cookie';
import auth from '@/store/modules/auth';
import permission from '@/store/modules/permission';
import menu from '@/store/modules/menu';
import tags from '@/store/modules/tags';
import app from '@/store/modules/app';
import { authApi } from '@/api';
import { setAuthState } from '@/utils/auth';

Vue.use(Vuex);

// 验证退出成功或失败时，本地会话及相关 Vuex 状态都会清空。
describe('认证状态清理', () => {
  let store;
  beforeEach(() => {
    store = new Vuex.Store({ modules: { auth, permission, menu, tags, app }, strict: true });
    setAuthState({ token: 'test-token', id: '1', username: 'tester', roleNames: 'admin' });
    store.commit('auth/setSession', { token: 'test-token', id: '1', username: 'tester', role: 'admin' });
    store.commit('menu/setMenu', { items: [{ menuId: '1' }] });
    store.commit('permission/setPermissions', ['*']);
    store.commit('tags/addTag', { name: 'dashboard', fullPath: '/dashboard', meta: { title: '首页' } });
    store.commit('app/setCollapsed', true);
  });

  it('退出接口失败也清理全部本地登录态', async () => {
    authApi.logout.mockRejectedValueOnce(new Error('network'));
    await expect(store.dispatch('auth/logout')).rejects.toThrow('network');
    expect(Cookies.get('token')).toBeUndefined();
    expect(Cookies.get('username')).toBeUndefined();
    expect(store.getters['auth/isAuthenticated']).toBe(false);
    expect(store.state.permission.permissions).toEqual([]);
    expect(store.state.menu.loaded).toBe(false);
    expect(store.state.tags.tagsList).toEqual([]);
    expect(store.state.app.collapsed).toBe(false);
  });

  it('退出接口成功完成状态重置', async () => {
    authApi.logout.mockResolvedValueOnce({});
    await store.dispatch('auth/logout');
    expect(store.state.auth.token).toBe('');
    expect(store.state.menu.items).toEqual([]);
  });
});
