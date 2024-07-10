<template>
  <div class="tags" v-if="tagsList.length">
    <div class="tags-scroll">
      <router-link
        v-for="item in tagsList"
        :key="item.path"
        :to="item.path"
        class="tag-item"
        :class="{ active: item.path === $route.fullPath }"
      >
        <span class="tag-dot"></span>
        <span class="tag-title">{{ item.title }}</span>
        <span class="tag-close" @click.prevent.stop="closeTag(item)"><i class="el-icon-close"></i></span>
      </router-link>
    </div>
    <el-dropdown class="tags-actions" @command="handleTags">
      <button class="tags-more" aria-label="标签选项"><i class="el-icon-more"></i></button>
      <el-dropdown-menu slot="dropdown">
        <el-dropdown-item command="other" icon="el-icon-close">关闭其他</el-dropdown-item>
        <el-dropdown-item command="all" icon="el-icon-delete">关闭所有</el-dropdown-item>
      </el-dropdown-menu>
    </el-dropdown>
  </div>
</template>

<script>
export default {
  name: 'AppTags',
  computed: {
    tagsList() {
      return this.$store.state.tags.tagsList;
    }
  },
  watch: {
    '$route.fullPath': {
      immediate: true,
      handler() {
        if (!this.$route.meta.hideInTags) {
          this.$store.dispatch('tags/addTag', this.$route);
        }
      }
    }
  },
  methods: {
    closeTag(item) {
      this.$store.dispatch('tags/closeTag', item.path);
      if (item.path === this.$route.fullPath) {
        const remaining = this.$store.state.tags.tagsList;
        this.$router.push(remaining.length ? remaining[remaining.length - 1].path : '/dashboard');
      }
    },
    handleTags(command) {
      if (command === 'other') {
        this.$store.dispatch('tags/closeOther', this.$route.fullPath);
      } else {
        this.$store.dispatch('tags/closeAll');
        this.$router.push('/dashboard');
      }
    }
  }
};
</script>

<style scoped>
.tags {
  display: flex;
  height: 46px;
  align-items: center;
  gap: 8px;
  padding: 0 26px 0 28px;
  border-bottom: 1px solid var(--color-border);
  background: #fff;
}

.tags-scroll {
  display: flex;
  min-width: 0;
  flex: 1;
  gap: 8px;
  overflow-x: auto;
  scrollbar-width: none;
}

.tags-scroll::-webkit-scrollbar {
  display: none;
}

.tag-item {
  display: inline-flex;
  height: 28px;
  flex: 0 0 auto;
  align-items: center;
  gap: 7px;
  padding: 0 9px 0 11px;
  border: 1px solid transparent;
  border-radius: 7px;
  color: #819087;
  background: #f5f7f6;
  font-size: 12px;
  transition: 0.18s ease;
}

.tag-item:hover {
  border-color: #d6e6dd;
  color: var(--color-primary);
}

.tag-item.active {
  border-color: #d4e8dc;
  color: var(--color-primary);
  background: #edf6f0;
  font-weight: 500;
}

.tag-dot {
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: currentColor;
  opacity: 0.55;
}

.tag-close {
  display: inline-flex;
  width: 16px;
  height: 16px;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
}

.tag-close:hover {
  background: rgba(22, 99, 77, 0.1);
}

.tag-close i {
  font-size: 11px;
}

.tags-actions {
  flex: 0 0 auto;
}

.tags-more {
  display: flex;
  width: 28px;
  height: 28px;
  align-items: center;
  justify-content: center;
  border: 0;
  border-radius: 6px;
  color: #7b8c84;
  background: transparent;
  cursor: pointer;
}

.tags-more:hover {
  color: var(--color-primary);
  background: var(--color-primary-soft);
}

@media (max-width: 900px) {
  .tags {
    height: 42px;
    padding: 0 14px;
  }
}
</style>
