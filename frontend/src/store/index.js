import Vue from 'vue';
import Vuex from 'vuex';
import auth from './modules/auth';
import permission from './modules/permission';
import menu from './modules/menu';
import tags from './modules/tags';
import app from './modules/app';

Vue.use(Vuex);

// 按业务域拆分模块，生产环境关闭严格模式以避免状态同步开销。

export default new Vuex.Store({
  modules: { auth, permission, menu, tags, app },
  strict: process.env.NODE_ENV !== 'production'
});
