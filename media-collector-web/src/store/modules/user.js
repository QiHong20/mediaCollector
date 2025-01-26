const user = {
    namespaced: true,
    state: {
        token: JSON.parse(localStorage.getItem('token')),
        userId: JSON.parse(localStorage.getItem('userId')),
        username: null,
        uuid: null,
    },

    mutations: {
        SET_TOKEN: (state, token) => {
            // localStorage.setItem("token", JSON.stringify(token));
            state.token = token;
        },
        SET_USER: (state, user) => {
            // localStorage.setItem("token", JSON.stringify(token));
            state.token = user.token;
            state.userId = user.userId;
            state.uuid = user.uuid;
            state.username = user.username;
        },
        SET_NAME: (state, name) => {
            localStorage.setItem("name", JSON.stringify(name));
            state.name = name;
        },
        SET_ROLES: (state, roles) => {
            localStorage.setItem("roles", JSON.stringify(roles));
            state.roles = roles;
        },
        REMOVE_TOKEN: (state) => {
            state.token = null;
        },
    },

    actions: {
        removeToken({commit}) {
            commit("REMOVE_TOKEN")
        },
        setUser({commit}, user) {
            commit("SET_USER", user)
        },
        setToken({commit}, token) {
            commit("SET_TOKEN", token)
        },
        // 登录
        Login({commit}, data) {
            return new Promise((resolve, reject) => {
                if (data.username.includes("admin")) {
                    commit("SET_TOKEN", "admin");
                    commit("SET_NAME", "Super Admin");

                } else {
                    commit("SET_TOKEN", "edit");
                    commit("SET_NAME", "Edit");
                }

                resolve();
            });
        },

        // 登出
        LogOut({commit}) {
            return new Promise((resolve, reject) => {
                commit("SET_TOKEN", "");
                commit("SET_ROLES", []);
                resolve();
            });
        },

        // 前端 登出
        FedLogOut({commit}) {
            return new Promise((resolve) => {
                commit("SET_TOKEN", "");
                resolve();
            });
        },
        GetUserInfo({commit, state}) {
            return new Promise((resolve, reject) => {
                console.debug(state.name)
                if (state.token.includes("admin")) {
                    commit("SET_ROLES", ["admin"]);
                } else {
                    commit("SET_ROLES", ["edit"]);
                }
                resolve(state);
            });
        },
    },
};

export default user;
