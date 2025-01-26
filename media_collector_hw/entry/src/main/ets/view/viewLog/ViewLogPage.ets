import { HMRouter, HMRouterMgr } from '@hadss/hmrouter';
import { CommonConstants } from '../../common/CommonConstants';
import { BaseDetailPage } from '../../components/BaseDetailPage';
import { PageConstant } from '../../constant/PageConstant';
import { ViewLogPageRequestVO, ViewLogPageResponseVO } from '../../model/ViewLogData';
import { ViewLogService } from '../../service/ViewLogService';
import { BaseDatasource } from '../../utils/BaseDatasource';
import { HttpCancel } from '../../utils/HttpUtil';
import { secondToTimePretty } from '../../utils/TimeUtils';

export interface ViewLogPageParam extends ViewLogPageRequestVO {
  title: string
}

@Component
@Preview
@HMRouter({ pageUrl: PageConstant.ViewLogPage, singleton: true })
export struct ViewLogPage {
  @StorageProp('currentBreakpoint') currentBreakpoint: string = 'sm';
  private data: BaseDatasource<ViewLogPageResponseVO> = new BaseDatasource()
  @State title: string = ''
  @State loading: boolean = false;
  @State viewLogLength: number = 0;

  @Prop httpCancel:HttpCancel=new HttpCancel()
  aboutToDisappear(): void {
    this.httpCancel.cancel()
  }

  async aboutToAppear(): Promise<void> {
    this.loading = true;
    let param = HMRouterMgr.getCurrentParam() as ViewLogPageParam
    this.title = param.title
    let listPage = await ViewLogService.getInstance().list(param,{httpCancel:this.httpCancel})
    this.data.setData(listPage.data)
    this.viewLogLength = listPage.total
    this.loading = false;
  }

  @Builder
  viewLogBox(item: ViewLogPageResponseVO) {
    Column({ space: 10 }) {
      Row() {
        Text(item.username)
          .fontColor("#fff")
          .fontSize(16)
      }.alignItems(VerticalAlign.Center)
      .padding({  left: 5 })
      .borderWidth({ left: 2 })
      .borderColor($r("app.color.point_color"))

      Text(`${item.startTime} - ${item.endTime}`)
        .fontColor("#ffdedede")
        .fontSize(10)
      Row({ space: 10 }) {
        Text(item.os)
          .fontColor("#fff")
          .fontSize(14)
        Text(item.deviceName)
          .fontColor("#ffd2d2d2")
          .fontSize(12)
        Text(item.platform)
          .fontColor("#ffb1b1b1")
          .fontSize(12)

      }

      Row() {
        Blank()
        Text(secondToTimePretty(item.viewedSeconds))
          .fontColor("#fff")
          .fontSize(12)
      }
      .width("100%")
      .alignItems(VerticalAlign.Center)

    }
    .justifyContent(FlexAlign.SpaceAround)
    .backgroundColor($r("app.color.background_color1"))
    .alignItems(HorizontalAlign.Start)
    .height("100%")
    .width("100%")
    .borderRadius(10)
    .padding(10)
  }

  @Builder
  contentBuilder() {
    Grid() {
      LazyForEach(this.data, (item: ViewLogPageResponseVO) => {
        GridItem() {
          this.viewLogBox(item)
        }
        .onClick(() => {

        })

        .height(CommonConstants.getBoxConfigType(this.currentBreakpoint).match.grid.height)

      }, (item: ViewLogPageResponseVO) => JSON.stringify(item))
    }
    // .columnsTemplate(CommonConstants.getBoxConfigType(this.currentBreakpoint).match.grid.columnsTemplate)
    .columnsTemplate("1fr")
    .columnsGap(10)
    // .nestedScroll({ scrollForward: NestedScrollMode.PARENT_FIRST, scrollBackward: NestedScrollMode.SELF_FIRST })
    .rowsGap(10)
    .padding(10)
    .scrollBar(BarState.Off)
    // .height("100%")
    .width("100%")

  }

  @Builder
  wrapperContentBuilder() {
    Stack() {

      this.contentBuilder()

      RelativeContainer() {
        if (this.loading) {
          LoadingProgress()
            .width(50)
            .height(50).color($r("app.color.point_color"))
            .alignRules(
              {
                center: { anchor: "__container__", align: VerticalAlign.Center },
                middle: { anchor: "__container__", align: HorizontalAlign.Center }
              })
        } else {
          if (this.viewLogLength <= 0) {
            Text("暂无播放记录")
              .fontSize(20)
              .fontColor("#fff")
              .alignRules(
                {
                  center: { anchor: "__container__", align: VerticalAlign.Center },
                  middle: { anchor: "__container__", align: HorizontalAlign.Center }
                })
          }
        }
      }.height("100%")
      .width("100%")
      .hitTestBehavior(HitTestMode.None)
    }
    .alignContent(Alignment.TopStart)
    .width("100%")
  }

  build() {
    BaseDetailPage({
      title: this.title,
      // backgroundImageUrl: ResourceService.getInstance()
      //   .getMovieBackgroundUrl({
      //     id: this.movieDetailViewModel.movieId,
      //     version: this.movieDetailViewModel.data.backgroundVersion
      //   }),
      paddingHeader: true,
      needRefresh: false,
      customBackgroundColor: $r("app.color.background_color3"),
      detailBuilder: () => {
        this.wrapperContentBuilder();
      },
    })
      .width("100%")
      .height("100%")

  }
}