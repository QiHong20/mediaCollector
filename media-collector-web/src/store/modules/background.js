const app = {
    namespaced: true,
    state: {
        backgroundSrc: null,
    },
    mutations: {
        CHANGE_BACKGROUND: (state, backgroundSrc) => {
            state.backgroundSrc = backgroundSrc;
        },
    },
    actions: {
        changeBackground({commit}, src) {
            console.debug("changeBackground", src);
            commit('CHANGE_BACKGROUND', src);
        },

    }
}


export default app
