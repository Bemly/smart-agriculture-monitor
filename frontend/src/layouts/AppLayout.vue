<template>
  <div class="app-shell" :class="{ 'mobile-sidebar-open': mobileOpen }">
    <AppHeader @toggle-menu="toggleMobileMenu" />
    <AppSidebar />
    <button v-if="mobileOpen" class="sidebar-backdrop" aria-label="关闭导航" @click="mobileOpen = false"></button>
    <div class="content-box" :class="{ 'content-collapse': collapsed }">
      <AppTags />
      <main class="content">
        <transition name="move" mode="out-in">
          <keep-alive :include="cachedViews">
            <router-view />
          </keep-alive>
        </transition>
        <el-backtop target=".content" :right="28" :bottom="28" />
      </main>
    </div>
  </div>
</template>

<script>
import AppHeader from '@/components/AppHeader.vue';
import AppSidebar from '@/components/AppSidebar.vue';
import AppTags from '@/components/AppTags.vue';

export default {
  name: 'AppLayout',
  components: { AppHeader, AppSidebar, AppTags },
  data() {
    return { mobileOpen: false };
  },
  computed: {
    collapsed() {
      return this.$store.state.app.collapsed;
    },
    cachedViews() {
      return this.$store.state.tags.tagsList.map((tag) => tag.name).filter(Boolean);
    }
  },
  watch: {
    $route() {
      this.mobileOpen = false;
    }
  },
  methods: {
    toggleMobileMenu() {
      if (window.innerWidth <= 900) {
        this.mobileOpen = !this.mobileOpen;
      } else {
        this.$store.dispatch('app/toggleCollapsed');
      }
    }
  }
};
</script>

<style scoped>
.app-shell {
  width: 100%;
  height: 100%;
}

.sidebar-backdrop {
  display: none;
}
</style>
