<template>
  <main class="login-page">
    <section class="login-visual">
      <img class="login-backdrop" src="@/assets/images/greenhouse-hero.webp" alt="现代智能温室" />
      <div class="visual-shade"></div>
      <router-link to="/login" class="visual-brand">
        <BrandMark :size="46" light />
        <div>
          <strong>{{ appTitle }}</strong><span>SMART AGRICULTURE</span>
        </div>
      </router-link>
      <div class="visual-copy">
        <span class="visual-kicker"><i></i>让农业更智慧</span>
        <h1>让每一株生长，<br />都有数据可循。</h1>
        <p>连接温室现场，汇聚监测数据，以数字化方式守护农业生产。</p>
      </div>
      <div class="visual-features">
        <div><i class="el-icon-data-line"></i><span>环境监测</span></div>
        <div><i class="el-icon-connection"></i><span>设备互联</span></div>
        <div><i class="el-icon-s-check"></i><span>权限管理</span></div>
      </div>
      <span class="visual-caption">CULTIVATING A CONNECTED FUTURE</span>
    </section>

    <section class="login-content">
      <div class="login-card">
        <div class="login-heading">
          <span class="login-label">WELCOME BACK</span>
          <h2>欢迎回来</h2>
          <p>登录您的账号，进入智慧农业监控工作台</p>
        </div>
        <el-form
          ref="form"
          :model="form"
          :rules="rules"
          label-width="0"
          class="login-form"
          @submit.native.prevent="submitForm"
        >
          <el-form-item prop="username">
            <label class="field-label" for="login-username">用户名</label>
            <el-input
              id="login-username"
              v-model="form.username"
              placeholder="请输入用户名"
              autocomplete="username"
              prefix-icon="el-icon-user"
            ></el-input>
          </el-form-item>
          <el-form-item prop="password">
            <label class="field-label" for="login-password">密码</label>
            <el-input
              id="login-password"
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              autocomplete="current-password"
              prefix-icon="el-icon-lock"
              show-password
              @keyup.enter.native="submitForm"
            ></el-input>
          </el-form-item>
          <div class="form-meta">
            <span><i class="el-icon-lock"></i>安全认证</span><span>请使用授权账号登录</span>
          </div>
          <el-button class="login-button" type="primary" :loading="loading" @click="submitForm">
            {{ loading ? '正在登录…' : '登录工作台' }}
            <i v-if="!loading" class="el-icon-right"></i>
          </el-button>
        </el-form>
        <div class="login-footer">智慧农业监控平台 <span>·</span> 用心连接田间与数据</div>
      </div>
    </section>
  </main>
</template>

<script>
import BrandMark from '@/components/BrandMark.vue';

