import axios from "axios";
import router from "@/router";


const app = {
    namespaced: true,
    state: {
        //域名列表
        domainList: [],
        // 当前打开的库
        libraryList: [],
        //当前的库
        libraryId: null,
        //电视剧当前的库
        tvLibraryId: null,
        //电影当前的库
        movieLibraryId: null,
        //漫画当前的库
        cartoonLibraryId: null,
        //左边库
        isCollapse: false,
        //当前的库信息
        currentLibrary: {id: null, name: null, type: null, typeName: null, posterRate: undefined},
    },
    mutations: {
        drawerToggle(state) {
            state.isCollapse = !state.isCollapse
            console.debug("state.isCollapse=========", state.isCollapse);
        },
        /**
         *
         * @param state
         * @param libraryId 库id
         * @param autoNav 自动导航
         * @constructor
         */
        SELECT_LIBRARY: (state, {libraryId, autoNav}) => {
            if (state.libraryList.length <= 0) {
                return;
            }
            //选择第一个
            if (!libraryId) {
                libraryId = state.libraryId ? state.libraryId : (localStorage.getItem("libraryId") ? parseInt(localStorage.getItem("libraryId")) : null)
            }
            console.debug("正在SELECT_LIBRARY2 libraryId", libraryId, state)
            let findIndex = state.libraryList.findIndex(v => v.id === libraryId);
            if (findIndex < 0) {
                state.libraryId = state.libraryList[0].id;
                state.currentLibrary = Object.assign(state.currentLibrary, state.libraryList[0]);
            } else {
                state.libraryId = state.libraryList[findIndex].id
                state.currentLibrary = Object.assign(state.currentLibrary, state.libraryList[findIndex]);
            }
            switch (state.currentLibrary.type) {
                case 1:
                    state.movieLibraryId = state.libraryId
                    break;
                case 2:
                    state.cartoonLibraryId = state.libraryId
                    break;
                case 3:
                    state.tvLibraryId = state.libraryId
                    break;
            }
            console.log("state.currentLibrary", state.currentLibrary);

            if (autoNav) {
                if (state.currentLibrary.type === 1) {
                    router.push({
                        path: "/main/index",

                    });
                } else if (state.currentLibrary.type === 2) {
                    router.push({
                        path: "/main/cartoon",
                    });
                } else if (state.currentLibrary.type === 3) {
                    router.push({
                        path: "/main/tv",
                    });
                } else if (state.currentLibrary.type === 4) {
                    router.push({
                        path: "/main/music",
                    });
                }
            }

            console.debug("SELECT_LIBRARY完成", libraryId, state.currentLibrary, state.libraryList)

            localStorage.setItem("libraryId", state.libraryId);

        },

        LIBRARY_INIT: (state, libraryList) => {
            state.libraryList.splice(0, 999999);
            libraryList.forEach(v => state.libraryList.push(v))
            console.log("libraryList", libraryList);
        },

        SET_DOMAIN_LIST: (state, domainList) => {
            state.domainList.splice(0, 99999)
            domainList.forEach(v => {
                state.domainList.push(v);
            })
        },
    },
    actions: {
        /**
         * 登录成功调用初始化库
         */
        async init({state, commit, dispatch},) {
            let res = await axios.get('/library/list')
            commit("LIBRARY_INIT", res.data);
            // let route = router.currentRoute;
            commit("SELECT_LIBRARY", {libraryId: null, autoNav: true})
        },
        /**
         * 选择库
         */
        selectLibrary({state, commit, dispatch}, {libraryId, autoNav = true}) {
            console.debug("selectLibraryFun", libraryId)
            if (!libraryId) {
                return;
            }
            dispatch("multipleSelectHeader/unselectAll", null, {root: true});
            commit("SELECT_LIBRARY", {libraryId, autoNav});

        },
        async getDomainList({commit, dispatch},) {
            let res = await axios.post('/resource/network/domain', {href: window.location.href})
            console.debug("getDomainList", res);
            //判断code定时重试
            //未开启
            if (res.data.status === 0) {

            }
            //全部获取
            else if (res.data.status === 1) {
                commit('SET_DOMAIN_LIST', res.data.domainList);
            }
            //生成不完全
            else if (res.data.status === 2) {
                setTimeout(() => dispatch("getDomainList"), 5000);
                commit('SET_DOMAIN_LIST', res.data.domainList);
            }
        },


    }
}

export default app
