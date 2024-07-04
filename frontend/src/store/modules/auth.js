import { authApi } from '../../api';
import { clearAuthState, getAuthState, normalizeList, setAuthState } from '../../utils/auth';

const initialState = getAuthState();

const state = () => ({
  token: initialState.token,
  id: initialState.id,
  username: initialState.username,
  roleNames: normalizeList(initialState.roleNames)
});

const mutations = {
  setSession(state, session) {
    state.token = session.token || '';
    state.id = session.id || '';
    state.username = session.username || '';
    state.roleNames = normalizeList(session.role || session.roleNames);
  },
  reset(state) {
    state.token = '';
    state.id = '';
    state.username = '';
    state.roleNames = [];
  }
};

const actions = {
  async login({ commit, dispatch }, credentials) {
    const session = await authApi.login(credentials);
    commit('setSession', session);
    setAuthState(session);
    // 登录后主动预热菜单；失败时由路由守卫再次恢复，不阻断已建立的会话。
    await dispatch('menu/fetchMenus', null, { root: true }).catch(() => {});
    return session;
  },

  async logout({ commit, dispatch }) {
    try {
      await authApi.logout();
    } finally {
      // 无论服务端退出是否成功，本地登录态都必须完整清理。
      commit('reset');
      clearAuthState();
      dispatch('permission/reset', null, { root: true });
      dispatch('menu/reset', null, { root: true });
      dispatch('tags/reset', null, { root: true });
      dispatch('app/reset', null, { root: true });
    }
  },

  forceLogout({ commit, dispatch }) {
    commit('reset');
    clearAuthState();
    dispatch('permission/reset', null, { root: true });
    dispatch('menu/reset', null, { root: true });
    dispatch('tags/reset', null, { root: true });
    dispatch('app/reset', null, { root: true });
  }
};

const getters = {
  isAuthenticated: (state) => Boolean(state.token),
  username: (state) => state.username,
  isAdmin: (state) => state.roleNames.some((role) => String(role).toLowerCase() === 'admin'),
  roleLabel: (state) =>
    state.roleNames.some((role) => String(role).toLowerCase() === 'admin') ? '超级管理员' : '普通用户'
};

export default { namespaced: true, state, mutations, actions, getters };
