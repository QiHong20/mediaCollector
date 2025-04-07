const app = {
    namespaced: true,
    state: {
        visible: false,
    },
    mutations: {
        show(state) {
            state.visible = true;
        },
        hide(state) {
            state.visible = false;
        },
    },
    actions: {
        show({commit}) {
            commit('show');
        },
        hide({commit}) {
            commit('hide');
        },
    }
}


export default app
