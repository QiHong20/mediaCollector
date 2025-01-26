const app = {
    namespaced: true,
    state: {
        cartoonId: null,
        visible: false,
    },
    mutations: {

        show(state, {cartoonId,}) {
            console.log("show movieFileInfo")
            state.visible = true;
            state.cartoonId = cartoonId;
        },
        hide(state) {
            console.log("hide movieFileInfo")
            state.visible = false;
            state.cartoonId = null;
        },


    },
    actions: {
        show({commit}, {cartoonId}) {
            commit('show', {cartoonId});

        },
        hide({commit}) {
            commit('hide');
        },

    }
}


export default app
