/**
 * axios配置
 */
import Vue from 'vue';
// import VueAxios from 'vue-axios';
import axios from 'axios';
import store from '../store';
import {Message} from 'element-ui';
import {UAParser} from 'ua-parser-js';


// Vue.use(VueAxios, axios);

Vue.http = Vue.prototype.$http = axios

// 设置统一的url
// axios.defaults.baseURL = process.env.VUE_APP_API_BASE_URL;
axios.defaults.baseURL = "/api"
let imageRequest = axios.create();
imageRequest.defaults.baseURL = "/api"
let requestInterceptor = (config) => {
    // 添加token到header
    let token = store.state.user.token
    if (token) {
        config.headers.common['Authorization'] = token;
    }
    const result = UAParser(navigator.userAgent);
    config.headers.common['platform'] = result.browser.name;
    config.headers.common['os'] = result.os.name;
    config.headers.common['deviceName'] = result.browser.name;

    return config;
}
/* 请求拦截器 */
axios.interceptors.request.use(requestInterceptor, function (error) {
    return Promise.reject(error);
});
/* 请求拦截器 */
imageRequest.interceptors.request.use(requestInterceptor, function (error) {
    return Promise.reject(error);
});
/* 响应拦截器 */
axios.interceptors.response.use((response) => {
    if (response.headers["authorization"]) {
        store.dispatch("user/setToken", response.headers["authorization"]);
    }

    // 对响应数据做点什么
    if (response.data.code !== 0) {
        console.debug(`接口错误【${response.request.responseURL}】，message, response.data.message`);
        //重新登陆
        if (response.data.code === 403) {
            tokenExpired();
            return;
        }
        console.debug('请求异常', response.data);
        Message.error(response.data.msg || '获取数据失败');
        return Promise.reject(new Error(response.data.msg));

    } else {
        return Promise.resolve(response.data);
    }
}, (error) => {
    return Promise.reject(error);
});

axios.imageRequest = imageRequest;

/**
 * 跳转到登录页面
 */
function tokenExpired() {
    store.dispatch('user/removeToken')
}
