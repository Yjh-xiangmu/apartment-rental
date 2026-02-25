<template>
  <router-view />
</template>

<style>
/* 这里的样式是全局兜底的 */
body, html {
  margin: 0;
  padding: 0;
  height: 100%;
  width: 100%;
  /* 引入莫兰迪奶油背景色，确保整个网页没有白边 */
  background-color: #fffdf5;
  font-family: "Helvetica Neue", Helvetica, "PingFang SC", "Microsoft YaHei", Arial, sans-serif;
  color: #4a5c3a; /* 全局深绿文字 */
}
#app {
  height: 100%;
}
</style>