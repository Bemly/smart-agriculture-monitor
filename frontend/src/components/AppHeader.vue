<template>
  <header class="header">
    <div class="header-left">
      <button class="icon-button menu-toggle" :aria-label="collapsed ? '展开导航' : '收起导航'" @click="toggleMenu">
        <i :class="collapsed ? 'el-icon-s-unfold' : 'el-icon-s-fold'"></i>
      </button>
      <router-link to="/dashboard" class="brand">
        <BrandMark :size="38" />
        <div class="brand-copy">
          <strong>{{ appTitle }}</strong>
          <span>SMART AGRICULTURE</span>
        </div>
      </router-link>
    </div>
    <div class="header-right">
      <div class="workspace-indicator"><span class="status-dot"></span>监控工作台</div>
      <el-tooltip :content="fullscreen ? '取消全屏' : '全屏'" placement="bottom">
        <button class="icon-button fullscreen-button" aria-label="切换全屏" @click="handleFullScreen">
          <i class="el-icon-full-screen"></i>
        </button>
      </el-tooltip>
      <span class="header-divider"></span>
      <el-dropdown trigger="click" @command="handleCommand">
        <div class="user-trigger">
          <img :src="avatar" alt="用户头像" />
          <div class="user-copy">
            <strong>{{ username }}</strong>
            <span>{{ roleLabel }}</span>
          </div>
          <i class="el-icon-caret-bottom"></i>
        </div>
        <el-dropdown-menu slot="dropdown">
          <el-dropdown-item command="logout" icon="el-icon-switch-button" :disabled="loggingOut">
            {{ loggingOut ? '正在退出…' : '退出登录' }}
          </el-dropdown-item>
        </el-dropdown-menu>
      </el-dropdown>
    </div>
  </header>
</template>

<script>
import avatar from '@/assets/images/default-avatar.svg';
import BrandMark from '@/components/BrandMark.vue';

export default {
  name: 'AppHeader',
  components: { BrandMark },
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
    },
    roleLabel() {
      return this.$store.getters['auth/roleLabel'];
    }
  },
  methods: {
    toggleMenu() {
      this.$emit('toggle-menu');
    },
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
      if (this.fullscreen) {
        document.exitFullscreen?.();
      } else {
        document.documentElement.requestFullscreen?.();
      }
      this.fullscreen = !this.fullscreen;
    }
  }
};
</script>

<style scoped>
.header {
  position: relative;
  z-index: 30;
  display: flex;
  width: 100%;
  height: var(--header-height);
  align-items: center;
  justify-content: space-between;
  padding: 0 28px 0 18px;
  border-bottom: 1px solid var(--color-border);
  background: rgba(255, 255, 255, 0.96);
}

.header-left,
.header-right,
.brand,
.user-trigger {
  display: flex;
  align-items: center;
}

.header-left {
  gap: 18px;
}

.icon-button {
  display: inline-flex;
  width: 38px;
  height: 38px;
  align-items: center;
  justify-content: center;
  border: 0;
  border-radius: 9px;
  color: #5f746b;
  background: transparent;
  cursor: pointer;
  transition: 0.2s ease;
}

.icon-button:hover {
  color: var(--color-primary);
  background: var(--color-primary-soft);
}

.menu-toggle i {
  font-size: 21px;
}

.brand {
  gap: 11px;
}

.brand-copy {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.brand-copy strong {
  color: #173d30;
  font-size: 16px;
  font-weight: 700;
  letter-spacing: 0.04em;
}

.brand-copy span {
  color: #8a9c94;
  font-size: 8px;
  font-weight: 600;
  letter-spacing: 0.17em;
}

.header-right {
  gap: 12px;
}

.workspace-indicator {
  display: flex;
  align-items: center;
  gap: 7px;
  margin-right: 10px;
  color: #778a81;
  font-size: 12px;
}

.status-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #76a847;
  box-shadow: 0 0 0 4px #edf5e4;
}

.fullscreen-button i {
  font-size: 18px;
}

.header-divider {
  width: 1px;
  height: 28px;
  margin: 0 4px;
  background: var(--color-border);
}

.user-trigger {
  gap: 10px;
  padding: 4px 0 4px 4px;
  cursor: pointer;
}

.user-trigger img {
  width: 38px;
  height: 38px;
  border: 2px solid #fff;
  border-radius: 50%;
  box-shadow: 0 0 0 1px var(--color-border);
}

.user-copy {
  display: flex;
  min-width: 74px;
  flex-direction: column;
  gap: 2px;
}

.user-copy strong {
  max-width: 112px;
  overflow: hidden;
  color: #2c473b;
  font-size: 13px;
  font-weight: 600;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.user-copy span {
  color: #91a098;
  font-size: 10px;
}

.user-trigger > i {
  color: #91a098;
  font-size: 12px;
}

@media (max-width: 900px) {
  .header {
    padding: 0 14px;
  }

  .header-left {
    gap: 8px;
  }

  .brand-copy span,
  .workspace-indicator,
  .fullscreen-button,
  .header-divider,
  .user-copy {
    display: none;
  }

  .brand-copy strong {
    max-width: 160px;
    overflow: hidden;
    font-size: 14px;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
}
</style>
