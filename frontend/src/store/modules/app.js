// 布局折叠状态集中管理，退出登录时随会话重置。
const state = () => ({ collapsed: false });

const mutations = {
  setCollapsed(state, value) {
    state.collapsed = value;
  },
  reset(state) {
    state.collapsed = false;
  }
};

const actions = {
  toggleCollapsed({ state, commit }) {
    commit('setCollapsed', !state.collapsed);
  },
  reset({ commit }) {
    commit('reset');
  }
};

export default { namespaced: true, state, mutations, actions };
