import Vue from 'vue';
import App from './App.vue';
import router from './router';
import store from './store';
import {
  Backtop,
  Breadcrumb,
  BreadcrumbItem,
  Button,
  Card,
  Checkbox,
  CheckboxGroup,
  Col,
  Dialog,
  Dropdown,
  DropdownItem,
  DropdownMenu,
  Form,
  FormItem,
  Image,
  Input,
  Loading,
  Menu,
  MenuItem,
  MessageBox,
  Message,
  Option,
  Pagination,
  Radio,
  Row,
  Select,
  Statistic,
  Submenu,
  Table,
  TableColumn,
  Tag,
  Tooltip,
  Tree,
  Upload
} from 'element-ui';
import { attachRequestHandlers, createRouterGuard } from './router/guard';
import './directives';
import './assets/css/icon.css';

Vue.prototype.$ELEMENT = { size: 'small' };
Vue.prototype.$message = Message;
Vue.prototype.$confirm = MessageBox.confirm;
Vue.prototype.$alert = MessageBox.alert;

// 仅注册页面实际使用的组件，避免整包引入 Element UI。
[
  Backtop,
  Breadcrumb,
  BreadcrumbItem,
  Button,
  Card,
  Checkbox,
  CheckboxGroup,
  Col,
  Dialog,
  Dropdown,
  DropdownItem,
  DropdownMenu,
  Form,
  FormItem,
  Image,
  Input,
  Menu,
  MenuItem,
  Option,
  Pagination,
  Radio,
  Row,
  Select,
  Statistic,
  Submenu,
  Table,
  TableColumn,
  Tag,
  Tooltip,
  Tree,
  Upload
].forEach((component) => Vue.component(component.name, component));
Vue.use(Loading.directive);
Vue.config.productionTip = false;

// 将认证失败和权限不足交给统一入口处理，避免页面各自维护跳转逻辑。
attachRequestHandlers({ store, router, message: Message });
router.beforeEach(createRouterGuard({ store, router, message: Message }));

new Vue({
  router,
  store,
  render: (h) => h(App)
}).$mount('#app');
