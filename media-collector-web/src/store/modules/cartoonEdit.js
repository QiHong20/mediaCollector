const cartoonEdit = {
    namespaced: true,
    state: {
        cartoonId: "",
        visible: false,
        cartoonIdList: [],
    },
    mutations: {

        show(state, {cartoonId, cartoonIdList}) {
            console.log("show cartoonEdit")
            state.visible = true;
            state.cartoonId = cartoonId;
            state.cartoonIdList.splice(0, 999999);
            if (cartoonIdList) {
                cartoonIdList.forEach(v => state.cartoonIdList.push(v));
            }
        },
        hide(state) {
            console.log("hide cartoonEdit")
            state.visible = false;
            state.cartoonId = null;
            state.cartoonIdList.splice(0, 999999);
        },


    },
    actions: {
        show({commit}, {cartoonId, cartoonIdList}) {
            commit('show', {cartoonId, cartoonIdList});

        },
        hide({commit}) {
            commit('hide');
        },

    }
}


export default cartoonEdit
