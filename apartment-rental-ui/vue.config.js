const { defineConfig } = require('@vue/cli-service')
module.exports = defineConfig({
  transpileDependencies: true,
  lintOnSave: false,
  devServer: {
    port: 8081,
    client: {
      overlay: false,
    },
    proxy: {
      // 1. 接口转发
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        pathRewrite: {
          '^/api': ''
        }
      },
      // 2. 🔴 新增：图片资源转发
      // 意思就是：前端找 /images/xxx，自动转发给 http://localhost:8080/images/xxx
      '/images': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})