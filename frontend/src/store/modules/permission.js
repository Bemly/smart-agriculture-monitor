import { hasPermission } from '../../utils/permission';

// 权限值独立于菜单展示，供路由守卫与按钮指令共同读取。

const state = () => ({ permissions: [] });

const mutations = {
  setPermissions(state, permissions) {
    state.permissions = permissions;
  },
  reset(state) {
    state.permissions = [];
  }
};

const actions = {
  setPermissions({ commit }, permissions) {
    commit('setPermissions', permissions);
  },
  reset({ commit }) {
    commit('reset');
  }
};

const getters = {
  hasPermission: (state) => (required) => hasPermission(state.permissions, required)
};

export default { namespaced: true, state, mutations, actions, getters };
