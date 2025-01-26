const {defineConfig} = require('@vue/cli-service')
module.exports = defineConfig({
    transpileDependencies: true,
    lintOnSave: false,
    devServer: {
        // before(app) {
        //     app.use((req, res, next) => {
        //         res.setHeader('Access-Control-Allow-Origin', '*');
        //         res.setHeader('Access-Control-Allow-Methods', '*');
        //         res.setHeader('Access-Control-Allow-Headers', '*');
        //         next();
        //     });
        // },
        allowedHosts: 'all',
        headers: {
            'Access-Control-Allow-Origin': '*',
            'Access-Control-Allow-Methods': '*',
            'X-foo': 'bar',
            'Access-Control-Allow-Headers': '*'
        },
        hot: true,//热更新
        open: true,//自动打开浏览器
        // host: "local-ip",
        host: "::",
        // disableHostCheck: true,
        port: 8081,
        client: {
            overlay: false,
        },
        // host: "127.0.0.1",
        proxy: {
            "/api": {
                // target: "http://127.0.0.1:9096/api", //要跨域的域名 目标地址
                target: "http://127.0.0.1:9099/api", //要跨域的域名 目标地址
                // target: "http://172.21.239.85:9099/api", //要跨域的域名 目标地址
                // target: "http://192.168.1.53:9090/api", //要跨域的域名 目标地址
                // target: "http://media.nnaass.top:9096/api", //要跨域的域名 目标地址
                changeOrigin: true, //是否开启跨域  是否更改源路径
                ws: true,
                pathRewrite: {
                    "^/api": "", // /api/ / 凡是/api开头的地址都可以跨域
                }
            },
        }
    },
})
