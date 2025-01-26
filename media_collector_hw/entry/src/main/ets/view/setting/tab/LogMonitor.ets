import { LogConstants } from '../../../common/LogConstants';
import { SubscribeVO, WebsocketMessage, WebsocketService } from '../../../service/WebsocketService';
import { HttpCancel } from '../../../utils/HttpUtil';
import { logInfo } from '../../../utils/LogUtils';

@Component
export struct LogMonitor {
  @Prop loading: boolean = false;
  @Prop httpCancel: HttpCancel = new HttpCancel()
  private subscribeObj?: SubscribeVO;
  @Prop logArr: Array<string> = []
  private scroller: Scroller = new Scroller()

  aboutToAppear(): void {
    this.subscribeObj = WebsocketService.subscribe("/topic/log", (data: WebsocketMessage) => {


      if (Array.isArray(data.payload)) {
        this.logArr.push(...data.payload as Array<string>)
      } else {
        this.logArr.push(data.payload as string)
        logInfo(LogConstants.component, `this.logTxt is ${data.payload as string}`)
      }

      this.scroller.scrollToIndex(this.logArr.length - 1)
    })
  }

  aboutToDisappear(): void {
    this.httpCancel.cancel()
    this.subscribeObj?.unsubscribe()

  }

  async init() {
    this.loading = true

    this.loading = false;
  }

  build() {

    List({ scroller: this.scroller }) {
      ForEach(this.logArr, (item: string) => {
        ListItem() {
          Text(item).width("100%")
            .fontColor("#fff")
            .wordBreak(WordBreak.BREAK_ALL)
        }.width("100%")

      }, (item: string, index: number) => index + "")
    }
    .onScrollIndex((start,end,center)=>{
      logInfo(LogConstants.component, `start is ${start},end is ${end},center is ${center}`)

    })

    .height("100%")
    .width("100%")

  }
}
