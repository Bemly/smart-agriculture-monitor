<template>
  <div>
    <PageHeader title="角色管理" />
    <div class="container">
      <BaseTable
        ref="table"
        :data="pagedRoles"
        :total="pageTotal"
        :page-index="query.pageIndex"
        :page-size="query.pageSize"
        :loading="loading"
        edit-permission="role:update"
        delete-permission="role:delete"
        @selection-change="handleSelectionChange"
        @page-change="handlePageChange"
        @edit="handleEdit"
        @delete="handleDelete"
      >
        <template #toolbar>
          <el-button v-permission="'role:delete'" type="danger" icon="el-icon-delete" @click="deleteSelection"
            >批量删除</el-button
          >
          <el-input
            v-model="query.name"
            placeholder="角色名"
            class="search-input"
            @keyup.enter.native="handleSearch"
          ></el-input>
          <el-button type="primary" icon="el-icon-search" @click="handleSearch">搜索</el-button>
          <el-button v-permission="'role:add'" type="primary" icon="el-icon-plus" @click="addRole">添加角色</el-button>
        </template>
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="name" label="角色名称" align="center" />
        <el-table-column prop="perms" label="权限值" align="center" />
        <el-table-column prop="createTime" label="创建时间" align="center" />
      </BaseTable>
    </div>

    <el-dialog title="编辑角色" :visible.sync="editVisible" width="42%" v-dialog-drag @closed="resetDialog">
      <el-form ref="form" :model="form" label-width="80px">
        <el-form-item label="角色名"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="菜单权限">
          <el-tree
            ref="tree"
            :data="menuTree"
            show-checkbox
            node-key="menuId"
            :props="treeProps"
            @check-change="checkedChange"
          />
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveEdit">确定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { menuApi, roleApi } from '@/api';
import BaseTable from '@/components/BaseTable.vue';
import PageHeader from '@/components/PageHeader.vue';

export default {
  name: 'Role',
  components: { BaseTable, PageHeader },
  data() {
    return {
      query: { name: '', pageIndex: 1, pageSize: 10 },
      roles: [],
      multipleSelection: [],
      pageTotal: 0,
      loading: false,
      saving: false,
      editVisible: false,
      form: {},
      menuTree: [],
      treeProps: { children: 'subs', label: 'title' }
    };
  },
  computed: {
    // 后端角色接口未分页，通用表格在浏览器内进行稳定分页。
    pagedRoles() {
      const start = (this.query.pageIndex - 1) * this.query.pageSize;
      return this.roles.slice(start, start + this.query.pageSize);
    }
  },
  created() {
    this.getData();
    this.loadMenuTree();
  },
  methods: {
    async getData() {
      this.loading = true;
      try {
        const { roleList = [] } = await roleApi.listRoles(this.query.name);
        this.roles = roleList;
        this.pageTotal = roleList.length;
      } catch (error) {
        this.$message.error(error.message || '获取角色列表失败');
      } finally {
        this.loading = false;
      }
    },
    async loadMenuTree() {
      try {
        const { menuList = [] } = await menuApi.listMenuTree();
        this.menuTree = menuList;
      } catch (error) {
        this.$message.error(error.message || '获取菜单权限失败');
      }
    },
    handleSearch() {
      this.query.pageIndex = 1;
      this.getData();
    },
    handlePageChange(page) {
      this.query.pageIndex = page;
    },
    handleSelectionChange(selection) {
      this.multipleSelection = selection;
    },
    // 仅提交叶子权限节点，父菜单由树结构自动推导。
    checkedChange() {
      this.form.menuChecked = this.$refs.tree.getCheckedNodes(false, true).map((node) => node.menuId);
    },
    addRole() {
      this.$router.push({ name: 'roleAdd' });
    },
    async handleDelete({ row }) {
      const confirmed = await this.$confirm('确定删除该角色吗？', '提示', { type: 'warning' })
        .then(() => true)
        .catch(() => false);
      if (!confirmed) return;
      try {
        await roleApi.deleteRole(row.id);
        this.$message.success('删除成功');
        this.getData();
      } catch (error) {
        this.$message.error(error.message || '删除角色失败');
      }
    },
    async deleteSelection() {
      if (!this.multipleSelection.length) {
        this.$message.warning('请先选择角色');
        return;
      }
      const confirmed = await this.$confirm(`确定删除选中的 ${this.multipleSelection.length} 个角色吗？`, '提示', {
        type: 'warning'
      })
        .then(() => true)
        .catch(() => false);
      if (!confirmed) return;
      try {
        await roleApi.deleteRoles(this.multipleSelection.map((item) => item.id));
        this.$message.success('批量删除成功');
        this.$refs.table.clearSelection();
        this.getData();
      } catch (error) {
        this.$message.error(error.message || '批量删除失败');
      }
    },
    async handleEdit({ row }) {
      try {
        const { menuList = [] } = await roleApi.listRoleMenus(row.id);
        this.form = { ...row, menuChecked: [] };
        this.editVisible = true;
        this.$nextTick(() => this.$refs.tree.setCheckedKeys(menuList, false));
      } catch (error) {
        this.$message.error(error.message || '获取角色权限失败');
      }
    },
    async saveEdit() {
      this.saving = true;
      try {
        await roleApi.updateRole({ name: this.form.name, id: this.form.id, menuChecked: this.form.menuChecked || [] });
        this.$message.success('修改成功');
        this.editVisible = false;
        this.getData();
      } catch (error) {
        this.$message.error(error.message || '修改角色失败');
      } finally {
        this.saving = false;
      }
    },
    resetDialog() {
      this.form = {};
    }
  }
};
</script>

<style scoped>
.search-input {
  width: 260px;
  margin-right: 10px;
}
</style>
