<template>
  <div class="dashboard">
    <section class="dashboard-hero">
      <img src="@/assets/images/greenhouse-hero.webp" alt="智能温室监控场景" />
      <div class="hero-overlay"></div>
      <div class="hero-content">
        <span class="hero-kicker"><i></i>AGRICULTURE MONITORING</span>
        <h1>{{ greeting }}，{{ username }}</h1>
        <p>从田间到云端，让每一次生长都被看见。</p>
      </div>
      <div class="hero-status"><span class="status-dot"></span>会话已认证</div>
    </section>

    <section class="summary-grid">
      <article class="summary-card">
        <div class="summary-icon green"><i class="el-icon-menu"></i></div>
        <div class="summary-copy">
          <span>可用导航菜单</span><strong>{{ menuCount }}</strong
          ><small>按账号权限加载</small>
        </div>
        <span class="summary-decoration">01</span>
      </article>
      <article class="summary-card">
        <div class="summary-icon lime"><i class="el-icon-user"></i></div>
        <div class="summary-copy">
          <span>当前角色</span><strong class="role-value">{{ roleLabel }}</strong
          ><small>权限由服务端统一管理</small>
        </div>
        <span class="summary-decoration">02</span>
      </article>
      <article class="summary-card">
        <div class="summary-icon sand"><i class="el-icon-s-check"></i></div>
        <div class="summary-copy">
          <span>访问状态</span><strong class="access-value">正常</strong><small>已通过身份认证</small>
        </div>
        <span class="summary-decoration">03</span>
      </article>
    </section>

    <section class="dashboard-grid">
      <article class="panel quick-panel">
        <div class="panel-heading">
          <div>
            <span class="panel-eyebrow">QUICK ACCESS</span>
            <h2>快捷入口</h2>
          </div>
          <span class="panel-note">常用管理</span>
        </div>
        <div class="quick-list">
          <router-link v-permission="'user:select'" to="/userManager" class="quick-item">
            <span class="quick-icon"><i class="el-icon-user"></i></span>
            <div><strong>用户管理</strong><span>维护账号与角色分配</span></div>
            <i class="el-icon-arrow-right"></i>
          </router-link>
          <router-link v-permission="'role:select'" to="/roleManager" class="quick-item">
            <span class="quick-icon"><i class="el-icon-s-check"></i></span>
            <div><strong>角色管理</strong><span>配置角色与菜单权限</span></div>
            <i class="el-icon-arrow-right"></i>
          </router-link>
          <router-link v-permission="'menu:select'" to="/menuManager" class="quick-item">
            <span class="quick-icon"><i class="el-icon-menu"></i></span>
            <div><strong>菜单管理</strong><span>管理导航与页面结构</span></div>
            <i class="el-icon-arrow-right"></i>
          </router-link>
          <div v-if="!hasQuickAccess" class="quick-empty">当前账号暂无管理入口</div>
        </div>
      </article>

      <article class="panel account-panel">
        <div class="panel-heading">
          <div>
            <span class="panel-eyebrow">YOUR WORKSPACE</span>
            <h2>当前账号</h2>
          </div>
        </div>
        <div class="account-profile">
          <img :src="avatar" alt="默认用户头像" />
          <div>
            <strong>{{ username }}</strong><span>{{ roleLabel }}</span>
          </div>
          <el-tag type="success">已启用</el-tag>
        </div>
        <dl class="account-details">
          <div>
            <dt>登录账号</dt>
            <dd>{{ username }}</dd>
          </div>
          <div>
            <dt>权限范围</dt>
            <dd>{{ roleLabel }}</dd>
          </div>
          <div>
            <dt>会话状态</dt>
            <dd><span class="status-dot"></span>已认证</dd>
          </div>
        </dl>
        <p class="account-tip"><i class="el-icon-info"></i>可使用右上角账号菜单安全退出。</p>
      </article>
    </section>

    <section class="capability-strip">
      <div>
        <span class="capability-number">01</span>
        <div>
          <strong>设备连接</strong>
          <p>通过消息服务连接现场设备</p>
        </div>
      </div>
      <div>
        <span class="capability-number">02</span>
        <div>
          <strong>数据监测</strong>
          <p>汇聚农业环境与设备状态</p>
        </div>
      </div>
      <div>
        <span class="capability-number">03</span>
        <div>
          <strong>统一管理</strong>
          <p>以权限体系保障访问安全</p>
        </div>
      </div>
    </section>
  </div>
