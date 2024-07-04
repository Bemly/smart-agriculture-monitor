<template>
  <div class="login-wrap">
    <section class="login-panel">
      <h1 class="login-title">{{ appTitle }}</h1>
      <el-form ref="form" :model="form" :rules="rules" label-width="0" @submit.native.prevent="submitForm">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" autocomplete="username">
            <el-button slot="prepend" icon="el-icon-lx-people"></el-button>
          </el-input>
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            autocomplete="current-password"
            @keyup.enter.native="submitForm"
          >
            <el-button slot="prepend" icon="el-icon-lx-lock"></el-button>
          </el-input>
        </el-form-item>
        <el-button class="login-button" type="primary" :loading="loading" @click="submitForm">登录</el-button>
      </el-form>
    </section>
  </div>
</template>

<script>
export default {
  name: 'Login',
  data() {
    return {
      loading: false,
      form: { username: '', password: '', type: 0 },
      rules: {
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
      }
    };
  },
  computed: {
    appTitle() {
      return process.env.VUE_APP_TITLE || '智慧农业监控';
    }
  },
  methods: {
    // 登录成功后仅接受站内重定向地址，避免开放跳转。
    async submitForm() {
      if (this.loading) return;
      const valid = await this.$refs.form.validate().catch(() => false);
      if (!valid) return;
      this.loading = true;
      try {
        await this.$store.dispatch('auth/login', this.form);
        const redirect = this.$route.query.redirect;
        this.$router.replace(
          typeof redirect === 'string' && redirect.startsWith('/') && redirect !== '/login' ? redirect : '/dashboard'
        );
      } catch (error) {
        this.$message.error(error.message || '登录失败');
      } finally {
        this.loading = false;
      }
    }
  }
};
</script>

<style scoped>
.login-wrap {
  position: relative;
  width: 100%;
  height: 100%;
  background: #324157 url('@/assets/img/login-bg.jpg') center / cover no-repeat;
}
.login-panel {
  position: absolute;
  left: 50%;
  top: 50%;
  width: 360px;
  padding: 30px;
  transform: translate(-50%, -50%);
  border-radius: 6px;
  background: rgba(255, 255, 255, 0.92);
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.18);
}
.login-title {
  margin-bottom: 26px;
  text-align: center;
  font-size: 22px;
  color: #303133;
}
.login-button {
  width: 100%;
}
</style>
