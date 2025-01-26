const {
    screenWidth: _screenWidth,
    screenHeight: _screenHeight,

    isSmallScreen: _isSmallScreen,
    isTouchMode: _isTouchMode,
    innerHeight: _innerHeight,
    innerWidth: _innerWidth,
    realWidth: _realWidth,
    realHeight: _realHeight,
} = updateScreenFun()


const app = {
    namespaced: true,
    state: {
        // 屏幕宽度
        screenWidth: _screenWidth,
        // 屏幕高度
        screenHeight: _screenHeight,
        innerHeight: _innerHeight,
        innerWidth: _innerWidth,
        //宽度小于500
        isSmallScreen: _isSmallScreen,
        //touch模式
        isTouchMode: _isTouchMode,
        realHeight: _realHeight,
        realWidth: _realWidth,

    },
    mutations: {
        // 修改state值
        SET: function (state, obj) {
            state[obj.key] = obj.value;
            console.debug(state)
        },
    },
    actions: {


        /**
         * 屏幕尺寸发生改变
         * @param commit
         * @param state
         */
        updateScreen({commit, state}) {
            console.debug("updateScreen")
            const {
                screenWidth,
                screenHeight,
                isSmallScreen,
                isTouchMode,
                innerHeight,
                innerWidth,
                realWidth,
                realHeight
            } = updateScreenFun()
            if (screenWidth !== state.screenWidth) {
                commit('SET', {key: 'screenWidth', value: screenWidth});
            }
            if (screenHeight !== state.screenHeight) {
                commit('SET', {key: 'screenHeight', value: screenHeight});
            }
            if (innerHeight !== state.innerHeight) {
                commit('SET', {key: 'innerHeight', value: innerHeight});
            }
            if (innerWidth !== state.innerWidth) {
                commit('SET', {key: 'innerWidth', value: innerWidth});
            }
            if (realWidth !== state.realWidth) {
                commit('SET', {key: 'realWidth', value: realWidth});
            }
            if (realHeight !== state.realHeight) {
                commit('SET', {key: 'realHeight', value: realHeight});
            }
            if (isSmallScreen !== state.isSmallScreen) {
                commit('SET', {key: 'isSmallScreen', value: isSmallScreen});
            }
            if (isTouchMode !== state.isTouchMode) {
                commit('SET', {key: 'isTouchMode', value: isTouchMode});
            }
        }
    }
}

function updateScreenFun() {
    // const screenWidth = document.documentElement.clientWidth || document.body.clientWidth,
    //     screenHeight = document.documentElement.clientHeight || document.body.clientHeight,
    const screenWidth = screen.availWidth,
        screenHeight = screen.availHeight,
        innerHeight = window.innerHeight,
        innerWidth = window.innerWidth,
        /**
         * 真实宽度 厘米
         * @type {number}
         */
        realWidth = window.innerWidth / 96 * 2.54,
        /**
         * 真实高度 厘米
         * @type {number}
         */
        realHeight = window.innerHeight / 96 * 2.54;

    const isSmallScreen = innerWidth < 500;
    // const isHorizontal  = innerWidth < 500;
    const isTouchMode = ("ontouchstart" in window);
    let newVar = {
        screenWidth,
        screenHeight,
        isSmallScreen,
        isTouchMode,
        innerHeight,
        innerWidth,
        realWidth,
        realHeight
    };
    console.debug("=================updateScreenFun", newVar)
    return newVar
}

export default app
