<template>
  <div>
    <el-row :gutter="20">
      <el-col :span="10">
        <el-card shadow="hover" class="profile-card">
          <div class="profile">
            <img :src="avatar" class="avatar" alt="用户头像" />
            <div>
              <h2>{{ username }}</h2>
              <p>{{ roleLabel }}</p>
            </div>
          </div>
          <div class="profile-meta">当前会话已认证，可通过右上角菜单安全退出。</div>
        </el-card>
      </el-col>
      <el-col :span="14">
        <el-card shadow="hover" class="welcome-card">
          <h2>欢迎使用智慧农业监控平台</h2>
          <p>左侧菜单已按当前账号权限加载，页面访问和按钮操作均受权限控制。</p>
          <el-statistic title="可用导航菜单" :value="menuCount" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import avatar from '@/assets/img/img.jpg';

// 首页只展示真实会话信息，不再保留演示图表与静态待办。

export default {
  name: 'Dashboard',
  data() {
    return { avatar };
  },
  computed: {
    username() {
      return this.$store.getters['auth/username'];
    },
    roleLabel() {
      return this.$store.getters['auth/roleLabel'];
    },
    menuCount() {
      return this.$store.state.menu.items.length;
    }
  }
};
</script>

<style scoped>
.profile-card,
.welcome-card {
  min-height: 220px;
}
.profile {
  display: flex;
  align-items: center;
  gap: 24px;
}
.avatar {
  width: 96px;
  height: 96px;
  border-radius: 50%;
}
.profile h2,
.welcome-card h2 {
  margin-bottom: 12px;
  color: #303133;
}
.profile p,
.welcome-card p,
.profile-meta {
  color: #909399;
  line-height: 1.8;
}
.profile-meta {
  margin-top: 28px;
  padding-top: 18px;
  border-top: 1px solid #ebeef5;
}
</style>
