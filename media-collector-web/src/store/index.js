import Vue from 'vue'
import Vuex from 'vuex'

import getters from './getters'

import app from './modules/app';
import websocket from './modules/websocket';
import user from './modules/user';
import movieMatch from './modules/movieMatch';
import message from './modules/message';
import movieFileInfo from './modules/movieFileInfo';
import movieEdit from './modules/movieEdit';
import actorEdit from './modules/actorEdit';
import tvEpisodeEdit from './modules/tvEpisodeEdit';
import collectionEdit from './modules/collectionEdit';
import cartoonEdit from './modules/cartoonEdit';
import tvEdit from './modules/tvEdit';
import multipleSelectHeader from './modules/multipleSelectHeader';
import systemLog from './modules/systemLog';
import cartoonFileInfo from './modules/cartoonFileInfo';
import systemTask from './modules/systemTask';
import background from './modules/background';
import screen from './modules/screen';
import appSearch from './modules/appSearch';
import entityBindCollection from './modules/entityBindCollection';
import tvMatch from './modules/tvMatch';
import style from './modules/style';
import downloadTaskFileSelect from "@/store/modules/downloadTaskFileSelect";
import downloadTaskAdd from "@/store/modules/downloadTaskAdd";
import downloadTaskDetail from "@/store/modules/downloadTaskDetail";
import downloadTaskSetting from "@/store/modules/downloadTaskSetting";
import downloadTaskPeerDetail from "@/store/modules/downloadTaskPeerDetail";


Vue.use(Vuex)

export default new Vuex.Store({
    modules: {
        app,
        appSearch,
        entityBindCollection,
        websocket,
        user,
        style,
        movieMatch,
        message,
        tvEpisodeEdit,
        downloadTaskFileSelect,
        downloadTaskAdd,
        downloadTaskDetail,
        downloadTaskPeerDetail,
        downloadTaskSetting,
        tvMatch,
        actorEdit,
        collectionEdit,
        movieEdit,
        movieFileInfo,
        cartoonEdit,
        background,
        screen,
        systemTask,
        multipleSelectHeader,
        cartoonFileInfo,
        tvEdit,
        systemLog
    },
    getters
})
