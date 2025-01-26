const app = {
    namespaced: true,
    state: {
        actorId: "",
        visible: false,
    },
    mutations: {
        show(state, {actorId}) {
            console.log("show actorEdit")
            state.visible = true;
            state.actorId = actorId;

        },
        hide(state) {
            console.log("hide actorEdit")
            state.visible = false;
            state.actorId = null;
        },
    },
    actions: {
        show({commit}, {actorId}) {
            commit('show', {actorId});
        },
        hide({commit}) {
            commit('hide');
        },
    }
}


export default app
