import Vue from 'vue';
import Vuex from 'vuex';
import tags from '@/store/modules/tags';

Vue.use(Vuex);

const route = (name, path) => ({ name, fullPath: path, meta: { title: name } });

// 验证标签去重、数量上限和关闭后的导航回退。
describe('标签状态', () => {
  let store;
  beforeEach(() => {
    store = new Vuex.Store({ modules: { tags }, strict: true });
  });

  it('添加去重标签并限制最大数量', () => {
    store.dispatch('tags/addTag', route('首页', '/dashboard'));
    store.dispatch('tags/addTag', route('首页', '/dashboard'));
    expect(store.state.tags.tagsList).toHaveLength(1);
    for (let index = 0; index < 10; index += 1) {
      store.dispatch('tags/addTag', route(`页面${index}`, `/page-${index}`));
    }
    expect(store.state.tags.tagsList).toHaveLength(8);
  });

  it('关闭当前标签时返回可跳转的相邻标签', async () => {
    store.dispatch('tags/addTag', route('首页', '/dashboard'));
    store.dispatch('tags/addTag', route('用户', '/userManager'));
    const next = await store.dispatch('tags/closeCurrent', '/dashboard');
    expect(next.path).toBe('/userManager');
    expect(store.state.tags.tagsList.map((tag) => tag.path)).toEqual(['/userManager']);
  });
});