export default {
  name: 'Login',
  components: { BrandMark },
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
.login-page {
  display: grid;
  width: 100%;
  min-height: 100%;
  grid-template-columns: minmax(0, 1.35fr) minmax(420px, 0.85fr);
  background: #f8faf8;
}

.login-visual {
  position: relative;
  min-height: 100vh;
  overflow: hidden;
  background: #153f32;
}

.login-backdrop {
  position: absolute;
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: 48% center;
}

.visual-shade {
  position: absolute;
  inset: 0;
  background:
    linear-gradient(180deg, rgba(9, 43, 31, 0.48) 0%, rgba(9, 43, 31, 0.16) 34%, rgba(8, 39, 29, 0.88) 100%),
    linear-gradient(90deg, rgba(8, 39, 29, 0.24), transparent 70%);
}

.visual-brand {
  position: absolute;
  z-index: 2;
  top: 48px;
  left: 52px;
  display: flex;
  align-items: center;
  gap: 13px;
  color: #fff;
}

.visual-brand div {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.visual-brand strong {
  font-size: 19px;
  font-weight: 650;
  letter-spacing: 0.04em;
}

.visual-brand span {
  color: rgba(255, 255, 255, 0.65);
  font-size: 9px;
  letter-spacing: 0.19em;
}

.visual-copy {
  position: absolute;
  z-index: 2;
  right: 52px;
  bottom: 164px;
  left: 52px;
  color: #fff;
}

.visual-kicker {
  display: inline-flex;
  align-items: center;
  gap: 9px;
  margin-bottom: 22px;
  color: #e1f5b6;
  font-size: 12px;
  letter-spacing: 0.15em;
}

.visual-kicker i {
  width: 22px;
  height: 1px;
  background: #d9f99d;
}

.visual-copy h1 {
  margin-bottom: 22px;
  font-size: clamp(34px, 3.4vw, 54px);
  font-weight: 600;
  line-height: 1.28;
  letter-spacing: -0.04em;
  text-shadow: 0 2px 20px rgba(0, 0, 0, 0.12);
}

.visual-copy p {
  max-width: 470px;
  color: rgba(239, 249, 242, 0.75);
  font-size: 14px;
  line-height: 1.9;
  letter-spacing: 0.03em;
}

.visual-features {
  position: absolute;
  z-index: 2;
  right: 52px;
  bottom: 64px;
  left: 52px;
  display: flex;
  gap: 40px;
}

.visual-features div {
  display: flex;
  align-items: center;
  gap: 9px;
  color: rgba(255, 255, 255, 0.85);
  font-size: 12px;
}

.visual-features i {
  color: #d9f99d;
  font-size: 19px;
}

.visual-caption {
  position: absolute;
  z-index: 2;
  right: 30px;
  bottom: 22px;
  color: rgba(255, 255, 255, 0.35);
  font-size: 7px;
  letter-spacing: 0.22em;
  writing-mode: vertical-rl;
}

.login-content {
  position: relative;
  display: flex;
  min-height: 100vh;
  align-items: center;
  justify-content: center;
  padding: 48px;
  background: radial-gradient(circle at 85% 10%, #edf5ed 0, transparent 34%), #f8faf8;
}

.login-content::before {
  position: absolute;
  top: 48px;
  right: 48px;
  width: 52px;
  height: 52px;
  border-top: 1px solid #dce7df;
  border-right: 1px solid #dce7df;
  content: '';
}

.login-card {
  width: 100%;
  max-width: 380px;
}

.login-heading {
  margin-bottom: 38px;
}

.login-label {
  display: block;
  margin-bottom: 14px;
  color: #7da18f;
  font-size: 9px;
  font-weight: 700;
  letter-spacing: 0.22em;
}

.login-heading h2 {
  margin-bottom: 10px;
  color: #183b2f;
  font-size: 32px;
  font-weight: 650;
  letter-spacing: -0.04em;
}

.login-heading p {
  color: #8a9b93;
  font-size: 13px;
  line-height: 1.7;
}

.field-label {
  display: block;
  margin-bottom: 9px;
  color: #40594e;
  font-size: 12px;
  font-weight: 550;
}

.login-form >>> .el-input__inner {
  height: 48px;
  padding-left: 40px;
  border-radius: 9px;
  background: #fff;
}

.login-form >>> .el-input__prefix {
  left: 14px;
  font-size: 16px;
}

.login-form >>> .el-form-item {
  margin-bottom: 24px;
}

.form-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: -4px 0 28px;
  color: #9aa9a1;
  font-size: 10px;
}

.form-meta span:first-child {
  display: flex;
  align-items: center;
  gap: 5px;
  color: #789386;
}

.login-button {
  width: 100%;
  height: 48px;
  border-radius: 9px;
  font-size: 14px;
  letter-spacing: 0.05em;
}

.login-button i {
  margin-left: 8px;
}

.login-footer {
  margin-top: 46px;
  padding-top: 22px;
  border-top: 1px solid #e5ebe7;
  color: #a0ada6;
  font-size: 10px;
  text-align: center;
  letter-spacing: 0.04em;
}

.login-footer span {
  margin: 0 7px;
}

@media (max-width: 980px) {
  .login-page {
    grid-template-columns: minmax(0, 1fr) minmax(380px, 0.9fr);
  }

  .visual-brand,
  .visual-copy,
  .visual-features {
    left: 34px;
  }

  .visual-copy {
    right: 34px;
  }

  .visual-features {
    right: 34px;
    gap: 24px;
  }

  .login-content {
    padding: 36px;
  }
}

@media (max-width: 760px) {
  .login-page {
    display: block;
    overflow-y: auto;
  }

  .login-visual {
    min-height: 280px;
  }

  .visual-brand {
    top: 26px;
    left: 26px;
  }

  .visual-brand .brand-mark {
    width: 38px;
    height: 38px;
  }

  .visual-brand strong {
    font-size: 16px;
  }

  .visual-copy {
    right: 26px;
    bottom: 32px;
    left: 26px;
  }

  .visual-copy h1 {
    margin-bottom: 0;
    font-size: 29px;
    line-height: 1.3;
  }

  .visual-kicker,
  .visual-copy p,
  .visual-features,
  .visual-caption {
    display: none;
  }

  .login-content {
    min-height: calc(100vh - 280px);
    padding: 42px 26px;
  }

  .login-content::before {
    display: none;
  }

  .login-heading {
    margin-bottom: 30px;
  }

  .login-heading h2 {
    font-size: 28px;
  }
}
</style>
