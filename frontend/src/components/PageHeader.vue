<template>
  <div class="crumbs">
    <el-breadcrumb separator="/">
      <el-breadcrumb-item><i :class="icon"></i>{{ title }}</el-breadcrumb-item>
      <el-breadcrumb-item v-if="subtitle">{{ subtitle }}</el-breadcrumb-item>
    </el-breadcrumb>
  </div>
</template>

<script>
// 统一面包屑结构，业务页面只传入标题与图标。
export default {
  name: 'PageHeader',
  props: {
    title: { type: String, required: true },
    subtitle: String,
    icon: { type: String, default: 'el-icon-lx-cascades' }
  }
};
</script>
