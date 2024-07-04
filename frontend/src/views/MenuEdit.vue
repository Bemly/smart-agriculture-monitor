<template>
  <div>
    <PageHeader title="菜单管理" subtitle="编辑菜单" icon="el-icon-lx-calendar" />
    <div class="container" v-loading="loading">
      <el-tree :data="menuTree" node-key="menuId" default-expand-all :expand-on-click-node="false" :props="treeProps">
        <span class="custom-tree-node" slot-scope="{ node, data }">
          <span>{{ node.label }}</span>
          <span>
            <el-button v-permission="'menu:delete'" size="mini" type="text" @click="remove(data)">删除</el-button>
            <el-button v-permission="'menu:update'" size="mini" type="text" @click="openEdit(data)">更新</el-button>
          </span>
        </span>
      </el-tree>
    </div>

    <el-dialog title="编辑菜单名称" :visible.sync="editVisible" width="36%" v-dialog-drag>
      <el-form label-width="80px">
        <el-form-item label="菜单名称"><el-input v-model="form.title" /></el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveEdit">确定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { menuApi } from '@/api';
import PageHeader from '@/components/PageHeader.vue';

export default {
  name: 'MenuEdit',
  components: { PageHeader },
  data() {
    return {
      loading: false,
      saving: false,
      editVisible: false,
      menuTree: [],
      form: {},
      treeProps: { children: 'subs', label: 'title' }
    };
  },
  created() {
    this.getData();
  },
  methods: {
    async getData() {
      this.loading = true;
      try {
        const { menuList = [] } = await menuApi.listMenuTree();
        this.menuTree = menuList;
      } catch (error) {
        this.$message.error(error.message || '获取菜单权限失败');
      } finally {
        this.loading = false;
      }
    },
    openEdit(data) {
      this.form = { ...data };
      this.editVisible = true;
    },
    async saveEdit() {
      if (!this.form.title?.trim()) {
        this.$message.warning('请输入菜单名称');
        return;
      }
      this.saving = true;
      try {
        await menuApi.updateMenuTitle(this.form.title, this.form.menuId);
        this.$message.success('更新成功');
        this.editVisible = false;
        await this.$store.dispatch('menu/refresh');
        this.getData();
      } catch (error) {
        this.$message.error(error.message || '更新菜单失败');
      } finally {
        this.saving = false;
      }
    },
    // 删除菜单会级联子节点，必须先确认再刷新导航权限。
    async remove(data) {
      const confirmed = await this.$confirm(`确定删除“${data.title}”及其子节点吗？`, '提示', { type: 'warning' })
        .then(() => true)
        .catch(() => false);
      if (!confirmed) return;
      try {
        await menuApi.deleteMenu(data.menuId);
        this.$message.success('删除成功');
        await this.$store.dispatch('menu/refresh');
        this.getData();
      } catch (error) {
        this.$message.error(error.message || '删除菜单失败');
      }
    }
  }
};
</script>

<style scoped>
.custom-tree-node {
  display: flex;
  flex: 1;
  align-items: center;
  justify-content: space-between;
  padding-right: 12px;
  font-size: 14px;
}
</style>
