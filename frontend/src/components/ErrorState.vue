<template>
  <main class="error-state">
    <div class="error-visual">
      <span class="error-orbit orbit-one"></span>
      <span class="error-orbit orbit-two"></span>
      <BrandMark :size="54" />
      <div class="error-code">{{ code }}</div>
      <span class="error-leaf"><i class="el-icon-data-analysis"></i></span>
    </div>
    <span class="error-eyebrow">AGRICULTURE WORKSPACE</span>
    <h1>{{ title }}</h1>
    <p>{{ description }}</p>
    <div class="error-actions">
      <el-button type="primary" icon="el-icon-s-home" @click="$router.replace('/dashboard')">返回首页</el-button>
      <el-button icon="el-icon-back" @click="$router.go(-1)">返回上一页</el-button>
    </div>
  </main>
</template>

<script>
import BrandMark from '@/components/BrandMark.vue';

export default {
  name: 'ErrorState',
  components: { BrandMark },
  props: {
    code: { type: String, required: true },
    title: { type: String, required: true },
    description: { type: String, required: true }
  }
};
</script>

<style scoped>
.error-state {
  display: flex;
  width: 100%;
  min-height: 100%;
  align-items: center;
  justify-content: center;
  flex-direction: column;
  padding: 40px 20px;
  text-align: center;
}

.error-visual {
  position: relative;
  display: flex;
  width: 270px;
  height: 200px;
  align-items: center;
  justify-content: center;
  margin-bottom: 20px;
  border-radius: 48% 52% 55% 45% / 55% 42% 58% 45%;
  background: radial-gradient(circle at 30% 25%, #f2f8e9, #e6f1ea 65%, #dbeae1);
}

.error-code {
  position: absolute;
  right: 24px;
  bottom: 28px;
  color: #b8cec1;
  font-size: 70px;
  font-weight: 700;
  line-height: 1;
  letter-spacing: -0.08em;
}

.error-orbit {
  position: absolute;
  border: 1px solid rgba(22, 99, 77, 0.12);
  border-radius: 50%;
}

.orbit-one {
  top: 16px;
  right: 25px;
  width: 46px;
  height: 46px;
}

.orbit-two {
  bottom: 24px;
  left: 27px;
  width: 22px;
  height: 22px;
  background: rgba(217, 249, 157, 0.35);
}

.error-leaf {
  position: absolute;
  top: 26px;
  left: 34px;
  color: #6f9a79;
  font-size: 22px;
  transform: rotate(-12deg);
}

.error-eyebrow {
  margin-bottom: 12px;
  color: #8fa198;
  font-size: 8px;
  font-weight: 600;
  letter-spacing: 0.2em;
}

.error-state h1 {
  margin-bottom: 10px;
  color: #25473a;
  font-size: 26px;
  font-weight: 650;
}

.error-state p {
  color: #8b9d93;
  font-size: 13px;
}

.error-actions {
  display: flex;
  gap: 12px;
  margin-top: 28px;
}
</style>