</template>

<script>
import avatar from '@/assets/images/default-avatar.svg';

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
    },
    greeting() {
      const hour = new Date().getHours();
      if (hour < 6) return '夜深了';
      if (hour < 12) return '早上好';
      if (hour < 18) return '下午好';
      return '晚上好';
    },
    hasQuickAccess() {
      return ['user:select', 'role:select', 'menu:select'].some((permission) =>
        this.$store.getters['permission/hasPermission'](permission)
      );
    }
  }
};
</script>

<style scoped>
.dashboard {
  display: flex;
  flex-direction: column;
  gap: 22px;
}

.dashboard-hero {
  position: relative;
  min-height: 238px;
  overflow: hidden;
  border-radius: 18px;
  background: #174c3b;
  box-shadow: 0 12px 32px rgba(23, 66, 50, 0.12);
}

.dashboard-hero > img {
  position: absolute;
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: center 56%;
}

.hero-overlay {
  position: absolute;
  inset: 0;
  background:
    linear-gradient(90deg, rgba(10, 48, 35, 0.94) 0%, rgba(12, 50, 37, 0.78) 40%, rgba(12, 50, 37, 0.12) 100%),
    linear-gradient(0deg, rgba(10, 48, 35, 0.35), transparent);
}

.hero-content {
  position: relative;
  z-index: 1;
  padding: 38px 40px;
  color: #fff;
}

.hero-kicker {
  display: flex;
  align-items: center;
  gap: 9px;
  margin-bottom: 22px;
  color: #d9f99d;
  font-size: 8px;
  font-weight: 600;
  letter-spacing: 0.2em;
}

.hero-kicker i {
  width: 20px;
  height: 1px;
  background: #d9f99d;
}

.hero-content h1 {
  margin-bottom: 11px;
  font-size: clamp(26px, 2.8vw, 38px);
  font-weight: 600;
  letter-spacing: -0.04em;
}

.hero-content p {
  color: rgba(240, 250, 243, 0.72);
  font-size: 13px;
  letter-spacing: 0.04em;
}

.hero-status {
  position: absolute;
  z-index: 1;
  top: 28px;
  right: 28px;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 9px 13px;
  border: 1px solid rgba(255, 255, 255, 0.18);
  border-radius: 20px;
  color: rgba(255, 255, 255, 0.9);
  background: rgba(10, 48, 35, 0.25);
  backdrop-filter: blur(10px);
  font-size: 11px;
}

.summary-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 18px;
}

.summary-card {
  position: relative;
  display: flex;
  min-width: 0;
  align-items: center;
  gap: 16px;
  overflow: hidden;
  padding: 24px;
  border: 1px solid var(--color-border);
  border-radius: 15px;
  background: #fff;
  box-shadow: var(--shadow-card);
}

.summary-icon {
  display: flex;
  width: 48px;
  height: 48px;
  flex: 0 0 auto;
  align-items: center;
  justify-content: center;
  border-radius: 13px;
  font-size: 22px;
}

.summary-icon.green {
  color: #2d755a;
  background: #e7f3ec;
}

.summary-icon.lime {
  color: #6d8738;
  background: #f0f6e3;
}

.summary-icon.sand {
  color: #9b7b4e;
  background: #f7f0e5;
}

.summary-copy {
  display: flex;
  min-width: 0;
  flex-direction: column;
}

.summary-copy > span {
  margin-bottom: 5px;
  color: #86968e;
  font-size: 11px;
}

.summary-copy strong {
  color: #1f4436;
  font-size: 27px;
  font-weight: 650;
  line-height: 1.2;
}

.summary-copy strong.role-value,
.summary-copy strong.access-value {
  overflow: hidden;
  font-size: 21px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.summary-copy small {
  margin-top: 7px;
  color: #a0ada6;
  font-size: 9px;
}

.summary-decoration {
  position: absolute;
  right: 12px;
  bottom: -13px;
  color: rgba(22, 99, 77, 0.035);
  font-size: 68px;
  font-weight: 700;
  line-height: 1;
}

.dashboard-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.45fr) minmax(300px, 0.8fr);
  gap: 20px;
}

.panel {
  padding: 24px;
  border: 1px solid var(--color-border);
  border-radius: 16px;
  background: #fff;
  box-shadow: var(--shadow-card);
}

