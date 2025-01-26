const app = {
    namespaced: true,
    state: {
        collectionId: null,
        visible: false,
        libraryId: null,
        entityIdList: [],
    },
    mutations: {
        show(state, {libraryId, entityIdList}) {
            console.log("show entityBindCollection", {libraryId, entityIdList})
            state.visible = true;
            state.libraryId = libraryId;
            state.entityIdList.splice(0, 999999);
            if (entityIdList) {
                entityIdList.forEach(v => state.entityIdList.push(v));
            }
        },
        hide(state) {
            console.log("hide entityBindCollection")
            state.visible = false;
            state.movieId = null;
            state.entityIdList.splice(0, 999999);
        },
    },
    actions: {
        show({commit}, {libraryId, entityIdList}) {
            commit('show', {libraryId, entityIdList});
        },
        hide({commit}) {
            commit('hide');
        },
    }
}


export default app
