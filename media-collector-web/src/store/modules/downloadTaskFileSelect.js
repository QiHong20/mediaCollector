const app = {
    namespaced: true,
    state: {
        downloadTaskId: "",
        visible: false,
    },
    mutations: {
        show(state, {downloadTaskId}) {
            console.log("show downloadTaskFileSelect")
            state.visible = true;
            state.downloadTaskId = downloadTaskId;
        },
        hide(state) {
            console.log("hide downloadTaskFileSelect")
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
