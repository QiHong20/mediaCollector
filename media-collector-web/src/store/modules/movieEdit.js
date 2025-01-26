const app = {
    namespaced: true,
    state: {
        movieId: "",
        visible: false,
        movieIdList: [],
    },
    mutations: {
        show(state, {movieId, movieIdList}) {
            console.log("show movieEdit")
            state.visible = true;
            state.movieId = movieId;
            state.movieIdList.splice(0, 999999);
            if (movieIdList) {
                movieIdList.forEach(v => state.movieIdList.push(v));
            }
        },
        hide(state) {
            console.log("hide movieEdit")
            state.visible = false;
            state.movieId = null;
            state.movieIdList.splice(0, 999999);
        },
    },
    actions: {
        show({commit}, {movieId, movieIdList}) {
            commit('show', {movieId, movieIdList});
        },
        hide({commit}) {
            commit('hide');
        },
    }
}


export default app
