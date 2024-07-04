<template>
  <div class="error-page">
    <div class="error-code">4<span>0</span>3</div>
    <p class="error-desc">当前账号没有页面访问权限</p>
    <div class="error-actions">
      <el-button type="primary" @click="$router.replace('/dashboard')">返回首页</el-button>
      <el-button @click="$router.go(-1)">返回上一页</el-button>
    </div>
  </div>
</template>

<script>
// 权限不足是独立错误页，便于守卫和用户快速返回安全页面。
export default { name: 'Forbidden' };
</script>

<style scoped>
.error-page {
  display: flex;
  min-height: 100%;
  align-items: center;
  justify-content: center;
  flex-direction: column;
  background: #f3f3f3;
}
.error-code {
  font-size: 180px;
  font-weight: 700;
  line-height: 1;
  color: #f02d2d;
}
.error-code span {
  color: #00a854;
}
.error-desc {
  margin: 20px 0;
  font-size: 24px;
  color: #777;
}
</style>
