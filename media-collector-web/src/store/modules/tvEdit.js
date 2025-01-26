const tvEdit = {
    namespaced: true,
    state: {
        tvId: "",
        visible: false,
        tvIdList: [],
    },
    mutations: {

        show(state, {tvId, tvIdList}) {
            console.log("show tvEdit")
            state.visible = true;
            state.tvId = tvId;
            state.tvIdList.splice(0, 999999);
            if (tvIdList) {
                tvIdList.forEach(v => state.tvIdList.push(v));
            }
        },
        hide(state) {
            console.log("hide tvEdit")
            state.visible = false;
            state.tvId = null;
            state.tvIdList.splice(0, 999999);
        },


    },
    actions: {
        show({commit}, {tvId, tvIdList}) {
            commit('show', {tvId, tvIdList});

        },
        hide({commit}) {
            commit('hide');
        },

    }
}


export default tvEdit
