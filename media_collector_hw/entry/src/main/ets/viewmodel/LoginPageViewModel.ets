import { HMRouterMgr } from '@hadss/hmrouter';
import { PreferencesUtil } from '@pura/harmony-utils';
import { LogConstants } from '../common/LogConstants';
import { PageConstant } from '../constant/PageConstant';
import { UserInfo } from '../model/UserData';
import { UserService } from '../service/UserService';
import { WebsocketService } from '../service/WebsocketService';
import { HttpCancel } from '../utils/HttpUtil';
import { logInfo } from '../utils/LogUtils';

/**
 *ExitAppLifecycle 添加了动画。所以需要添加Observed
 */
@Observed
export class LoginPageViewModel {
  code: string = ''
  inited: boolean = false;
  isFirst: boolean = true;
  loginLoading: boolean = false;
  isPreparedLogin: boolean = false;
  logoScale: number = 1;
  inputBoxBottomMargin: number = 0;
  noticeText: string = "选择用户";
  loginedUser: Array<UserInfo> = []
  preparedUser?: UserInfo;
  uiContext?: UIContext;
  //Code 输入框偏移
  codeRectOffsetX: number = 0
  codeRectOffsetY: number = 0
  codePointColor: string | Resource = $r("app.color.login_code_point_color")
  mainPage: string = PageConstant.MAIN
  httpCancel:HttpCancel=new HttpCancel();
  destroy(){
    this.httpCancel.cancel()
  }

  // mainPage: string =SettingPageConstant.MonitorPage

  prepareLogin(userInfo: UserInfo) {
    this.noticeText = "输入密码"
    this.logoScale = 1.5
    // this.inputBoxBottomMargin = 180
    this.isPreparedLogin = true;
    this.preparedUser = userInfo
  }

  cancelPrepareLogin() {
    this.noticeText = "选择用户"
    this.logoScale = 2
    this.code = ''
    // this.inputBoxBottomMargin = 0
    this.isPreparedLogin = false;
  }

  init() {
    setTimeout(() => {
      animateToImmediately({
        delay: 0,
        duration: 1000
      }, () => {
        this.logoScale = 2.5

      })
      this.uiContext?.animateTo({
        delay: 1300,
        duration: 500,
        onFinish: () => {

        }
      }, () => {
        this.logoScale = 2
        this.inited = true

      })
    }, 500)
    this.loginedUser = UserService.getInstance().getLoginedUserList()
    let token = PreferencesUtil.getStringSync("token")
    logInfo(LogConstants.component, `loginedUser is ${JSON.stringify(this.loginedUser)} token is ${token}`)
    this.isFirst = (this.loginedUser.length <= 0 || !token)
  }

  putCode(code: string) {
    if (this.code.length >= 4) {
      return;
    }
    this.code = this.code + code
    if (this.code.length >= 4) {
      //执行登录逻辑
      this.loginCode()
    }

  }

  async login(username: string, password: string) {
    //登录
    await UserService.getInstance().login({
      username: username, password: password
    },{httpCancel:this.httpCancel})
    WebsocketService.initWebsocket()
    HMRouterMgr.replace({ pageUrl: this.mainPage })
  }

  async loginCode() {
    this.loginLoading = true;
    try {
      //登录
      await UserService.getInstance().loginCode({
        username: this.preparedUser!.username, code: this.code, token: PreferencesUtil.getStringSync("token")
      },{httpCancel:this.httpCancel})

      //获取用户信息
      WebsocketService.initWebsocket()
      HMRouterMgr.replace({ pageUrl: this.mainPage })
    } catch (e) {

      this.codeError()


    } finally {
      this.loginLoading = false;
    }
  }

  codeError() {
    // ToastUtil.showShort("密码错误")
    this.codePointColor = $r("app.color.point_color")
    this.uiContext?.keyframeAnimateTo({
      iterations: 5, onFinish: () => {
        this.code = ''
        this.codePointColor = $r("app.color.login_code_point_color")
      }
    }, [
      {
        // 第一段关键帧动画时长为800ms，scale属性做从1到1.5的动画
        duration: 50,
        event: () => {
          this.codeRectOffsetX = -5;
        }
      },
      {
        // 第二段关键帧动画时长为500ms，scale属性做从1.5到1的动画
        duration: 50,
        event: () => {
          this.codeRectOffsetX = 5;
        }
      },
      {
        // 第二段关键帧动画时长为500ms，scale属性做从1.5到1的动画
        duration: 50,
        event: () => {
          this.codeRectOffsetX = 0;
        }
      }

    ]);
  }
}

