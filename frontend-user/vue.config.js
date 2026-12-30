const { defineConfig } = require("@vue/cli-service");
const path = require("path");

const apiBaseUrl = process.env.VUE_APP_API_BASE_URL || "http://localhost:8080";
const wsPath = process.env.VUE_APP_WS_PATH || "/ws-chat";

module.exports = defineConfig({
  transpileDependencies: true,
  assetsDir: "static",
  publicPath: "/",
  devServer: {
    host: "0.0.0.0",
    port: 2107,
    allowedHosts: "all",
    client: {
      webSocketURL: "auto://0.0.0.0:0/ws",
      overlay: false,
    },
    proxy: {
      "/api": {
        target: apiBaseUrl,
        changeOrigin: true,
        pathRewrite: { "^/api": "" },
      },
      "/uploads": {
        target: apiBaseUrl,
        changeOrigin: true,
      },
      "/ws-chat": {
        target: apiBaseUrl,
        ws: true,
        changeOrigin: true,
        pathRewrite: { "^/ws-chat": wsPath },
      },
    },
  },
  chainWebpack: (config) => {
    config.resolve.alias.set("@", path.resolve(__dirname, "src"));
    config.plugin("define").tap((definitions) => {
      Object.assign(definitions[0], {
        __VUE_PROD_HYDRATION_MISMATCH_DETAILS__: "false",
        __VUE_OPTIONS_API__: "true",
        __VUE_PROD_DEVTOOLS__: "false",
      });
      return definitions;
    });
  },
});
