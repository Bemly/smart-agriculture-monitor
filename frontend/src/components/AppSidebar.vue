<template>
  <aside class="sidebar" v-loading="loading">
    <el-menu
      class="sidebar-menu"
      :default-active="$route.path"
      :collapse="collapsed"
      background-color="#324157"
      text-color="#bfcbd9"
      active-text-color="#20a0ff"
      unique-opened
      router
    >
      <SidebarItem :item="dashboard" />
      <SidebarItem v-for="item in menuItems" :key="item.menuId || item.index" :item="item" />
      <div v-if="!loading && !menuItems.length" class="sidebar-empty">暂无可用菜单</div>
    </el-menu>
  </aside>
</template>

<script>
const toRoutePath = (index) => {
  if (!index || /^\d+$/.test(String(index))) return '';
  return String(index).startsWith('/') ? String(index) : `/${index}`;
};

// 递归渲染服务端菜单树，目录节点和页面节点共用同一套展示逻辑。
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
    if (this.hasChildren) {
      return h('el-submenu', { props: { index: String(this.item.index) } }, [
        h('template', { slot: 'title' }, [
          this.item.icon ? h('i', { class: this.item.icon }) : null,
          h('span', this.item.title)
        ]),
        ...this.item.subs.map((child) => h(SidebarItem, { key: child.menuId || child.index, props: { item: child } }))
      ]);
    }
    if (!this.routePath) return null;
    return h('el-menu-item', { props: { index: this.routePath } }, [
      this.item.icon ? h('i', { class: this.item.icon }) : null,
      h('span', this.item.title)
    ]);
  }
};

export default {
  name: 'AppSidebar',
  components: { SidebarItem },
  data() {
    return { dashboard: { menuId: 'dashboard', index: '/dashboard', title: '首页', icon: 'el-icon-lx-home' } };
  },
  computed: {
    collapsed() {
      return this.$store.state.app.collapsed;
    },
    menuItems() {
      return this.$store.state.menu.items;
    },
    loading() {
      return this.$store.state.menu.loading;
    }
  }
};
</script>

<style scoped>
.sidebar {
  position: absolute;
  left: 0;
  top: 70px;
  bottom: 0;
  overflow-y: auto;
  background: #324157;
}
.sidebar-menu:not(.el-menu--collapse) {
  width: 250px;
}
.sidebar-menu {
  min-height: 100%;
}
.sidebar-empty {
  padding: 20px;
  color: #bfcbd9;
  font-size: 14px;
}
</style>
