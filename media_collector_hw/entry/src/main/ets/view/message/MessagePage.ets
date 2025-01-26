import { HMRouter, HMRouterMgr } from '@hadss/hmrouter';

import { HeaderBar } from '../../components/HeaderBar';
import { PageConstant } from '../../constant/PageConstant';
import { MessagePageViewModel } from '../../viewmodel/MessagePageViewModel';
import { MessageCard } from '../../components/card/MessageCard';
import { MatchListResponseVO } from '../../model/MatchPageData';
import { MatchPageParam } from '../match/MatchPage';
import { logInfo } from '../../utils/LogUtils';
import { LogConstants } from '../../common/LogConstants';
import { MessageService } from '../../service/MessageService';
import { WebsocketMessage } from '../../service/WebsocketService';


export interface MessagePageParam {
  messageList: Array<WebsocketMessage>;
}
export class NotifyBaseMessageVO{
  messageTitle: string = ''
  messageId: string = ''
  createTime: string = ''
}
@Observed
export class NotifyMovieMatchMessageVO extends NotifyBaseMessageVO{
  movieId: number = 0
  movieTitle:string=''
  type: number = 0

  list: Array<MatchListResponseVO> = []
}




@HMRouter({ pageUrl: PageConstant.Message })
@Component
export struct MessagePage {
  @State messagePageViewModel: MessagePageViewModel = new MessagePageViewModel()
  @StorageProp("navHeight") navHeight: number = 0;
  @StorageProp('currentBreakpoint') currentBreakpoint: string = 'sm';

  aboutToAppear(): void {

    this.messagePageViewModel.init(HMRouterMgr.getCurrentParam() as MessagePageParam)
  }

  @Builder
  searchBuilder() {
    Row({ space: 5 }) {
    }.layoutWeight(1)
  }

  build() {
    Column() {
      HeaderBar({
        title: "消息",
        contentBuilder: () => {
          this.searchBuilder()
        },
        backgroundOpacity: 1,
        headerBackground: $r("app.color.background_color1"),
        statusBackground: $r("app.color.background_color3")
      })

      //列表
      Column() {
        if (this.messagePageViewModel.loading) {
          Row() {
            LoadingProgress()
              .height(50)
              .width(50).color($r("app.color.point_color"))
          }.layoutWeight(1)
          .width("100%")
          .justifyContent(FlexAlign.Center)
          .alignItems(VerticalAlign.Center)
        } else {
          Grid() {
            LazyForEach(this.messagePageViewModel.messageDatasource, (item: WebsocketMessage) => {
              GridItem() {
                MessageCard({ data: item })

              }.onClick(() => {
                if (item.subEvent === 'matchMovie') {
                  let data = item.payload as NotifyMovieMatchMessageVO
                  let param: MatchPageParam = {
                    entityId: data.movieId,
                    type: 1,
                    scraperType: data.type,
                    title: data.movieTitle,
                    list: data.list
                  }
                  HMRouterMgr.push({ pageUrl: PageConstant.Match_Page, param: param }, {
                    onResult: (popInfo) => {
                      logInfo(LogConstants.component, `pop result ${JSON.stringify(popInfo)}`)
                      if (popInfo.result) {
                        //通知后端消息已经处理
                        MessageService.getInstance().handled(item.messageId)
                        //删除消息
                        let index =
                          this.messagePageViewModel.messageDataOrigin.findIndex(v => v.messageId, item.messageId)
                        this.messagePageViewModel.messageDataOrigin.splice(index, 1)
                        this.messagePageViewModel.messageDatasource.setData(this.messagePageViewModel.messageDataOrigin)
                        logInfo(LogConstants.component,
                          `index is ${index},pop result2 ${JSON.stringify(this.messagePageViewModel.messageDataOrigin.length)}`)


                      }
                    }
                  })
                }
              })
              .width("100%")
              .height(100)
            }, (item: WebsocketMessage) => JSON.stringify(item))

          }
          .columnsTemplate(this.currentBreakpoint != 'sm' && this.currentBreakpoint != 'xs' ? '1fr 1fr' : '1fr')
          .columnsGap(10)
          .rowsGap(10)
          .scrollBar(BarState.Off)
          .height("100%")
          .width("100%")
        }

        Line().height(this.navHeight).visibility(Visibility.Hidden)

      }
      .padding(10)
      .layoutWeight(1).width("100%")

    }.height("100%")
    .width("100%")
    .backgroundColor($r("app.color.background_color3"))

  }
}


