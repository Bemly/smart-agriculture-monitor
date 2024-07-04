<template>
  <div>
    <PageHeader title="菜单管理" />
    <div class="container">
      <div class="toolbar">
        <el-button v-permission="'menu:add'" type="primary" icon="el-icon-plus" @click="addMenu">添加菜单</el-button>
        <el-button v-permission="'menu:update'" type="primary" icon="el-icon-edit" @click="editMenu"
          >菜单编辑</el-button
        >
      </div>
      <el-table
        v-loading="loading"
        :data="menuTree"
        row-key="permId"
        border
        default-expand-all
        :tree-props="{ children: 'subs' }"
        style="width: 100%"
      >
        <el-table-column prop="title" label="标题" width="240" />
        <el-table-column prop="permVal" label="权限值" align="center" />
        <el-table-column prop="routerIndex" label="路由索引" align="center" />
        <el-table-column prop="icon" label="图标" align="center" />
        <el-table-column prop="typeLevel" label="类型" align="center" />
        <el-table-column prop="createTime" label="创建时间" align="center" />
      </el-table>
    </div>
  </div>
</template>

<script>
import { menuApi } from '@/api';
import PageHeader from '@/components/PageHeader.vue';

export default {
  name: 'MenuManager',
  components: { PageHeader },
  data() {
    return { menuTree: [], loading: false };
  },
  created() {
    this.getData();
  },
  methods: {
    // 树表保留完整层级，维护入口仍受按钮权限指令约束。
    async getData() {
      this.loading = true;
      try {
        const { menuList = [] } = await menuApi.listMenuTableTree();
        this.menuTree = menuList;
      } catch (error) {
        this.$message.error(error.message || '获取菜单信息失败');
      } finally {
        this.loading = false;
      }
    },
    addMenu() {
      this.$router.push({ name: 'menuAdd' });
    },
    editMenu() {
      this.$router.push({ name: 'menuEdit' });
    }
  }
};
</script>

<style scoped>
.toolbar {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
}
</style>
