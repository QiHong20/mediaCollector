const app = {
    namespaced: true,
    state: {
        collectionId: "",
        visible: false,
        doneFun: null,
    },
    mutations: {
        show(state, {collectionId, doneFun}) {
            console.log("show movieEdit")
            state.visible = true;
            state.collectionId = collectionId;
            state.doneFun = doneFun;
        },
        hide(state) {
            console.log("hide movieEdit")
            state.visible = false;
            state.collectionId = null;
            state.doneFun = null;
        },
        done(state) {
            if (state.doneFun) {
                state.doneFun();
                state.doneFun = null;
            }
        },
    },
    actions: {
        show({commit}, {collectionId, doneFun}) {
            commit('show', {collectionId, doneFun});
        },
        hide({commit}) {
            commit('hide');
        },
        done({commit}) {
            commit('done');
            commit("hide")
        },

    }
}


export default app
