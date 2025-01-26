const app = {
    namespaced: true,
    state: {
        movieId: null,
        visible: false,
        tvId: null,
        tvSeasonId: null,
        movieFileId: null
    },
    mutations: {

        show(state, {movieId, tvId, tvSeasonId, movieFileId}) {
            console.log("show movieFileInfo")
            state.visible = true;
            state.movieId = movieId;
            state.tvId = tvId;
            state.tvSeasonId = tvSeasonId;
            state.movieFileId = movieFileId;
        },
        hide(state) {
            console.log("hide movieFileInfo")
            state.visible = false;
            state.movieId = null;
            state.tvId = null;
            state.tvSeasonId = null;
            state.movieFileId = null;
        },


    },
    actions: {
        show({commit}, {movieId, tvId, tvSeasonId, movieFileId}) {
            commit('show', {movieId, tvId, tvSeasonId, movieFileId});

        },
        hide({commit}) {
            commit('hide');
        },

    }
}


export default app
