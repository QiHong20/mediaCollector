import { LogConstants } from '../common/LogConstants';
import { logError, logInfo } from '../utils/LogUtils';
import { getHost, HttpCancel } from '../utils/HttpUtil';
import { PreferencesUtil } from '@pura/harmony-utils';
import { HMRouterMgr } from '@hadss/hmrouter';
import { socket } from '@kit.NetworkKit';
import { BusinessError } from '@kit.BasicServicesKit';
//第一步在需要使用到的页面，导入CryptoJS
import { decrypt } from '../utils/AesUtils';

@Observed
export class NetworkManagerViewModel {
  loading: boolean = false;
  serverAddress: string = "http:127.0.0.1:9096"
  udp: socket.UDPSocket = socket.constructUDPSocketInstance();
  protected httpCancel: HttpCancel = new HttpCancel();
  suggestList: Array<BroadcastMessage> = []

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
      let message = decrypt(value.message, "1234567812345678")
      logInfo(LogConstants.udp, `on message message:  ${JSON.stringify(message)}`)
      logInfo(LogConstants.udp, `remoteInfo::  ${JSON.stringify(value.remoteInfo)}`)
      let broadcastMessage=JSON.parse(message) as BroadcastMessage
      let finded=this.suggestList.find(v=>v.ip===broadcastMessage.ip)
      if(!finded){
        this.suggestList.push(broadcastMessage)
      }
      this.suggestList= [...this.suggestList]
      logInfo(LogConstants.udp, `suggestList::  ${JSON.stringify(this.suggestList)}`)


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


@Observed
export class BroadcastMessage {
  serviceName: string = '';
  ip: string = '';
  port: number = 0;
  timestamp: number = 0;
  ttl: number = 0;
}


