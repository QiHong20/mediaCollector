const app = {
    namespaced: true,
    state: {
        downloadTaskId: "",
        infoHash: "",
        visible: false,
    },
    mutations: {
        show(state, {downloadTaskId, infoHash}) {
            state.downloadTaskId = downloadTaskId;
            state.infoHash = infoHash;
            state.visible = true;
        },
        hide(state) {
            state.visible = false;
            state.downloadTaskId = null;
            state.infoHash = null;

        },
    },
    actions: {
        show({commit}, {downloadTaskId, infoHash}) {
            commit('show', {downloadTaskId, infoHash});
        },
        hide({commit}) {
            commit('hide');
        },
    }
}


export default app
