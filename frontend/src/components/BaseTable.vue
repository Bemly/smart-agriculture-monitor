<template>
  <div class="base-table">
    <div v-if="$slots.toolbar || $scopedSlots.toolbar" class="table-toolbar">
      <slot name="toolbar"></slot>
    </div>
    <el-table
      ref="table"
      :data="data"
      class="data-table"
      row-key="rowKey"
      header-cell-class-name="table-header"
      empty-text="暂无数据"
      v-bind="$attrs"
      @selection-change="handleSelectionChange"
    >
      <el-table-column v-if="selectable" type="selection" width="50" align="center" />
      <slot></slot>
      <el-table-column v-if="showActions" label="操作" :width="actionWidth" align="center" fixed="right">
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
            class="delete-action"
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
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid #edf1ef;
}

.data-table {
  width: 100%;
  font-size: 13px;
}

.data-table >>> .table-header {
  color: #5d7167;
  background: #f5f8f6;
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.02em;
}

.data-table >>> .el-table__empty-block {
  min-height: 180px;
}

.data-table >>> .el-table__empty-text {
  color: #93a299;
}

.delete-action {
  margin-left: 8px;
  color: #c66a5d;
}

.delete-action:hover {
  color: #b64e40;
}

.pagination {
  margin-top: 22px;
  text-align: right;
}

@media (max-width: 700px) {
  .table-toolbar {
    align-items: stretch;
    flex-wrap: wrap;
  }

  .table-toolbar >>> .el-input {
    width: calc(50% - 5px) !important;
    margin-right: 0 !important;
  }
}
</style>
