import { LogConstants } from '../common/LogConstants';
import { logError } from '../utils/LogUtils';
import { getHost, HttpCancel } from '../utils/HttpUtil';
import { PreferencesUtil } from '@pura/harmony-utils';
import { HMRouterMgr } from '@hadss/hmrouter';


@Observed
export class NetworkManagerViewModel {
  loading: boolean = false;
  serverAddress: string = "http:127.0.0.1:9096"
  protected httpCancel: HttpCancel = new HttpCancel();

  async init() {
    try {
      this.loading = true;

      let serverAddress = getHost()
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

  save() {
    //保存服务器地址
    PreferencesUtil.putSync("serverAddress", this.serverAddress)
    //获取用户信息，token错误则跳转登录页面
    //否则 重启websocket
    HMRouterMgr.pop()
  }
}