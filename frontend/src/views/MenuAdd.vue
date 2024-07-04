<template>
  <div>
    <PageHeader title="菜单管理" subtitle="添加菜单" icon="el-icon-lx-calendar" />
    <div class="container">
      <el-form ref="form" :model="form" :rules="rules" label-width="100px" class="form-box">
        <el-form-item label="添加类型">
          <el-radio v-model="form.typeLevel" label="1">添加菜单</el-radio>
          <el-radio v-model="form.typeLevel" label="2">添加权限</el-radio>
        </el-form-item>
        <el-form-item label="父级菜单" prop="parentId">
          <el-select v-model="form.parentId" placeholder="请选择" style="width: 260px">
            <el-option v-for="item in menuList" :key="item.permId" :label="item.title" :value="item.permId" />
          </el-select>
        </el-form-item>
        <template v-if="form.typeLevel === '1'">
          <el-form-item label="路由索引" prop="routerIndex"
            ><el-input v-model="form.routerIndex" style="width: 260px"
          /></el-form-item>
          <el-form-item label="图标"><el-input v-model="form.icon" style="width: 260px" /></el-form-item>
        </template>
        <el-form-item v-else label="权限值" prop="permVal"
          ><el-input v-model="form.permVal" style="width: 260px"
        /></el-form-item>
        <el-form-item label="菜单标题" prop="title"
          ><el-input v-model="form.title" style="width: 260px"
        /></el-form-item>
        <el-form-item>
          <el-button @click="cancel">取消</el-button>
          <el-button type="primary" :loading="submitting" @click="onSubmit">添加菜单权限</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script>
import { menuApi } from '@/api';
import PageHeader from '@/components/PageHeader.vue';

export default {
  name: 'MenuAdd',
  components: { PageHeader },
  data() {
    return {
      submitting: false,
      form: { typeLevel: '1', parentId: '-1', routerIndex: '', icon: '', title: '', permVal: '' },
      menuList: [{ permId: '-1', title: '一级菜单' }],
      rules: {
        parentId: [{ required: true, message: '请选择父级菜单', trigger: 'change' }],
        title: [{ required: true, message: '请输入菜单标题', trigger: 'blur' }]
      }
    };
  },
  created() {
    this.loadMenus();
  },
  methods: {
    async loadMenus() {
      try {
        const { menuList = [] } = await menuApi.listAllMenus();
        this.menuList = [{ permId: '-1', title: '一级菜单' }, ...menuList];
      } catch (error) {
        this.$message.error(error.message || '获取菜单列表失败');
      }
    },
    // 菜单与权限使用不同必填字段，提交前按类型分别校验。
    async onSubmit() {
      const valid = await this.$refs.form.validate().catch(() => false);
      if (!valid) return;
      if (this.form.typeLevel === '1' && !this.form.routerIndex.trim()) {
        this.$message.warning('请输入路由索引');
        return;
      }
      if (this.form.typeLevel === '2' && !this.form.permVal.trim()) {
        this.$message.warning('请输入权限值');
        return;
      }
      this.submitting = true;
      try {
        await menuApi.addMenu(this.form);
        this.$message.success('添加成功');
        await this.$store.dispatch('menu/refresh');
        await this.$store.dispatch('tags/closeCurrent', this.$route.fullPath);
        this.$router.replace({ name: 'menuManager' });
      } catch (error) {
        this.$message.error(error.message || '添加菜单失败');
      } finally {
        this.submitting = false;
      }
    },
    cancel() {
      this.$router.replace({ name: 'menuManager' });
    }
  }
};
</script>
