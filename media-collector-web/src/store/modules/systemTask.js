function computeSum(state) {
    let sum = 0;
    for (let taskGroup of state.taskGroupList) {
        if (taskGroup.taskList) {
            sum = sum + taskGroup.taskList.length
        }

    }
    state.taskAmount = sum;
}

const tvEdit = {
    namespaced: true,
    state: {
        taskGroupList: [],
        taskAmount: 0,
        currTaskName: "",
        currTaskProgress: 0.0,
    },
    mutations: {
        init(state, taskStatus) {
            // state.taskStatus = Object.assign(state.taskStatus, taskStatus)
            console.info("task init", taskStatus)
            state.taskGroupList.splice(0,99999999)
            taskStatus.forEach(v=>{
                state.taskGroupList.push(v)
            })

            computeSum(state)

        },
        start(state, taskStatus) {
            console.info("task start", taskStatus)

            let index = state.taskGroupList.findIndex(v => v.taskGroupName === taskStatus.taskGroupName)
            if (index < 0) {
                let taskList = []
                taskList.push(taskStatus)
                state.taskGroupList.push({
                    taskGroupName: taskStatus.taskGroupName, taskList
                })
            }else{
                state.taskGroupList[index].taskList.push(taskStatus)
            }

            // let sum = 0;
            // for (let taskGroup of state.taskGroupList) {
            //     if (taskGroup.taskList) {
            //         sum = sum + taskGroup.taskList.length
            //     }
            //
            // }
            // state.taskAmount = sum;

            computeSum(state)
            console.log("now taskList ", state.taskGroupList)

        },
        progress(state, taskStatus) {
            console.debug("当前任务列表", taskStatus)
            let index = state.taskGroupList.findIndex(v => v.taskGroupName === taskStatus.taskGroupName)
            if (index < 0) {
                return;
            }
            for (let taskItem of state.taskGroupList[index].taskList) {
                if (taskItem.uuid === taskStatus.uuid) {
                    taskItem.progress = taskStatus.progress
                    taskItem.progressDetail = taskStatus.progressDetail
                }
            }
        },
        finish(state, taskStatus) {
            console.info("task finish", taskStatus)
            let index = state.taskGroupList.findIndex(v => v.taskGroupName === taskStatus.taskGroupName)
            if (index < 0) {
                return;
            }
            let itemIndex = state.taskGroupList[index].taskList.findIndex(v => v.uuid === taskStatus.uuid)
            if (itemIndex < 0) {
                return;
            }
            state.taskGroupList[index].taskList.splice(itemIndex, 1)

            computeSum(state)
        },
        error(state, taskStatus) {
            console.info("task error", taskStatus)
            let index = state.taskGroupList.findIndex(v => v.taskGroupName === taskStatus.taskGroupName)
            if (index < 0) {
                return;
            }
            let itemIndex = state.taskGroupList[index].taskList.findIndex(v => v.uuid === taskStatus.uuid)
            if (itemIndex < 0) {
                return;
            }
            state.taskGroupList[index].taskList.splice(itemIndex, 1)

            computeSum(state)
        },

    },
    actions: {
        init({commit}, messageVo) {
            commit('init', messageVo);
        },
        start({commit}, taskStatus) {
            commit('start', taskStatus);
        },
        progress({commit}, taskStatus) {
            commit('progress', taskStatus);
        },
        finish({commit}, taskStatus) {
            commit('finish', taskStatus);
        },
        error({commit}, taskStatus) {
            commit('error', taskStatus);
        },


    }
}


export default tvEdit
