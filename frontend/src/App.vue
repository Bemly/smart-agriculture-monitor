<template>
  <div id="app">
    <router-view />
  </div>
</template>

<style>
/* 全局仅保留基础布局和权限禁用态，页面样式由组件自行隔离。 */
@import './assets/css/main.css';
@import './assets/css/color-dark.css';

.permission-disabled {
  opacity: 0.5;
  cursor: not-allowed !important;
}
</style>
