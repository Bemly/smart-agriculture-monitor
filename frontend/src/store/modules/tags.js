// 标签是会话级导航状态，统一去重、限量并支持关闭当前页。
const MAX_TAGS = 8;

const state = () => ({ tagsList: [] });

const mutations = {
  addTag(state, route) {
    if (!route.meta?.title || route.meta?.hideInTags) {
      return;
    }
    const exists = state.tagsList.some((tag) => tag.path === route.fullPath);
    if (exists) {
      return;
    }
    if (state.tagsList.length >= MAX_TAGS) {
      state.tagsList.shift();
    }
    state.tagsList.push({
      title: route.meta.title,
      path: route.fullPath,
      name: route.name || ''
    });
  },
  closeTag(state, path) {
    state.tagsList = state.tagsList.filter((tag) => tag.path !== path);
  },
  closeOther(state, path) {
    state.tagsList = state.tagsList.filter((tag) => tag.path === path);
  },
  closeAll(state) {
    state.tagsList = [];
  },
  reset(state) {
    state.tagsList = [];
  }
};

const actions = {
  addTag({ commit }, route) {
    commit('addTag', route);
  },
  closeTag({ commit, state }, path) {
    commit('closeTag', path);
    return state.tagsList;
  },
  closeOther({ commit }, path) {
    commit('closeOther', path);
  },
  closeAll({ commit }) {
    commit('closeAll');
  },
  closeCurrent({ state, dispatch }, path) {
    const index = state.tagsList.findIndex((tag) => tag.path === path);
    const current = state.tagsList[index];
    const nextTag = state.tagsList[index + 1] || state.tagsList[index - 1];
    if (current) {
      dispatch('tags/closeTag', current.path, { root: true });
    }
    return nextTag;
  },
  reset({ commit }) {
    commit('reset');
  }
};

export default { namespaced: true, state, mutations, actions };
