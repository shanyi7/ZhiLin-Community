const { defineConfig } = require('@vue/cli-service')
const path = require('path')

const apiBaseUrl = process.env.VUE_APP_API_BASE_URL || 'http://localhost:8080'

module.exports = defineConfig({
  transpileDependencies: true,
  assetsDir: 'static',
  publicPath: '/',
  devServer: {
    host: '0.0.0.0',
    port: 4869,
    allowedHosts: 'all',
    client: {
      webSocketURL: 'auto://0.0.0.0:0/ws',
      overlay: false
    },
    proxy: {
      '/api': {
        target: apiBaseUrl,
        changeOrigin: true,
        pathRewrite: { '^/api': '' }
      },
      '/uploads': {
        target: apiBaseUrl,
        changeOrigin: true
      }
    }
  },
  chainWebpack: config => {
    config.resolve.alias.set('@', path.resolve(__dirname, 'src'))
    config.plugin('define').tap(definitions => {
      Object.assign(definitions[0], {
        __VUE_PROD_HYDRATION_MISMATCH_DETAILS__: 'false',
        __VUE_OPTIONS_API__: 'true',
        __VUE_PROD_DEVTOOLS__: 'false'
      })
      return definitions
    })
  }
})
