<template>
  <header class="page-header">
    <div class="page-heading">
      <span class="page-icon"><i :class="icon"></i></span>
      <div>
        <div class="page-eyebrow">AGRICULTURE WORKSPACE</div>
        <div class="page-title-row">
          <h1>{{ title }}</h1>
          <span v-if="subtitle" class="page-subtitle">{{ subtitle }}</span>
        </div>
      </div>
    </div>
    <div class="page-actions"><slot name="actions" /></div>
  </header>
</template>

<script>
export default {
  name: 'PageHeader',
  props: {
    title: { type: String, required: true },
    subtitle: String,
    icon: { type: String, default: 'el-icon-document' }
  }
};
</script>

<style scoped>
.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 20px;
}

.page-heading {
  display: flex;
  min-width: 0;
  align-items: center;
  gap: 13px;
}

.page-icon {
  display: flex;
  width: 44px;
  height: 44px;
  flex: 0 0 auto;
  align-items: center;
  justify-content: center;
  border: 1px solid #dbe9e1;
  border-radius: 12px;
  color: var(--color-primary);
  background: #eaf4ee;
  font-size: 20px;
}

.page-eyebrow {
  margin-bottom: 4px;
  color: #90a198;
  font-size: 8px;
  font-weight: 600;
  letter-spacing: 0.16em;
}

.page-title-row {
  display: flex;
  align-items: baseline;
  gap: 12px;
}

.page-title-row h1 {
  color: #1d3b30;
  font-size: 23px;
  font-weight: 650;
  letter-spacing: -0.02em;
}

.page-subtitle {
  color: #8b9b93;
  font-size: 12px;
}

.page-actions {
  display: flex;
  flex: 0 0 auto;
  align-items: center;
}

@media (max-width: 600px) {
  .page-header {
    align-items: flex-start;
  }

  .page-title-row {
    flex-direction: column;
    gap: 3px;
  }

  .page-title-row h1 {
    font-size: 20px;
  }

  .page-icon {
    width: 40px;
    height: 40px;
  }
}
</style>
