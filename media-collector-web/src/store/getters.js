/**
 * 在这里则是state.文件名.状态名
 */
const getters = {
    user: state => state.user,
    app: state => state.app,
    appSearch: state => state.appSearch,
    tvMatch: state => state.tvMatch,
    movieMatch: state => state.movieMatch,
    message: state => state.message,
    movieEdit: state => state.movieEdit,
    downloadTaskFileSelect: state => state.downloadTaskFileSelect,
    downloadTaskAdd: state => state.downloadTaskAdd,
    downloadTaskDetail: state => state.downloadTaskDetail,
    downloadTaskPeerDetail: state => state.downloadTaskPeerDetail,
    downloadTaskSetting: state => state.downloadTaskSetting,
    actorEdit: state => state.actorEdit,
    tvEpisodeEdit: state => state.tvEpisodeEdit,
    cartoonEdit: state => state.cartoonEdit,
    cartoonFileInfo: state => state.cartoonFileInfo,
    movieFileInfo: state => state.movieFileInfo,
    multipleSelectHeader: state => state.multipleSelectHeader,
    entityBindCollection: state => state.entityBindCollection,
    systemLog: state => state.systemLog,
    tvEdit: state => state.tvEdit,
    screen: state => state.screen,
    background: state => state.background,
    collectionEdit: state => state.collectionEdit,
    websocket: state => state.websocket,
    systemTask: state => state.systemTask,

}

export default getters
