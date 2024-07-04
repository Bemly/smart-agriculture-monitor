<template>
  <div class="error-page">
    <div class="error-code">4<span>0</span>4</div>
    <p class="error-desc">你访问的页面不存在</p>
    <div class="error-actions">
      <el-button type="primary" @click="$router.replace('/dashboard')">返回首页</el-button>
      <el-button @click="$router.go(-1)">返回上一页</el-button>
    </div>
  </div>
</template>

<script>
// 未知路径直接渲染该页面，不通过重定向再次进入通配路由。
export default { name: 'NotFound' };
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
  color: #2d8cf0;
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
