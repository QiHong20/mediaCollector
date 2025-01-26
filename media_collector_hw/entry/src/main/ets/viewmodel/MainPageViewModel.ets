import _ from '@wolfx/lodash';
import { LogConstants } from '../common/LogConstants';
import { LibraryListResponseVO, LibrarySortRequestVO } from '../model/LibraryData';
import { LibraryService } from '../service/LibraryService';
import { WebsocketMessage, WebsocketService } from '../service/WebsocketService';
import { HttpCancel } from '../utils/HttpUtil';
import { logInfo } from '../utils/LogUtils';
import { WindowUtils } from '../utils/WindowUtils';
import { ListExchangeCtrl } from './ListExchangeCtrl';


/**
 *ExitAppLifecycle 添加了动画。所以需要添加Observed
 */
@Observed
export class MainPageViewModel extends ListExchangeCtrl<LibraryListResponseVO> {
  mdWidth: number = 300
  offsetX: number = 0
  /**
   * 侧边栏是否打开
   */
  sideBarOpen: boolean = false
  /**
   * 左侧的库列表
   */
  libraryList: Array<LibraryListResponseVO> = []
  httpCancel: HttpCancel = new HttpCancel()
  messageLength: number = 0;
  messageList: Array<WebsocketMessage> = []
  /**
   * websocket message消息
   * @param data
   */
  onMessageReceiveEvent?: (data: WebsocketMessage) => void
  /**
   * 消息处理掉了
   */
  onMessageConsumeEvent: (data: Object) => void = (data: Object) => {


  }

  offsetXPan(offsetX: number) {
    if (offsetX > 0) {
      offsetX = 0
    }
    this.offsetX = offsetX

  }

  offsetXPanEnd() {
    let windowWidth = (AppStorage.get("windowWidth") as number)
    let currentBreakpoint = (AppStorage.get("currentBreakpoint") as string)
    let width: number;
    if (currentBreakpoint === "sm" || currentBreakpoint === "xs") {
      width = windowWidth
    } else {
      width = this.mdWidth
    }
    if (-this.offsetX > width / 2) {
      this.hideSideBar()
    } else {
      animateTo({
        duration: 300,
        curve: Curve.EaseOut,
        playMode: PlayMode.Normal,
      }, () => {
        this.offsetX = 0
      })
    }

  }

  getData(): LibraryListResponseVO[] {
    return this.libraryList;
  }



  hideSideBar() {
    animateTo({
      duration: 300,
      curve: Curve.EaseOut,
      playMode: PlayMode.Normal,
      onFinish: () => {
        this.offsetX = 0
      }
    }, () => {
      this.sideBarOpen = false
    })
  }


  showSideBar() {
    animateTo({
      duration: 300,
      curve: Curve.EaseIn,
      playMode: PlayMode.Normal,
    }, () => {
      this.sideBarOpen = true
    })
  }


  /**
   * 初始化数据
   * @returns
   */
  async init(): Promise<void> {
    this.onMessageReceiveEvent = (data: WebsocketMessage) => {

      logInfo(LogConstants.websocket, `message:${JSON.stringify(data)}`)
      //再次赋值触发绑定
      let messageVO = _.assign(new WebsocketMessage(), data)
      switch (messageVO.subEvent) {
      //消息子项
        case "matchMovie":
          this.messageList.push(messageVO)
          break;
      // 消息处理完成
        case "handled":
          let messageId = messageVO.payload as string
          let index = this.messageList.findIndex(v => v.messageId === messageId)
          if (index >= 0) {
            this.messageList.splice(index, 1)
          }
          break;
        default:
          messageVO.title = messageVO.payload as string;
          break;
      }


      this.messageLength = this.messageList.length
    }

    //消息
    WebsocketService.off(WindowUtils.context, "message", this.onMessageReceiveEvent)
    WebsocketService.on(WindowUtils.context, "message", this.onMessageReceiveEvent)

    logInfo(LogConstants.component, `获取库列表`)

    this.libraryList = await LibraryService.getInstance().list({ httpCancel: this.httpCancel })
    logInfo(LogConstants.component, `库列表:${JSON.stringify(this.libraryList)}`)
    super.initModifier()
  }

  destroy() {
    this.httpCancel.cancel()
    WebsocketService.off(WindowUtils.context, "message", this.onMessageReceiveEvent!)

  }

  onListExchangeEnded(index: number): void {
    let data = this.getData()[index]

    let param: LibrarySortRequestVO = { libraryId: data.id }

    if (index > 0) {
      param.preId = this.getData()[index-1].id
    } else {
      param.nextId = this.getData()[index+1].id
    }
    LibraryService.getInstance().sort(param, { httpCancel: this.httpCancel })
  }
}