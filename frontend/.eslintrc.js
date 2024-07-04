// Vue 2 模板与脚本共用基础规则，测试环境开放 Jest 全局变量。
module.exports = {
  root: true,
  env: {
    browser: true,
    node: true,
    es2020: true,
    jest: true
  },
  extends: ['eslint:recommended', 'plugin:vue/essential'],
  parserOptions: {
    ecmaVersion: 2020,
    sourceType: 'module'
  },
  plugins: ['vue'],
  rules: {
    'no-console': 'warn',
    'no-unused-vars': 'error',
    'vue/multi-word-component-names': 'off'
  }
};
