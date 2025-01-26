import axios from "axios";

const app = {
    namespaced: true,
    state: {
        title: "",
        movieId: "",
        visible: false,
        scraperType: null,
        messageId: null,
        resultList: [],
        /**
         * 当有服务端发来的列表时，是否需要连续匹配
         */
        needNext: false,


    },
    mutations: {

        show(state, {movieId, title, scraperType, needNext, messageId}) {
            console.log("show movieMatch")
            state.visible = true;
            state.title = title;
            state.movieId = movieId;
            state.messageId = messageId;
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
            state.messageId = null;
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
        show({commit}, {movieId, title, scraperType, resultList, needNext, messageId}) {
            commit('show', {movieId, title, scraperType, resultList, messageId, needNext});
            commit("replaceResultList", resultList);
        },
        async hide({state, commit}) {
            //
            if (state.messageId) {
                await axios.post(`message/handled/${state.messageId}`)
            }
            commit('hide');
        },

    }
}


export default app
