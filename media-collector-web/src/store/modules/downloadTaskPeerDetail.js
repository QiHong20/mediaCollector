const app = {
    namespaced: true,
    state: {
        downloadTaskId: "",
        ip: "",
        port: null,
        visible: false,
    },
    mutations: {
        show(state, {downloadTaskId, ip, port}) {
            state.visible = true;
            state.downloadTaskId = downloadTaskId;
            state.ip = ip;
            state.port = port;
        },
        hide(state) {
            state.visible = false;
            state.downloadTaskId = null;
            state.ip = null;
            state.port = null;
        },
    },
    actions: {
        show({commit}, {downloadTaskId, ip, port}) {
            commit('show', {downloadTaskId, ip, port});
        },
        hide({commit}) {
            commit('hide');
        },
    }
}


export default app
