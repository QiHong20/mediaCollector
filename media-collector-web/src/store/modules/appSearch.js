import {debounce} from "throttle-debounce";
import axios from "axios";

async function _search({state, commit}, {keyword, type, libraryId}) {

    console.debug("appSearchaxiosAbortController", state.axiosAbortController, {state, commit}, {
        keyword,
        type,
        libraryId
    });
    if (!state.axiosAbortController.signal.aborted) {
        state.axiosAbortController.abort();
    }
    state.axiosAbortController = new AbortController()
    if (!keyword) {
        return;
    }
    //调用接口
    let searchResult = (await axios.post('/library/searchAll', {
        keyword,
        type,
        libraryId
    }, {signal: state.axiosAbortController.signal})).data;
    console.debug("data is ", searchResult);
    //发布结果
    commit('searchResult', {searchResult});
}

let searchDebounce = debounce(700, ({state, commit}, {keyword, type, libraryId}) => {
    _search({state, commit}, {keyword, type, libraryId});
}, {atBegin: false});
const app = {
    namespaced: true,
    state: {
        //搜索文字
        keyword: null,
        isSearching: false,
        type: null,
        libraryId: null,
        searchResult: [],
        axiosAbortController: new AbortController(),

    },
    mutations: {
        search(state, {keyword, type, libraryId}) {
            console.debug("search", {keyword, type, libraryId})
            //调用搜索接口
            if (!keyword) {
                //清除数据
                state.isSearching = false;
                state.keyword = keyword;
                state.searchResult = []
                return;
            }
            state.keyword = keyword;
            state.type = type;
            state.libraryId = libraryId;
            state.isSearching = true
            state.searchResult = []
        },
        searchResult(state, {searchResult}) {
            console.debug("searchResult", searchResult)
            state.searchResult = searchResult;
            state.isSearching = false;
        },
        clear(state) {
            state.isSearching = false;
            state.keyword = "";
            state.type = null;
            state.libraryId = null;
            state.searchResult = []
        },
    },
    actions: {
        /**
         * 搜索方法
         * @param commit
         * @param state
         * @param keyword 关键词
         * @param type 类型
         * @param libraryId 类型
         */
        async search({state, commit}, {keyword, type, libraryId}) {
            commit('search', {keyword, type, libraryId});
            searchDebounce({state, commit}, {keyword, type, libraryId})
        },

    }
}
export default app
