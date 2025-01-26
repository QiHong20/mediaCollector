const app = {
    namespaced: true,
    state: {
        selectedIdList: [],
        selectedEntityList: [],
        /**
         * 类型 1 电影 2 漫画  22 漫画页 3 电视剧
         */
        type: null,
    },
    mutations: {

        UNSELECT_ALL: (state) => {
            state.type = null;
            state.selectedIdList.splice(0, 99999999)
            state.selectedEntityList.splice(0, 99999999)
        },
        SELECT: (state, {entity, isToggle}) => {
            if (!state.type) {
                state.type = entity.libraryType;
            } else {
                if (entity.libraryType !== state.type) {
                    return;
                }
            }

            if (state.selectedIdList.indexOf(entity.id) >= 0) {
                if (isToggle) {
                    state.selectedIdList.splice(state.selectedIdList.indexOf(entity.id), 1);
                }
            } else {
                state.selectedIdList.push(entity.id)
            }
            let start = state.selectedEntityList.findIndex(v => v.id === entity.id);

            if (start >= 0) {
                if (isToggle) {
                    state.selectedEntityList.splice(start, 1);
                }
            } else {
                state.selectedEntityList.push(entity);
            }

            if (state.selectedIdList.length <= 0) {
                state.type = null
            }
        },

    },
    actions: {
        /**
         *
         * @param commit
         * @param entity 实体对象数据
         * @param isToggle 是否翻转
         */
        select({commit}, {entity, isToggle = true}) {
            console.debug("select", entity);
            commit('SELECT', {entity, isToggle});
        },
        unselectAll({commit}) {
            console.debug("unselectAll");
            commit('UNSELECT_ALL');
        },


    }
}


export default app
