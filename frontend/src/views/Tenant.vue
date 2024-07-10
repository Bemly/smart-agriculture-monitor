<template>
  <div>
    <PageHeader
      :title="auditMode ? '租户审核' : '租户列表'"
      :subtitle="auditMode ? '审核待处理租户' : '查看已注册租户'"
      icon="el-icon-office-building"
    >
      <template #actions>
        <el-button icon="el-icon-refresh" :loading="loading" @click="getData">刷新</el-button>
      </template>
    </PageHeader>
    <div class="container">
      <BaseTable
        :data="tableData"
        :total="pageTotal"
        :page-index="query.pageIndex"
        :page-size="query.pageSize"
        :loading="loading"
        :selectable="false"
        :show-actions="false"
        @page-change="handlePageChange"
      >
        <template #toolbar>
          <el-input v-model="query.name" placeholder="租户名称" class="search-input" clearable />
          <el-input v-model="query.companyName" placeholder="公司名称" class="search-input" clearable />
          <el-select
            v-if="!auditMode"
            v-model="query.auditStatus"
            placeholder="审核状态"
            class="status-select"
            clearable
          >
            <el-option label="待审核" value="0" />
            <el-option label="已通过" value="1" />
            <el-option label="未通过" value="2" />
          </el-select>
          <el-button type="primary" icon="el-icon-search" @click="handleSearch">搜索</el-button>
        </template>
        <el-table-column prop="id" label="租户 ID" width="220" />
        <el-table-column prop="name" label="租户名称" min-width="130" />
        <el-table-column prop="companyName" label="公司名称" min-width="150" />
        <el-table-column prop="companyCode" label="公司编码" min-width="130" />
        <el-table-column prop="phone" label="联系电话" min-width="120" />
        <el-table-column label="审核状态" width="100" align="center">
          <template slot-scope="scope">
            <el-tag :type="auditTagType(scope.row.auditStatus)">{{ auditStatusText(scope.row.auditStatus) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="账号状态" width="100" align="center">
          <template slot-scope="scope">
            <el-tag :type="scope.row.enable === 1 ? 'success' : 'info'">
              {{ scope.row.enable === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="注册时间" min-width="170">
          <template slot-scope="scope">{{ formatDate(scope.row.createTime) }}</template>
        </el-table-column>
        <el-table-column v-if="auditMode" label="操作" width="180" align="center" fixed="right">
          <template slot-scope="scope">
            <template v-if="scope.row.auditStatus === 0">
              <el-button
                v-permission="'tenant:audit'"
                type="text"
                icon="el-icon-check"
                @click="handleAudit(scope.row, 1)"
                >通过</el-button
              >
              <el-button
                v-permission="'tenant:audit'"
                type="text"
                icon="el-icon-close"
                class="reject-action"
                @click="handleAudit(scope.row, 2)"
                >驳回</el-button
              >
            </template>
            <span v-else class="processed">已处理</span>
          </template>
        </el-table-column>
      </BaseTable>
    </div>
  </div>
</template>

<script>
import { tenantApi } from '@/api';
import BaseTable from '@/components/BaseTable.vue';
import PageHeader from '@/components/PageHeader.vue';

export default {
  name: 'Tenant',
  components: { BaseTable, PageHeader },
  data() {
    return {
      loading: false,
      tableData: [],
      pageTotal: 0,
      query: { name: '', companyName: '', auditStatus: '0', pageIndex: 1, pageSize: 10 }
    };
  },
  computed: {
    auditMode() {
      return this.$route.name === 'tenantAudit';
    }
  },
  watch: {
    auditMode: {
      immediate: true,
      handler(value) {
        this.query.auditStatus = value ? '0' : '';
      }
    }
  },
  created() {
    this.getData();
  },
  methods: {
    auditStatusText(status) {
      return { 0: '待审核', 1: '已通过', 2: '未通过' }[status] || '未知';
    },
    auditTagType(status) {
      return { 0: 'warning', 1: 'success', 2: 'danger' }[status] || 'info';
    },
    formatDate(value) {
      if (!value) return '--';
      const date = new Date(value);
      return Number.isNaN(date.getTime()) ? '--' : date.toLocaleString('zh-CN', { hour12: false });
    },
    async getData() {
      this.loading = true;
      try {
        const { tenantList = [], total = 0 } = await tenantApi.listTenants(this.query.pageIndex, this.query.pageSize, {
          name: this.query.name.trim(),
          companyName: this.query.companyName.trim(),
          auditStatus: this.query.auditStatus || undefined
        });
        this.tableData = tenantList;
        this.pageTotal = total;
      } catch (error) {
        this.$message.error(error.message || '获取租户列表失败');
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
    async handleAudit(row, auditStatus) {
      const action = auditStatus === 1 ? '通过' : '驳回';
      const confirmed = await this.$confirm(`确定${action}租户“${row.name}”吗？`, '租户审核', { type: 'warning' })
        .then(() => true)
        .catch(() => false);
      if (!confirmed) return;
      try {
        await tenantApi.auditTenant(row.id, auditStatus);
        this.$message.success(`${action}成功`);
        await this.getData();
      } catch (error) {
        this.$message.error(error.message || '租户审核失败');
      }
    }
  }
};
</script>

<style scoped>
.search-input {
  width: 190px;
}

.status-select {
  width: 150px;
}

.reject-action {
  margin-left: 8px;
  color: #c66a5d;
}

.processed {
  color: #9aa8a0;
  font-size: 12px;
}

@media (max-width: 700px) {
  .search-input,
  .status-select {
    width: calc(50% - 5px) !important;
  }
}
</style>
