<template>
  <div>
    <div v-if="$slots.toolbar || $scopedSlots.toolbar" class="table-toolbar">
      <slot name="toolbar"></slot>
    </div>
    <el-table
      ref="table"
      :data="data"
      border
      class="data-table"
      row-key="rowKey"
      header-cell-class-name="table-header"
      v-bind="$attrs"
      @selection-change="handleSelectionChange"
    >
      <el-table-column v-if="selectable" type="selection" width="55" align="center" />
      <slot></slot>
      <el-table-column v-if="showActions" label="操作" :width="actionWidth" align="center">
        <template slot-scope="scope">
          <el-button
            v-if="editPermission"
            v-permission="editPermission"
            type="text"
            icon="el-icon-edit"
            @click="$emit('edit', scope)"
            >编辑</el-button
          >
          <el-button
            v-if="deletePermission"
            v-permission="deletePermission"
            type="text"
            icon="el-icon-delete"
            class="red"
            @click="$emit('delete', scope)"
            >删除</el-button
          >
          <slot name="actions" :row="scope.row" :index="scope.index"></slot>
        </template>
      </el-table-column>
    </el-table>
    <div class="pagination">
      <el-pagination
        background
        layout="total, prev, pager, next"
        :current-page="pageIndex"
        :page-size="pageSize"
        :total="total"
        @current-change="$emit('page-change', $event)"
      />
    </div>
  </div>
</template>

<script>
// 统一选择、分页和操作列，用户与角色页面只负责列定义及业务请求。
export default {
  name: 'BaseTable',
  inheritAttrs: false,
  props: {
    data: { type: Array, default: () => [] },
    total: { type: Number, default: 0 },
    pageIndex: { type: Number, default: 1 },
    pageSize: { type: Number, default: 10 },
    selectable: { type: Boolean, default: true },
    showActions: { type: Boolean, default: true },
    actionWidth: { type: Number, default: 180 },
    rowKey: { type: String, default: 'id' },
    editPermission: String,
    deletePermission: String
  },
  methods: {
    handleSelectionChange(selection) {
      this.$emit('selection-change', selection);
    },
    clearSelection() {
      this.$refs.table.clearSelection();
    }
  }
};
</script>

<style scoped>
.table-toolbar {
  margin-bottom: 20px;
}
.data-table {
  width: 100%;
  font-size: 14px;
}
.red {
  color: #f56c6c;
}
</style>
