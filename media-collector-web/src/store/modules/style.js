const user = {
    namespaced: true,
    state: {
        background: "default"
    },

    mutations: {
        SET_BACKGROUND: (state, background) => {
            // localStorage.setItem("token", JSON.stringify(token));
            state.background = background;
        },
    },

    actions: {

        setBackground({commit}, background) {
            commit("SET_BACKGROUND", background)
        },

    },
};

export default user;
