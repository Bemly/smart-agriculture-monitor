<template>
  <svg
    class="brand-mark"
    :width="size"
    :height="size"
    viewBox="0 0 40 40"
    fill="none"
    xmlns="http://www.w3.org/2000/svg"
    aria-hidden="true"
  >
    <rect width="40" height="40" rx="12" :fill="light ? '#D9F99D' : '#16634D'" />
    <path
      d="M11 27.5V20.8L20 12L29 20.8V27.5H11Z"
      :stroke="light ? '#164E3F' : '#F0FDF4'"
      stroke-width="2"
      stroke-linejoin="round"
    />
    <path
      d="M20 27.5V20M20 22.5C16.8 22.5 15.2 20.5 15.2 17.5C18.3 17.5 20 19.4 20 22.5ZM20 20.5C20 17.5 21.8 15.6 24.8 15.6C24.8 18.6 23.1 20.5 20 20.5Z"
      :stroke="light ? '#164E3F' : '#D9F99D'"
      stroke-width="1.8"
      stroke-linecap="round"
      stroke-linejoin="round"
    />
  </svg>
</template>

<script>
export default {
  name: 'BrandMark',
  props: {
    size: { type: [Number, String], default: 40 },
    light: Boolean
  }
};
</script>
