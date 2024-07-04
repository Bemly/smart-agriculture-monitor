<template>
  <div>
    <PageHeader title="用户管理" />
    <div class="container">
      <BaseTable
        ref="table"
        :data="tableData"
        :total="pageTotal"
        :page-index="query.pageIndex"
        :page-size="query.pageSize"
        :loading="loading"
        edit-permission="user:update"
        delete-permission="user:delete"
        @selection-change="handleSelectionChange"
        @page-change="handlePageChange"
        @edit="handleEdit"
        @delete="handleDelete"
      >
        <template #toolbar>
          <el-button v-permission="'user:delete'" type="danger" icon="el-icon-delete" @click="deleteSelection"
            >批量删除</el-button
          >
          <el-input v-model="query.nickName" placeholder="昵称" class="search-input"></el-input>
          <el-input v-model="query.username" placeholder="用户名" class="search-input"></el-input>
          <el-button type="primary" icon="el-icon-search" @click="handleSearch">搜索</el-button>
          <el-button v-permission="'user:add'" type="primary" icon="el-icon-plus" @click="addUser">添加用户</el-button>
        </template>
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="nickName" label="昵称" align="center" />
        <el-table-column prop="realName" label="姓名" width="110" align="center" />
        <el-table-column prop="userName" label="用户名" align="center" />
        <el-table-column label="头像" width="100" align="center">
          <template slot-scope="scope">
            <el-image
              v-if="scope.row.photo"
              class="table-thumb"
              :src="scope.row.photo"
              :preview-src-list="[scope.row.photo]"
            />
            <span v-else>--</span>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="电话" align="center" />
        <el-table-column prop="email" label="邮箱" align="center" />
        <el-table-column label="状态" width="80" align="center">
          <template slot-scope="scope">
            <el-tag :type="scope.row.enable === 1 ? 'success' : 'info'">{{
              scope.row.enable === 1 ? '启用' : '停用'
            }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" align="center" />
      </BaseTable>
    </div>

    <el-dialog title="编辑用户" :visible.sync="editVisible" width="38%" v-dialog-drag @closed="resetForm">
      <el-form ref="form" :model="form" label-width="90px">
        <el-form-item label="用户名"><el-input v-model="form.userName" disabled /></el-form-item>
        <el-form-item label="姓名"><el-input v-model="form.realName" /></el-form-item>
        <el-form-item label="昵称"><el-input v-model="form.nickName" /></el-form-item>
        <el-form-item label="新密码"
          ><el-input v-model="form.password" type="password" placeholder="留空则不修改"
        /></el-form-item>
        <el-form-item label="电话"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveEdit">确定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { userApi } from '@/api';
import BaseTable from '@/components/BaseTable.vue';
import PageHeader from '@/components/PageHeader.vue';

export default {
  name: 'User',
  components: { BaseTable, PageHeader },
  data() {
    return {
      query: { username: '', nickName: '', pageIndex: 1, pageSize: 10 },
      tableData: [],
      multipleSelection: [],
      pageTotal: 0,
      loading: false,
      saving: false,
      editVisible: false,
      form: {}
    };
  },
  created() {
    this.getData();
  },
  methods: {
    // 列表、分页与删除后刷新保持同一查询条件。
    async getData() {
      this.loading = true;
      try {
        const { userList = [], total = 0 } = await userApi.listUsers(this.query);
        this.tableData = userList;
        this.pageTotal = total;
      } catch (error) {
        this.$message.error(error.message || '获取用户列表失败');
      } finally {
        this.loading = false;
      }
    },
    handleSearch() {
      this.query.pageIndex = 1;
      this.getData();
    },
    handlePageChange(page) {
      this.query.pageIndex = page;
      this.getData();
    },
    handleSelectionChange(selection) {
      this.multipleSelection = selection;
    },
    addUser() {
      this.$router.push({ name: 'addUser' });
    },
    async handleDelete({ row }) {
      const confirmed = await this.$confirm('确定删除该用户吗？', '提示', { type: 'warning' })
        .then(() => true)
        .catch(() => false);
      if (!confirmed) return;
      try {
        await userApi.deleteUser(row.id);
        this.$message.success('删除成功');
        this.getData();
      } catch (error) {
        this.$message.error(error.message || '删除用户失败');
      }
    },
    async deleteSelection() {
      if (!this.multipleSelection.length) {
        this.$message.warning('请先选择用户');
        return;
      }
      const confirmed = await this.$confirm(`确定删除选中的 ${this.multipleSelection.length} 个用户吗？`, '提示', {
        type: 'warning'
      })
        .then(() => true)
        .catch(() => false);
      if (!confirmed) return;
      try {
        await userApi.deleteUsers(this.multipleSelection.map((item) => item.id));
        this.$message.success('批量删除成功');
        this.$refs.table.clearSelection();
        this.getData();
      } catch (error) {
        this.$message.error(error.message || '批量删除失败');
      }
    },
    handleEdit({ row }) {
      this.form = { ...row, password: '' };
      this.editVisible = true;
    },
    async saveEdit() {
      this.saving = true;
      try {
        const payload = { ...this.form };
        if (!payload.password) delete payload.password;
        await userApi.updateUser(payload);
        this.$message.success('修改成功');
        this.editVisible = false;
        this.getData();
      } catch (error) {
        this.$message.error(error.message || '修改用户失败');
      } finally {
        this.saving = false;
      }
    },
    resetForm() {
      this.form = {};
    }
  }
};
</script>

<style scoped>
.search-input {
  width: 190px;
  margin-right: 10px;
}
.table-thumb {
  display: block;
  width: 48px;
  height: 48px;
  margin: auto;
}
</style>
