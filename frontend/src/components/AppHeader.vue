<template>
  <header class="header">
    <div class="collapse-btn" @click="toggleCollapsed">
      <i :class="collapsed ? 'el-icon-s-unfold' : 'el-icon-s-fold'"></i>
    </div>
    <div class="logo">{{ appTitle }}</div>
    <div class="header-right">
      <div class="header-user-con">
        <el-tooltip :content="fullscreen ? '取消全屏' : '全屏'" placement="bottom">
          <div class="btn-fullscreen" @click="handleFullScreen"><i class="el-icon-rank"></i></div>
        </el-tooltip>
        <div class="user-avatar"><img :src="avatar" alt="用户头像" /></div>
        <el-dropdown trigger="click" @command="handleCommand">
          <span class="el-dropdown-link">{{ username }}<i class="el-icon-caret-bottom"></i></span>
          <el-dropdown-menu slot="dropdown">
            <el-dropdown-item command="logout" :disabled="loggingOut">退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </el-dropdown>
      </div>
    </div>
  </header>
</template>

<script>
import avatar from '@/assets/img/img.jpg';

export default {
  name: 'AppHeader',
  data() {
    return { avatar, fullscreen: false, loggingOut: false };
  },
  computed: {
    appTitle() {
      return process.env.VUE_APP_TITLE || '智慧农业监控';
    },
    collapsed() {
      return this.$store.state.app.collapsed;
    },
    username() {
      return this.$store.getters['auth/username'] || '未登录';
    }
  },
  methods: {
    // 退出动作由 Vuex 保证本地状态清理，界面只负责反馈与跳转。
    async handleCommand(command) {
      if (command !== 'logout' || this.loggingOut) return;
      this.loggingOut = true;
      try {
        await this.$store.dispatch('auth/logout');
        this.$router.replace('/login');
      } catch (error) {
        this.$message.error(error.message || '退出登录失败');
      } finally {
        this.loggingOut = false;
      }
    },
    handleFullScreen() {
      const element = document.documentElement;
      if (this.fullscreen) {
        document.exitFullscreen?.();
      } else {
        element.requestFullscreen?.();
      }
      this.fullscreen = !this.fullscreen;
    },
    toggleCollapsed() {
      this.$store.dispatch('app/toggleCollapsed');
    }
  }
};
</script>

<style scoped>
.header {
  position: relative;
  box-sizing: border-box;
  width: 100%;
  height: 70px;
  font-size: 22px;
  color: #fff;
}
.collapse-btn,
.header .logo {
  float: left;
  line-height: 70px;
}
.collapse-btn {
  padding: 0 21px;
  cursor: pointer;
}
.header .logo {
  width: 250px;
}
.header-right {
  float: right;
  padding-right: 36px;
}
.header-user-con {
  display: flex;
  height: 70px;
  align-items: center;
}
.btn-fullscreen {
  margin-right: 16px;
  font-size: 24px;
  cursor: pointer;
  transform: rotate(45deg);
}
.user-avatar {
  margin-left: 16px;
}
.user-avatar img {
  display: block;
  width: 40px;
  height: 40px;
  border-radius: 50%;
}
.el-dropdown-link {
  margin-left: 10px;
  color: #fff;
  cursor: pointer;
}
</style>
