import {PageEventBus} from '../../utils/ComponentEventBus';
import SockJS from "sockjs-client";
import User from "./user";
// import {Stomp} from "stompjs/lib/stomp.min";
import {Stomp} from "stompjs/lib/stomp";

import {Message} from 'element-ui'

// import { Stomp } from "@stomp/stompjs";


const app = {
    namespaced: true,
    state: {


        /**
         * 新的影片
         */
        newMovie: {library: null, movieId: null},
        newTv: {library: null, tvId: null},

        /**
         * 新的漫画
         */
        newCartoon: {library: null, cartoonId: null},
        /**
         * 刷新漫画id列表
         */
        refreshCartoonInfoIdList: [],
        socket: null,
        stompClient: null,
        stompHeartbeatInterval: null,
    },

    mutations: {},
    actions: {
        handleMessage({commit}, {message, topic}) {
            let data = message;
            // console.debug(`处理消息`, data, topic);
            switch (data.event) {
                case "task":
                    switch (data.subEvent) {
                        case "start":
                            commit("systemTask/start", data.payload, {root: true});
                            break;
                        case "init":
                            commit("systemTask/init", data.payload, {root: true});
                            break;

                        case "finish":
                            commit("systemTask/finish", data.payload, {root: true});
                            break;
                        case "progress":
                            commit("systemTask/progress", data.payload, {root: true});
                            break;
                        case "error":
                            commit("systemTask/error", data.payload, {root: true});
                            break;
                    }
                    break;
                case "message":
                    console.log(data);
                    switch (data.subEvent) {
                        case "handled":
                            commit("message/deleteMessage", data.payload, {root: true})
                            break;
                        default:
                            commit("message/addMessageList", data, {root: true});
                            break;
                    }
                    break;
                case "log":
                    switch (data.subEvent) {
                        case "append":
                            commit("systemLog/append", data.payload, {root: true});
                            break;
                    }
                    break;
                case "notice":
                    Message.error(data.payload);
                    break;
                //刷新删除影片tv漫画
                case "refreshInfo":
                case "deleteEntity":
                case "addEntity":
                    if (Array.isArray(data.payload)) {
                        data.payload.forEach(v => {
                            // Vue.prototype.$pageEvent.$emit(v.event, v);
                            let temp = Object.assign({}, data);
                            temp.payload = v;
                            PageEventBus.$emit(data.event, temp);
                        })
                    } else {
                        // Vue.prototype.$pageEvent.$emit(data.event, data);
                        PageEventBus.$emit(data.event, data);
                    }
                    break;

                case "refreshList":
                    switch (data.subEvent) {
                        case "library":
                            PageEventBus.$emit(data.event, data);
                            break;
                    }

                    break;
                default:
                    PageEventBus.$emit(data.event, data.payload);
                    break;
            }

        },
        send({state}, {destination, data}) {
            state.stompClient.send(destination, {}, data)
        },
        subscribe({state, dispatch}, {topic, handler}) {
            console.debug("正在订阅：", topic)
            //监听用户单独的消息
            return state.stompClient.subscribe(topic, (data) => {
                if (!data) {
                    return;
                }
                console.debug("订阅消息：", topic, data)


                let message = JSON.parse(data.body);
                if (!handler) {
                    dispatch("handleMessage", {message, topic});
                } else {
                    handler(message)
                }
            });
        },
        unsubscribe({state}, topic) {
            console.log("取消订阅：", topic, state.stompClient.unsubscribe)

            //监听用户单独的消息
            state.stompClient.unsubscribe(topic);
        },
        websocket({state, dispatch}) {
            if (state.stompClient) {
                return;
            }

            console.log("正在初始化sockjs");
            if (state.stompHeartbeatInterval) {
                clearInterval(state.stompHeartbeatInterval)
            }
            // state.stompHeartbeatInterval = setInterval(() => {
            //     console.log("heartbeat", state.stompClient)
            //     if (!state.stompClient) {
            //         return;
            //     }
            //     if (!state.stompClient.connected) {
            //         return;
            //     }
            //     state.stompClient.send("/app/heartbeat", {}, "123213");
            // }, 5000)
            state.socket = new SockJS('/api/websocket');
            console.debug(Stomp);
            // 获取 STOMP 子协议的客户端对象
            state.stompClient = Stomp.over(state.socket);
            state.stompClient.debug = function (message) {
                // console.debug("stomp debug", message);
            };
            // 向服务器发起websocket连接并发送CONNECT帧
            state.stompClient.connect(
                {login: User.state.username, passcode: User.state.token}
                ,
                // {admin: "admin", password: "password"},
                function connectCallback(a,) {//连接成功的回调函数
                    // console.log("================================", a)
                    /**
                     * 第一次连接，会产生一个事件
                     */
                    state.stompClient.subscribe('/app/init', (frame) => {
                        // console.log("websocket init", frame);
                        let data = JSON.parse(frame.body)
                        state.stompClient.subscribe(`/user/${data.sessionId}/queue/message`, (data) => {
                            console.log(`/user/${data.sessionId}/queue/message`, data);
                            if (!data) {
                                return;
                            }
                            let message = JSON.parse(data.body);
                            dispatch("handleMessage", {message, topic: `/user/${data.sessionId}/queue/message`});
                        });
                    }, {customerHeader: "abc"});


                    //监听用户单独的消息
                    state.stompClient.subscribe(`/topic/${User.state.uuid}/message`, function (data) {
                        if (!data) {
                            return;
                        }
                        // console.debug('/topic/message', data);
                        let message = JSON.parse(data.body);
                        dispatch("handleMessage", {message, topic: `/topic/${User.state.uuid}/message`});
                    });

                    //监听用户单独的消息
                    state.stompClient.subscribe(`/topic/message`, function (data) {
                        if (!data) {
                            return;
                        }
                        // console.debug('/topic/message', data);
                        let message = JSON.parse(data.body);
                        dispatch("handleMessage", {message, topic: `/topic/message`});
                    });

                    //监听任务列表
                    state.stompClient.subscribe(`/topic/task`, function (data) {
                        if (!data) {
                            return;
                        }
                        // console.debug('/topic/message', data);
                        let message = JSON.parse(data.body);
                        dispatch("handleMessage", {message, topic: `/topic/task`});
                    });


                    // stompClient.send("/app/testTopic", {priority: 9}, '{"message":"123123213"}');
                },
                function errorCallBack(error) {
                    //连接失败时再次调用函数
                    // number += 1;
                    // if (number <= 10) {
                    //     reconnect(url);
                    // }
                    console.log('error', error);
                    state.stompClient = null;
                    state.state = null;
                    //连接失败时再次调用函数
                    setTimeout(() => dispatch("websocket"), 5000);
                }
            )
        },


    },
};

export default app;
