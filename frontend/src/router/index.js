import Vue from 'vue';
import VueRouter from 'vue-router';

Vue.use(VueRouter);

const routes = [
  {
    path: '/',
    component: () => import('@/layouts/AppLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '系统首页' }
      },
      {
        path: 'digitalTwin',
        name: 'digitalTwin',
        component: () => import('@/views/DigitalTwin.vue'),
        meta: { title: '数字孪生', permission: 'twin:select' }
      },
      {
        path: 'userManager',
        name: 'userManager',
        component: () => import('@/views/User.vue'),
        meta: { title: '用户管理', permission: 'user:select' }
      },
      {
        path: 'addUser',
        name: 'addUser',
        component: () => import('@/views/UserAdd.vue'),
        meta: { title: '添加用户', permission: 'user:add', hideInTags: true }
      },
      {
        path: 'roleManager',
        name: 'roleManager',
        component: () => import('@/views/Role.vue'),
        meta: { title: '角色管理', permission: 'role:select' }
      },
      {
        path: 'roleAdd',
        name: 'roleAdd',
        component: () => import('@/views/RoleAdd.vue'),
        meta: { title: '添加角色', permission: 'role:add', hideInTags: true }
      },
      {
        path: 'menuManager',
        name: 'menuManager',
        component: () => import('@/views/Menu.vue'),
        meta: { title: '菜单管理', permission: 'menu:select' }
      },
      {
        path: 'menuAdd',
        name: 'menuAdd',
        component: () => import('@/views/MenuAdd.vue'),
        meta: { title: '菜单添加', permission: 'menu:add', hideInTags: true }
      },
      {
        path: 'menuEdit',
        name: 'menuEdit',
        component: () => import('@/views/MenuEdit.vue'),
        meta: { title: '菜单编辑', permission: 'menu:update', hideInTags: true }
      },
      {
        path: 'tenantAudit',
        alias: 'tenantAuduit',
        name: 'tenantAudit',
        component: () => import('@/views/Tenant.vue'),
        meta: { title: '租户审核', permission: 'tenant:audit' }
      },
      {
        path: 'tenantList',
        alias: 'tennantList',
        name: 'tenantList',
        component: () => import('@/views/Tenant.vue'),
        meta: { title: '租户列表', permission: 'tenant:select' }
      }
    ]
  },
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录', hideInTags: true }
  },
  {
    path: '/403',
    name: 'forbidden',
    component: () => import('@/views/Forbidden.vue'),
    meta: { title: '无权限', hideInTags: true }
  },
  {
    path: '/404',
    name: 'notFound',
    component: () => import('@/views/NotFound.vue'),
    meta: { title: '页面不存在', hideInTags: true }
  },
  {
    // 显式错误页避免通配符重定向到不存在的 /404 路由形成循环。
    path: '*',
    name: 'catchAll',
    component: () => import('@/views/NotFound.vue'),
    meta: { title: '页面不存在', hideInTags: true }
  }
];

export default new VueRouter({
  mode: 'hash',
  routes,
  scrollBehavior: () => ({ x: 0, y: 0 })
});
