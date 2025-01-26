const app = {
    namespaced: true,
    state: {
        tvEpisodeId: "",
        visible: false,
        tvEpisodeIdList: [],
    },
    mutations: {
        show(state, {tvEpisodeId, tvEpisodeIdList}) {
            console.log("show tvEpisodeEdit")
            state.visible = true;
            state.tvEpisodeId = tvEpisodeId;
            state.tvEpisodeIdList.splice(0, 999999);
            if (tvEpisodeIdList) {
                tvEpisodeIdList.forEach(v => state.tvEpisodeIdList.push(v));
            }
        },
        hide(state) {
            console.log("hide tvEpisodeEdit")
            state.visible = false;
            state.tvEpisodeId = null;
            state.tvEpisodeIdList.splice(0, 999999);
        },
    },
    actions: {
        show({commit}, {tvEpisodeId, tvEpisodeIdList}) {
            commit('show', {tvEpisodeId, tvEpisodeIdList});
        },
        hide({commit}) {
            commit('hide');
        },
    }
}


export default app
