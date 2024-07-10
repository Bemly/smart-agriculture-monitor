<template>
  <ErrorState code="404" title="页面似乎走丢了" description="您访问的页面不存在，或已被移动到其他位置。" />
</template>

<script>
import ErrorState from '@/components/ErrorState.vue';

export default {
  name: 'NotFound',
  components: { ErrorState }
};
</script>
