const app = {
    namespaced: true,
    state: {
        downloadTaskId: "",
        visible: false,
    },
    mutations: {
        show(state, {downloadTaskId}) {
            state.visible = true;
            state.downloadTaskId = downloadTaskId;
        },
        hide(state) {
            state.visible = false;
            state.downloadTaskId = null;

        },
    },
    actions: {
        show({commit}, {downloadTaskId}) {
            commit('show', {downloadTaskId});
        },
        hide({commit}) {
            commit('hide');
        },
    }
}


export default app
