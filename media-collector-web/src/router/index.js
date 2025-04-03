import Vue from 'vue'
import Router from 'vue-router'
import Store from '../store/index'


Vue.use(Router)


export const constantRouterMap = [
    {
        path: '/',
        // component: Layout,
        redirect: '/main',
        meta: {
            keepAlive: false
        },
        // name: '主页',
        // hidden: true,
        // children: [{
        //     path: 'dashboard',
        //     name: '总览',
        //     component: () => import('@/components/LandingPage')
        // }]
    },
    {
        path: '/main',
        name: 'main',
        component: () => import('@/views/main/Index'),
        meta: {
            keepAlive: true
        },
        children: [
            {
                path: 'download',
                name: 'download',
                component: () => import('@/views/main/DownloadTask'),
                meta: {
                    keepAlive: false
                }
            },
            {
                path: 'profile',
                name: 'profile',
                component: () => import('@/views/main/Profile'),
                meta: {
                    keepAlive: true
                }
            },
            {
                path: 'viewLog',
                name: 'viewLog',
                component: () => import('@/views/main/ViewLog'),
                meta: {
                    keepAlive: false
                }
            },
            {
                path: 'clearRepeatMovie',
                name: 'clearRepeatMovie',
                component: () => import('@/views/main/movie/ClearMovieRepeatTab'),
                meta: {
                    keepAlive: true
                }
            },
            {
                path: 'search',
                name: 'search',
                component: () => import('@/views/main/SearchPage'),
                meta: {
                    keepAlive: true
                }
            },
            {
                path: 'index',
                name: 'index',
                component: () => import('@/views/main/MovieEntry'),
                meta: {
                    keepAlive: true
                }
            },
            {
                path: 'movieDetail',
                name: 'movieDetail',
                component: () => import('@/views/main/movie/MovieDetail'),
                meta: {
                    keepAlive: false
                }
            },
            {
                path: 'collectionDetail',
                name: 'collectionDetail',
                component: () => import('@/views/main/collection/CollectionDetail'),
                meta: {
                    keepAlive: false
                }
            },
            {
                path: 'cartoon',
                name: 'cartoon',
                component: () => import('@/views/main/CartoonEntry'),
                meta: {
                    keepAlive: true
                }
            },
            {
                path: 'cartoonDetail',
                name: 'cartoonDetail',
                component: () => import('@/views/main/cartoon/CartoonDetail'),
                meta: {
                    keepAlive: false
                }
            },
            {
                path: 'onlineCartoonDetail',
                name: 'onlineCartoonDetail',
                component: () => import('@/views/main/cartoon/OnlineCartoonDetail'),
                meta: {
                    keepAlive: false
                }
            },
            {
                path: 'tv',
                name: 'tv',
                component: () => import('@/views/main/TvEntry'),
                meta: {
                    keepAlive: true
                }
            },
            {
                path: 'tvDetail',
                name: 'tvDetail',
                component: () => import('@/views/main/tv/TvDetail'),
                meta: {
                    keepAlive: false
                }
            },
            {
                path: 'tvSeasonDetail',
                name: 'tvSeasonDetail',
                component: () => import('@/views/main/tv/TvSeasonDetail'),
                meta: {
                    keepAlive: false
                }
            },
            {
                path: 'tvEpisodeDetail',
                name: 'tvEpisodeDetail',
                component: () => import('@/views/main/tv/TvEpisodeDetail'),
                meta: {
                    keepAlive: false
                }
            },
            {
                path: 'music',
                name: 'music',
                component: () => import('@/views/main/MusicEntry'),
                meta: {
                    keepAlive: true
                }
            },
        ]
    },
    {
        path: '/config',
        name: 'config',
        component: () => import('@/views/main/Config'),
        meta: {
            keepAlive: false
        },
        children: [
            {
                path: 'index',
                name: 'index',
                component: () => import('@/views/main/config/Normal'),
                meta: {
                    keepAlive: false
                }
            },
            {
                path: 'report',
                name: 'report',
                component: () => import('@/views/main/config/Report'),
                meta: {
                    keepAlive: false
                }
            },
            {
                path: 'proxy',
                name: 'proxy',
                component: () => import('@/views/main/config/Proxy'),
                meta: {
                    keepAlive: false
                }
            },
            {
                path: 'scraper',
                name: 'scraper',
                component: () => import('@/views/main/config/Scraper'),
                meta: {
                    keepAlive: false
                }
            },
            {
                path: 'library',
                name: 'library',
                component: () => import('@/views/main/config/Library'),
                meta: {
                    keepAlive: false
                }
            },
            {
                path: 'baidu',
                name: 'baidu',
                component: () => import('@/views/main/config/Baidu'),
                meta: {
                    keepAlive: false
                }
            },
            {
                path: 'share',
                name: 'share',
                component: () => import('@/views/main/config/Share'),
                meta: {
                    keepAlive: false
                }
            },
            {
                path: 'ddns',
                name: 'ddns',
                component: () => import('@/views/main/config/Ddns'),
                meta: {
                    keepAlive: false
                }
            },
            {
                path: 'test',
                name: 'test',
                component: () => import('@/views/main/config/Test'),
                meta: {
                    keepAlive: false
                }
            },
        ]
    },
    // {
    //     path: '/login',
    //     component: () => import('@/views/login'),
    //     hidden: true
    // }, {
    //     path: '*',
    //     component: () => import('@/views/404'),
    //     hidden: true
    // }
]


const createRouter = () => new Router({
    scrollBehavior: () => ({y: 0}),
    routes: constantRouterMap
})

export function resetRouter() {
    const newRouter = createRouter()
    router.matcher = newRouter.matcher
}

const router = createRouter()
router.beforeEach((to, from, next) => {
    console.debug('前置路由守卫', to, from)
    // if (to.query.libraryId) {
    //     Store.commit("app/SELECT_LIBRARY", parseInt(to.query.libraryId));
    // }
    Store.dispatch("multipleSelectHeader/unselectAll");
    next()
})
// # 后置路由守卫
router.afterEach((to, from) => {
    console.debug('后置路由守卫', to, from)
})
export default router
