const systemLog = {
    namespaced: true,
    state: {
        sysLogList: [],
    },
    mutations: {
        append(state, log) {
            if (Array.isArray(log)) {
                state.sysLogList.push(...log);
            } else {
                state.sysLogList.push(log);
            }
            if (state.sysLogList.length > 10000) {
                const deleteCount = state.sysLogList.length - 10000; // 需要删除的数量
                state.sysLogList.splice(0, deleteCount); // 删除超过最大长度的前面数据
            }

        },
        clear(state) {
            state.sysLogList.splice(0, 999999);
        },


    },
    actions: {
        append({commit}, log) {
            commit('append', log);

        },
        clear({commit}) {
            commit('clear');
        },

    }
}


export default systemLog
