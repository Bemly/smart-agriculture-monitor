<template>
  <ErrorState code="403" title="暂无访问权限" description="当前账号无权访问此页面，请联系管理员分配权限。" />
</template>

<script>
import ErrorState from '@/components/ErrorState.vue';

export default {
  name: 'Forbidden',
  components: { ErrorState }
};
</script>
