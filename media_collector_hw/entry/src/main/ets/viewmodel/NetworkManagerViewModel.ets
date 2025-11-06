import { LogConstants } from '../common/LogConstants';
import { logError, logInfo } from '../utils/LogUtils';
import { getHost, HttpCancel } from '../utils/HttpUtil';
import { PreferencesUtil } from '@pura/harmony-utils';
import { HMRouterMgr } from '@hadss/hmrouter';
import { socket } from '@kit.NetworkKit';
import { BusinessError } from '@kit.BasicServicesKit';
//第一步在需要使用到的页面，导入CryptoJS
import { decrypt, uint8ArrayToWordArray } from '../utils/AesUtils';

@Observed
export class NetworkManagerViewModel {
  loading: boolean = false;
  serverAddress: string = "http:127.0.0.1:9096"
  udp: socket.UDPSocket = socket.constructUDPSocketInstance();
  protected httpCancel: HttpCancel = new HttpCancel();

  destory() {
    this.unlistenNetowrkBroadcase();
  }

  async init() {
    try {
      this.loading = true;

      let serverAddress = getHost()

      //开始监听网络广播
      this.listenNetworkBroadcast()
      this.serverAddress = serverAddress
      animateTo({
        duration: 300,
        curve: Curve.EaseOut,
        playMode: PlayMode.Normal,
      }, () => {
        this.loading = false;
      })

    } catch (e) {
      logError(LogConstants.component, `error is ${e}`)

    }
  }

  async unlistenNetowrkBroadcase() {
    await this.udp.close()

  }

  async listenNetworkBroadcast() {
    let bindAddr: socket.NetAddress = {
      address: '0.0.0.0', // 本端地址
      port: 24552
    }

    logInfo(LogConstants.udp, `start udp bind`)
    await this.udp.bind(bindAddr)
    logInfo(LogConstants.udp, `udp bind success`)
    this.udp.getLocalAddress().then((localAddress: socket.NetAddress) => {
      console.info("UDP_Socket get SUCCESS! Address：" + JSON.stringify(localAddress));
    }).catch((err: BusinessError) => {
      console.error("UDP_Socket get FAILED! Error: " + JSON.stringify(err));
    })
    // let messageView = '';

    this.udp.on('message', (value: socket.SocketMessageInfo) => {
      // for (let i: number = 0; i < value.message.byteLength; i++) {
      let uint8Array = new Uint8Array(value.message)
      let wordArray = uint8ArrayToWordArray(uint8Array);
      let message = decrypt(wordArray.toString(), "1234567812345678")

      // let messages = uint8Array[i]
      // let message = String.fromCharCode(messages);
      // messageView += message;
      // }
      logInfo(LogConstants.udp, `on message message:  ${JSON.stringify(message)}`)
      logInfo(LogConstants.udp, `remoteInfo::  ${JSON.stringify(value.remoteInfo)}`)
    });
    this.udp.on('listening', () => {
      logInfo(LogConstants.udp, "on listening success")

    });
    this.udp.on('close', () => {
      logInfo(LogConstants.udp, "on close success")

    });
    this.udp.on('error', (err: BusinessError) => {
      logInfo(LogConstants.udp, "on error, err:" + JSON.stringify(err))
    });

  }

  save() {
    //保存服务器地址
    PreferencesUtil.putSync("serverAddress", this.serverAddress)
    //获取用户信息，token错误则跳转登录页面
    //否则 重启websocket
    HMRouterMgr.pop()
  }
}