import { menuApi } from '../../api';
import { collectMenuIds, collectPermissions, filterMenuTree } from '../../utils/permission';

const state = () => ({
  items: [],
  loaded: false,
  loading: false
});

const mutations = {
  setMenu(state, payload) {
    state.items = payload.items;
    state.loaded = true;
    state.loading = false;
  },
  setLoading(state, loading) {
    state.loading = loading;
  },
  reset(state) {
    state.items = [];
    state.loaded = false;
    state.loading = false;
  }
};

const actions = {
  async fetchMenus({ state, commit, dispatch, rootGetters }) {
    if (state.loaded) {
      return state.items;
    }
    commit('setLoading', true);
    try {
      const { menuList = [] } = await menuApi.findMenusByToken();
      const allowedIds = collectMenuIds(menuList);
      let permissions = [];

      if (rootGetters['auth/isAdmin']) {
        permissions = ['*'];
      } else if (allowedIds.length) {
        // 服务端导航 DTO 不含权限值，使用完整菜单树按授权节点 ID 过滤后提取。
        const { menuList: fullTree = [] } = await menuApi.listMenuTableTree();
        permissions = collectPermissions(filterMenuTree(fullTree, allowedIds));
      }

      commit('setMenu', { items: menuList });
      dispatch('permission/setPermissions', permissions, { root: true });
      return menuList;
    } catch (error) {
      commit('setLoading', false);
      throw error;
    }
  },
  async refresh({ commit, dispatch }) {
    commit('reset');
    return dispatch('menu/fetchMenus', null, { root: true });
  },
  reset({ commit }) {
    commit('reset');
  }
};

export default { namespaced: true, state, mutations, actions, getters: {} };
