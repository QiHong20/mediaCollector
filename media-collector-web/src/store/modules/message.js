const app = {
    namespaced: true,
    state: {
        title: "",
        movieId: "",
        visible: false,
        scraperType: null,
        /**
         * 消息列表
         */
        messageList: [],
        resultList: [],
        /**
         * 当有服务端发来的列表时，是否需要连续匹配
         */
        needNext: false,


    },
    mutations: {
        addMessageList(state, messageItem) {
            state.messageList.push(messageItem);
        },
        deleteMessage(state, messageId) {
            let index = state.messageList.findIndex(v => v.messageId === messageId)
            if (index >= 0) {
                state.messageList.splice(index, 1);
            }
        },
        show(state, {movieId, title, scraperType, needNext}) {
            console.log("show movieMatch")
            state.visible = true;
            state.title = title;
            state.movieId = movieId;
            if (scraperType) {
                state.scraperType = scraperType;
            }
            state.needNext = needNext;
        },
        hide(state) {
            console.log("hide movieMatch")
            state.visible = false;
            state.needNext = false;

            state.title = "";
            state.movieId = null;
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
        show({commit}, {movieId, title, scraperType, resultList, needNext}) {
            commit('show', {movieId, title, scraperType, resultList});
            commit("replaceResultList", resultList);
        },
        hide({commit}) {
            commit('hide');
        },

    }
}


export default app
