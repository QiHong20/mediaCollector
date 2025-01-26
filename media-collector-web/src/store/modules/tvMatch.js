const app = {
    namespaced: true,
    state: {
        title: "",
        tvId: "",
        visible: false,
        scraperType: null,

        resultList: [],
        /**
         * 当有服务端发来的列表时，是否需要连续匹配
         */
        needNext: false,


    },
    mutations: {
        show(state, {tvId, title, scraperType, needNext}) {
            console.log("show tvMatch")
            state.visible = true;
            state.title = title;
            state.tvId = tvId;
            if (scraperType) {
                state.scraperType = scraperType;
            }
            state.needNext = needNext;

        },
        hide(state) {
            console.log("hide tvMatch")
            state.visible = false;
            state.needNext = false;

            state.title = "";
            state.tvId = null;
            state.scraperType = null;
        },
        replaceResultList(state, resultList) {
            state.resultList.splice(0, 999999);
            if (resultList) {
                resultList.forEach(v => state.resultList.push(v));
            }
        },

    },
    actions: {
        show({commit}, {tvId, title, scraperType, resultList, needNext}) {
            commit('show', {tvId, title, scraperType, resultList});
            commit("replaceResultList", resultList);
        },
        hide({commit}) {
            commit('hide');
        },

    }
}


export default app
