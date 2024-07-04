<template>
  <div class="tags" v-if="tagsList.length">
    <ul>
      <li v-for="item in tagsList" :key="item.path" class="tags-li" :class="{ active: item.path === $route.fullPath }">
        <router-link :to="item.path" class="tags-li-title">{{ item.title }}</router-link>
        <span class="tags-li-icon" @click="closeTag(item)"><i class="el-icon-close"></i></span>
      </li>
    </ul>
    <div class="tags-close-box">
      <el-dropdown @command="handleTags">
        <el-button size="mini" type="primary">标签选项<i class="el-icon-arrow-down el-icon--right"></i></el-button>
        <el-dropdown-menu slot="dropdown">
          <el-dropdown-item command="other">关闭其他</el-dropdown-item>
          <el-dropdown-item command="all">关闭所有</el-dropdown-item>
        </el-dropdown-menu>
      </el-dropdown>
    </div>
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
    // 关闭当前标签后选择相邻标签，空列表回退到首页。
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
  position: relative;
  height: 30px;
  overflow: hidden;
  background: #fff;
  padding-right: 120px;
  box-shadow: 0 5px 10px #ddd;
}
.tags ul {
  box-sizing: border-box;
  width: 100%;
  height: 100%;
}
.tags-li {
  float: left;
  margin: 3px 5px 2px 3px;
  border-radius: 3px;
  border: 1px solid #e9eaec;
  background: #fff;
  padding: 0 5px 0 12px;
  height: 23px;
  line-height: 23px;
  font-size: 12px;
  cursor: pointer;
}
.tags-li-title {
  float: left;
  max-width: 80px;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
  margin-right: 5px;
  color: #666;
}
.tags-li.active {
  border-color: #409eff;
  background: #409eff;
}
.tags-li.active .tags-li-title {
  color: #fff;
}
.tags-close-box {
  position: absolute;
  right: 0;
  top: 0;
  width: 110px;
  height: 30px;
  text-align: right;
  background: #fff;
  z-index: 10;
}
.permission-disabled {
  opacity: 0.5;
  cursor: not-allowed !important;
}
</style>
