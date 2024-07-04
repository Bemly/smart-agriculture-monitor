<template>
  <div>
    <PageHeader title="角色管理" subtitle="添加角色" icon="el-icon-lx-calendar" />
    <div class="container">
      <el-form ref="form" :model="form" :rules="rules" label-width="100px" class="form-box">
        <el-form-item label="角色名称" prop="name"><el-input v-model="form.name" style="width: 260px" /></el-form-item>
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
        <el-form-item>
          <el-button @click="cancel">取消</el-button>
          <el-button type="primary" :loading="submitting" @click="onSubmit">添加角色</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script>
import { menuApi, roleApi } from '@/api';
import PageHeader from '@/components/PageHeader.vue';

export default {
  name: 'RoleAdd',
  components: { PageHeader },
  data() {
    return {
      submitting: false,
      form: { name: '', menuChecked: [] },
      menuTree: [],
      treeProps: { children: 'subs', label: 'title' },
      rules: { name: [{ required: true, message: '请输入角色名称', trigger: 'blur' }] }
    };
  },
  created() {
    this.loadMenuTree();
  },
  methods: {
    async loadMenuTree() {
      try {
        const { menuList = [] } = await menuApi.listMenuTree();
        this.menuTree = menuList;
      } catch (error) {
        this.$message.error(error.message || '获取菜单权限失败');
      }
    },
    checkedChange() {
      this.form.menuChecked = this.$refs.tree.getCheckedNodes(false, true).map((node) => node.menuId);
    },
    async onSubmit() {
      const valid = await this.$refs.form.validate().catch(() => false);
      if (!valid) return;
      this.submitting = true;
      try {
        // 服务端按 JSON 接收数组，避免 multipart 绑定导致权限丢失。
        await roleApi.addRole(this.form);
        this.$message.success('添加成功');
        await this.$store.dispatch('tags/closeCurrent', this.$route.fullPath);
        this.$router.replace({ name: 'roleManager' });
      } catch (error) {
        this.$message.error(error.message || '添加角色失败');
      } finally {
        this.submitting = false;
      }
    },
    cancel() {
      this.$router.replace({ name: 'roleManager' });
    }
  }
};
</script>
