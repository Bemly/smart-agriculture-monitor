# 智慧农业监控前端

基于 Vue 2、Vue Router 3、Vuex 3、Element UI 2、Axios、Vue CLI 5 和 Webpack 5。

## 开发与验证

```bash
npm install
npm run serve
npm run lint
npm run test
npm run build
```

`npm run format` 格式化代码，`npm run format:check` 检查格式。

## 环境配置

- `.env`：应用标题与 API 基础地址。
- `.env.development`：开发代理目标。
- `.env.production`：生产环境覆盖项。
- `.env.local` 与 `.env.*.local` 已忽略，可用于本地覆盖。

## 目录说明

- `src/api`：统一请求实例及业务接口。
- `src/router`：路由表与认证、菜单、页面权限守卫。
- `src/store`：认证、权限、菜单、标签和布局状态。
- `src/layouts`：主框架布局。
- `src/views`：业务页面与错误页面。
- `src/components`：布局组件、通用表格和页头。
- `src/directives`：按钮权限与对话框拖拽指令。
- `src/utils`：认证存储与权限树工具。
- `src/assets`：全局样式和静态资源。
- `tests/unit`：权限、请求、标签和路由基础测试。

## 权限约束

前端权限仅控制导航和交互，服务端必须继续验证每个接口权限。菜单权限通过当前用户可见菜单 ID 与完整权限树匹配获得，管理员角色使用通配权限。
