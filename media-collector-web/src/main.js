import Vue from 'vue'
import App from './App'
import router from './router'
import store from './store'
import './utils/axios-config'
// 引用element
import Element from 'element-ui'
// import 'element-ui/lib/theme-chalk/index.css'
import './styles/AppStyle.scss'
import './styles/EntityItem.scss'
import './styles/DownloadTask.scss'
import './styles/EntityTab.scss'
import './styles/Drawer.scss'
import './styles/AppHeader.scss'
import './styles/AppSearch.scss'
import './styles/Document.scss'
import './styles/Main.scss'
import './styles/EntityDetail.scss'
import './styles/MultipleSelectHeader.scss'
import './styles/IsSmallScreen.scss'
import './styles/EntityRecommend.scss'
import './styles/EntityBindCollection.scss'
import './styles/Profile.scss'


import Contextmenu from "vue-contextmenujs/dist/contextmenu.umd"
// 引入 i18n 语言包
import VueI18n from 'vue-i18n'
import loadLanguage from "./i18n"

import "video.js/dist/video-js.css";
import * as echarts from 'echarts';
import VueViewer from 'v-viewer'

import {CartoonEventBus, PageEventBus, PlayerEventBus} from './utils/ComponentEventBus';

import 'xe-utils'
import VXETable from 'vxe-table'

import './assets/font/iconfont.css'

import VueVirtualScroller from 'vue-virtual-scroller'

Vue.use(VueVirtualScroller)
// import 'vxe-table/lib/style.css'
VXETable.setup({
    pager: {
        size: null,
        autoHidden: false,
        perfect: true,
        pageSize: 10,
        pagerCount: 7,
        pageSizes: [10, 15, 20, 50, 100],
        layouts: ['PrevJump', 'PrevPage', 'Jump', 'PageCount', 'NextPage', 'NextJump', 'Sizes', 'Total']
    },
})
Vue.use(VXETable)

Vue.use(VueViewer, {
    defaultOptions: {
        zIndex: 9999
    }
})
Vue.prototype.$echarts = echarts
Vue.use(Contextmenu)
const languages = loadLanguage()

// 创建 i18n
Vue.use(VueI18n) // 新版本必须要这个，不知道为什么
const i18n = new VueI18n({
    locale: 'zh-CN', // 设置默认语言
    messages: languages, // 设置语言包
});

Vue.use(Element, {
    i18n: (key, value) => i18n.t(key, value)
})

Vue.config.productionTip = false

new Vue({
    router,
    store,
    i18n,
    render: h => h(App),
    beforeCreate() {
        console.debug("正在注入播放器总线", PlayerEventBus)
        Vue.prototype.$playerEvent = PlayerEventBus;
        console.debug("正在注入漫画播放器总线", PlayerEventBus)
        Vue.prototype.$viewerEvent = CartoonEventBus;
        console.debug("正在注入页面事件总线", PageEventBus)
        Vue.prototype.$pageEvent = PageEventBus;
    }
}).$mount('#app')

//添加打乱
Array.prototype.shuffle = function (num) {
    let array = this;
    let m = num ? (num > array.length ? array.length : num) : array.length,
        t, i;
    while (m) {
        i = Math.floor(Math.random() * m--);
        t = array[m];
        array[m] = array[i];
        array[i] = t;
    }
    return array;
}

