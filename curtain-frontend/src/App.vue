<template>
  <router-view />
</template>

<script setup>
/**
 * 根组件
 * 仅作为路由视图的容器
 */
</script>

<style>
/* 全局基础样式 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body, #app {
  height: 100%;
  font-family: 'Microsoft YaHei', 'PingFang SC', 'Helvetica Neue', Arial, sans-serif;
}

/* 自定义主题色 - 专业蓝色系 */
:root {
  --primary-color: #2d8cf0;
  --primary-dark: #1a6fc4;
  --primary-light: #e8f4ff;
  --sidebar-bg: #1d2b3a;
  --sidebar-active: #2d8cf0;
  --header-bg: #ffffff;
  --body-bg: #f0f2f5;
  --success-color: #19be6b;
  --warning-color: #e6a23c;
  --danger-color: #f56c6c;
  --text-primary: #303133;
  --text-regular: #606266;
  --text-secondary: #909399;
  --border-color: #dcdfe6;
}

/* 覆盖 Element Plus 主题色 */
.el-button--primary {
  --el-button-bg-color: #2d8cf0;
  --el-button-border-color: #2d8cf0;
  --el-button-hover-bg-color: #4da3f7;
  --el-button-hover-border-color: #4da3f7;
  --el-button-active-bg-color: #1a6fc4;
  --el-button-active-border-color: #1a6fc4;
}

/* 滚动条样式 */
::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}
::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 3px;
}
::-webkit-scrollbar-track {
  background: transparent;
}
</style>
