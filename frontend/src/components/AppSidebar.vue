<template>
  <aside class="sidebar" :class="{ collapsed }" v-loading="loading">
    <div class="sidebar-caption">工作空间</div>
    <el-menu
      class="sidebar-menu"
      :default-active="$route.path"
      :collapse="collapsed"
      background-color="#153f32"
      text-color="#a9c1b6"
      active-text-color="#ffffff"
      unique-opened
      router
    >
      <SidebarItem :item="dashboard" />
      <div class="menu-section-label" v-if="!collapsed && menuItems.length">业务管理</div>
      <SidebarItem v-for="item in menuItems" :key="item.menuId || item.index" :item="item" />
      <div v-if="!loading && !menuItems.length" class="sidebar-empty">暂无可用菜单</div>
    </el-menu>
    <div class="sidebar-footer" v-if="!collapsed">
      <span class="footer-icon"><i class="el-icon-data-analysis"></i></span>
      <div><strong>农业数据中枢</strong><span>连接 · 监测 · 管理</span></div>
    </div>
  </aside>
</template>

<script>
const toRoutePath = (index) => {
  if (!index || /^\d+$/.test(String(index))) return '';
  return String(index).startsWith('/') ? String(index) : `/${index}`;
};

const normalizeIcon = (icon, title) => {
  const source = `${icon || ''} ${title || ''}`.toLowerCase();
  if (/home|dashboard|首页|主页/.test(source)) return 'el-icon-s-home';
  if (/user|用户|账号/.test(source)) return 'el-icon-user';
  if (/role|角色|权限/.test(source)) return 'el-icon-s-check';
  if (/menu|菜单|导航/.test(source)) return 'el-icon-menu';
  if (/device|设备|硬件/.test(source)) return 'el-icon-cpu';
  if (/data|数据|监测/.test(source)) return 'el-icon-data-line';
  return 'el-icon-document';
};

const SidebarItem = {
  name: 'SidebarItem',
  props: { item: { type: Object, required: true } },
  computed: {
    hasChildren() {
      return Array.isArray(this.item.subs) && this.item.subs.length > 0;
    },
    routePath() {
      return toRoutePath(this.item.index);
    }
  },
  render(h) {
    const icon = h('i', { class: normalizeIcon(this.item.icon, this.item.title) });
    if (this.hasChildren) {
      return h('el-submenu', { props: { index: String(this.item.index) } }, [
        h('template', { slot: 'title' }, [icon, h('span', this.item.title)]),
        ...this.item.subs.map((child) => h(SidebarItem, { key: child.menuId || child.index, props: { item: child } }))
      ]);
    }
    if (!this.routePath) return null;
    return h('el-menu-item', { props: { index: this.routePath } }, [icon, h('span', this.item.title)]);
  }
};

export default {
  name: 'AppSidebar',
  components: { SidebarItem },
  data() {
    return {
      dashboard: { menuId: 'dashboard', index: '/dashboard', title: '系统首页', icon: 'el-icon-s-home' },
      isMobile: window.matchMedia('(max-width: 900px)').matches
    };
  },
  mounted() {
    this.viewportQuery = window.matchMedia('(max-width: 900px)');
    this.viewportQuery.addEventListener('change', this.handleViewportChange);
  },
  beforeDestroy() {
    this.viewportQuery?.removeEventListener('change', this.handleViewportChange);
  },
  computed: {
    collapsed() {
      return !this.isMobile && this.$store.state.app.collapsed;
    },
    menuItems() {
      return this.$store.state.menu.items;
    },
    loading() {
      return this.$store.state.menu.loading;
    }
  },
  methods: {
    handleViewportChange(event) {
      this.isMobile = event.matches;
    }
  }
};
</script>

<style scoped>
.sidebar {
  position: absolute;
  z-index: 25;
  top: var(--header-height);
  bottom: 0;
  left: 0;
  display: flex;
  overflow: hidden;
  flex-direction: column;
  background: #153f32;
  transition:
    width 0.28s ease,
    transform 0.28s ease;
}

.sidebar::before {
  position: absolute;
  top: -100px;
  right: -100px;
  width: 240px;
  height: 240px;
  border: 1px solid rgba(217, 249, 157, 0.07);
  border-radius: 50%;
  box-shadow:
    0 0 0 36px rgba(217, 249, 157, 0.025),
    0 0 0 72px rgba(217, 249, 157, 0.018);
  content: '';
  pointer-events: none;
}

.sidebar.collapsed {
  width: 72px;
}

.sidebar.collapsed .sidebar-caption {
  display: none;
}

.sidebar-caption {
  padding: 24px 24px 12px;
  color: #729587;
  font-size: 10px;
  font-weight: 600;
  letter-spacing: 0.14em;
}

.sidebar-menu {
  flex: 1;
  min-height: 0;
  border-right: 0;
  background: transparent !important;
}

.sidebar-menu:not(.el-menu--collapse) {
  width: var(--sidebar-width);
}

.sidebar-menu.el-menu--collapse {
  width: 72px;
}

.menu-section-label {
  margin: 22px 24px 8px;
  color: #729587;
  font-size: 10px;
  letter-spacing: 0.14em;
}

.sidebar-menu >>> .el-menu-item,
.sidebar-menu >>> .el-submenu__title {
  height: 46px;
  margin: 4px 12px;
  border-radius: 9px;
  line-height: 46px;
}

.sidebar-menu >>> .el-menu-item:hover,
.sidebar-menu >>> .el-submenu__title:hover {
  background: rgba(255, 255, 255, 0.06) !important;
}

.sidebar-menu >>> .el-menu-item.is-active {
  color: #d9f99d;
  background: rgba(217, 249, 157, 0.13) !important;
  box-shadow: inset 3px 0 #d9f99d;
}

.sidebar-menu >>> .el-menu-item i,
.sidebar-menu >>> .el-submenu__title i {
  color: inherit;
  font-size: 18px;
}

.sidebar-menu >>> .el-submenu .el-menu-item {
  min-width: 200px;
}

.sidebar-menu >>> .el-menu--inline {
  background: rgba(8, 35, 26, 0.18) !important;
}

.sidebar-empty {
  padding: 24px;
  color: #89a598;
  font-size: 13px;
  text-align: center;
}

.sidebar-footer {
  position: relative;
  display: flex;
  align-items: center;
  gap: 11px;
  margin: 16px;
  padding: 15px;
  border: 1px solid rgba(217, 249, 157, 0.11);
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.045);
}

.footer-icon {
  display: flex;
  width: 34px;
  height: 34px;
  align-items: center;
  justify-content: center;
  border-radius: 9px;
  color: #d9f99d;
  background: rgba(217, 249, 157, 0.1);
  font-size: 17px;
}

.sidebar-footer div {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.sidebar-footer strong {
  color: #d7e8df;
  font-size: 12px;
  font-weight: 500;
}

.sidebar-footer div span {
  color: #789c8d;
  font-size: 10px;
  letter-spacing: 0.08em;
}

@media (max-width: 900px) {
  .sidebar {
    width: 248px;
    transform: translateX(-100%);
  }

  .sidebar-caption {
    padding-top: 20px;
  }
}
</style>