.panel-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.panel-eyebrow {
  display: block;
  margin-bottom: 5px;
  color: #99a89f;
  font-size: 8px;
  font-weight: 600;
  letter-spacing: 0.17em;
}

.panel-heading h2 {
  color: #244439;
  font-size: 17px;
  font-weight: 650;
}

.panel-note {
  color: #9aa8a0;
  font-size: 10px;
}

.quick-list {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
}

.quick-item {
  display: flex;
  min-width: 0;
  align-items: center;
  gap: 11px;
  padding: 16px 13px;
  border: 1px solid #e9efeb;
  border-radius: 11px;
  background: #fbfcfb;
  transition: 0.2s ease;
}

.quick-item:hover {
  border-color: #bfdbcc;
  background: #f2f8f4;
  box-shadow: 0 6px 16px rgba(25, 73, 54, 0.06);
  transform: translateY(-2px);
}

.quick-icon {
  display: flex;
  width: 36px;
  height: 36px;
  flex: 0 0 auto;
  align-items: center;
  justify-content: center;
  border-radius: 9px;
  color: #36775e;
  background: #eaf4ee;
  font-size: 17px;
}

.quick-item div {
  display: flex;
  min-width: 0;
  flex: 1;
  flex-direction: column;
  gap: 5px;
}

.quick-item strong {
  color: #315246;
  font-size: 12px;
  font-weight: 600;
}

.quick-item div span {
  overflow: hidden;
  color: #97a69e;
  font-size: 9px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.quick-item > i {
  color: #a4b3ab;
  font-size: 11px;
}

.quick-empty {
  grid-column: 1 / -1;
  padding: 40px;
  color: #95a59d;
  font-size: 13px;
  text-align: center;
}

.account-profile {
  display: flex;
  align-items: center;
  gap: 12px;
  padding-bottom: 20px;
  border-bottom: 1px solid #edf1ef;
}

.account-profile img {
  width: 46px;
  height: 46px;
  border-radius: 50%;
}

.account-profile div {
  display: flex;
  min-width: 0;
  flex: 1;
  flex-direction: column;
  gap: 5px;
}

.account-profile strong {
  overflow: hidden;
  color: #2b4b3e;
  font-size: 13px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.account-profile div span {
  color: #93a29a;
  font-size: 10px;
}

.account-details {
  display: flex;
  flex-direction: column;
  gap: 13px;
  margin: 20px 0;
}

.account-details div {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  font-size: 11px;
}

.account-details dt {
  color: #93a199;
}

.account-details dd {
  display: flex;
  align-items: center;
  gap: 7px;
  overflow: hidden;
  color: #4a6559;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.account-tip {
  display: flex;
  align-items: center;
  gap: 7px;
  padding: 11px;
  border-radius: 8px;
  color: #8b9c92;
  background: #f6f8f6;
  font-size: 9px;
}

.capability-strip {
  display: grid;
  padding: 18px 22px;
  border: 1px solid var(--color-border);
  border-radius: 14px;
  background: #eef4ef;
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

.capability-strip > div {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 2px 22px;
  border-right: 1px solid #dce7df;
}

.capability-strip > div:first-child {
  padding-left: 0;
}

.capability-strip > div:last-child {
  border-right: 0;
}

.capability-number {
  color: #9eb4a7;
  font-size: 10px;
  font-weight: 600;
}

.capability-strip strong {
  color: #456357;
  font-size: 12px;
  font-weight: 600;
}

.capability-strip p {
  margin-top: 4px;
  color: #94a69c;
  font-size: 9px;
}

@media (max-width: 1180px) {
  .dashboard-grid {
    grid-template-columns: 1fr;
  }

  .quick-list {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }
}

@media (max-width: 760px) {
  .summary-grid {
    grid-template-columns: 1fr;
    gap: 12px;
  }

  .summary-card {
    padding: 18px;
  }

  .dashboard-hero {
    min-height: 220px;
  }

  .hero-content {
    padding: 34px 24px;
  }

  .hero-status {
    top: 20px;
    right: 20px;
  }

  .quick-list {
    grid-template-columns: 1fr;
  }

  .capability-strip {
    grid-template-columns: 1fr;
    gap: 14px;
  }

  .capability-strip > div {
    padding: 0;
    border-right: 0;
  }
}
</style>
