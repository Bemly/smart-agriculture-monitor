<template>
  <div>
    <PageHeader title="用户管理" subtitle="添加用户" icon="el-icon-lx-calendar" />
    <div class="container">
      <el-form ref="form" :model="form" :rules="rules" label-width="100px" class="form-box">
        <div class="form-grid">
          <el-form-item label="用户名" prop="userName"><el-input v-model="form.userName" /></el-form-item>
          <el-form-item label="密码" prop="password"><el-input v-model="form.password" type="password" /></el-form-item>
          <el-form-item label="昵称"><el-input v-model="form.nickName" /></el-form-item>
          <el-form-item label="姓名"><el-input v-model="form.realName" /></el-form-item>
          <el-form-item label="电话"><el-input v-model="form.phone" /></el-form-item>
          <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
        </div>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" :rows="3" /></el-form-item>
        <el-form-item label="头像">
          <el-upload
            class="avatar-uploader"
            :show-file-list="false"
            :auto-upload="false"
            :on-change="fileChange"
            accept="image/jpeg,image/png"
          >
            <img v-if="form.photo" :src="form.photo" class="avatar" alt="头像预览" />
            <i v-else class="el-icon-plus avatar-uploader-icon"></i>
          </el-upload>
          <div class="upload-tip">支持 JPG/PNG，大小不超过 2MB</div>
        </el-form-item>
        <el-form-item label="角色">
          <el-checkbox-group v-model="form.checkedRoles" @change="handleCheckedRolesChange">
            <el-checkbox v-for="role in roles" :key="role.id" :label="role.id">{{ role.name }}</el-checkbox>
          </el-checkbox-group>
          <div class="role-summary">已选择 {{ form.checkedRoles.length }} 个角色</div>
        </el-form-item>
        <el-form-item>
          <el-button @click="cancel">取消</el-button>
          <el-button type="primary" :loading="submitting" @click="onSubmit">添加用户</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script>
import { roleApi, userApi } from '@/api';
import PageHeader from '@/components/PageHeader.vue';

export default {
  name: 'UserAdd',
  components: { PageHeader },
  data() {
    return {
      submitting: false,
      file: null,
      roles: [],
      form: {
        userName: '',
        password: '',
        nickName: '',
        realName: '',
        phone: '',
        email: '',
        description: '',
        photo: '',
        checkedRoles: []
      },
      rules: {
        userName: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
      }
    };
  },
  created() {
    this.loadRoles();
  },
  beforeDestroy() {
    if (this.form.photo?.startsWith('blob:')) URL.revokeObjectURL(this.form.photo);
  },
  methods: {
    async loadRoles() {
      try {
        const { roleList = [] } = await roleApi.listAllRoles();
        this.roles = roleList;
      } catch (error) {
        this.$message.error(error.message || '获取角色列表失败');
      }
    },
    handleCheckedRolesChange(value) {
      // 角色选择只维护已选 ID，避免依赖未定义的全选状态字段。
      this.form.checkedRoles = [...value];
    },
    fileChange(file) {
      if (file.size / 1024 / 1024 >= 2 || !['image/jpeg', 'image/png'].includes(file.raw.type)) {
        this.$message.error('请选择不超过 2MB 的 JPG 或 PNG 图片');
        return;
      }
      if (this.form.photo?.startsWith('blob:')) URL.revokeObjectURL(this.form.photo);
      this.file = file.raw;
      this.form.photo = URL.createObjectURL(file.raw);
    },
    async onSubmit() {
      const valid = await this.$refs.form.validate().catch(() => false);
      if (!valid) return;
      if (!this.file) {
        this.$message.warning('请选择头像文件');
        return;
      }
      const formData = new FormData();
      formData.append('file', this.file, this.file.name);
      ['userName', 'password', 'realName', 'nickName', 'email', 'phone', 'description'].forEach((key) =>
        formData.append(key, this.form[key])
      );
      this.form.checkedRoles.forEach((roleId) => formData.append('checkedRoles', roleId));

      this.submitting = true;
      try {
        await userApi.addUser(formData);
        this.$message.success('添加成功');
        await this.$store.dispatch('tags/closeCurrent', this.$route.fullPath);
        this.$router.replace({ name: 'userManager' });
      } catch (error) {
        this.$message.error(error.message || '添加用户失败');
      } finally {
        this.submitting = false;
      }
    },
    cancel() {
      this.$router.replace({ name: 'userManager' });
    }
  }
};
</script>

<style scoped>
.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px 30px;
}
.avatar-uploader {
  width: 120px;
  height: 120px;
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
}
.avatar {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.avatar-uploader-icon {
  line-height: 120px;
  font-size: 28px;
  color: #8c939d;
}
.upload-tip,
.role-summary {
  margin-top: 6px;
  color: #909399;
  font-size: 12px;
}
@media (max-width: 900px) {
  .form-grid {
    grid-template-columns: 1fr;
  }
}
</style>
