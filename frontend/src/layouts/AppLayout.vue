<template>
  <div class="wrapper">
    <AppHeader />
    <AppSidebar />
    <div class="content-box" :class="{ 'content-collapse': collapsed }">
      <AppTags />
      <main class="content">
        <transition name="move" mode="out-in">
          <keep-alive :include="cachedViews">
            <router-view />
          </keep-alive>
        </transition>
        <el-backtop target=".content" />
      </main>
    </div>
  </div>
</template>

<script>
// 主布局只组合导航、标签和内容区，状态全部来自 Vuex。
import AppHeader from '@/components/AppHeader.vue';
import AppSidebar from '@/components/AppSidebar.vue';
import AppTags from '@/components/AppTags.vue';

export default {
  name: 'AppLayout',
  components: { AppHeader, AppSidebar, AppTags },
  computed: {
    collapsed() {
      return this.$store.state.app.collapsed;
    },
    cachedViews() {
      return this.$store.state.tags.tagsList.map((tag) => tag.name).filter(Boolean);
    }
  }
};
</script>
