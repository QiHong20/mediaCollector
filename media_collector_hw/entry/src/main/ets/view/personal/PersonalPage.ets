import { HMRouter } from '@hadss/hmrouter';
import { BaseDetailPage } from '../../components/BaseDetailPage';
import { ViewHistoryCard } from '../../components/card/ViewHistoryCard';
import { CoverImage } from '../../components/CoverImage';
import { PageConstant } from '../../constant/PageConstant';
import { UserStatistics, ViewHistoryResponseVO } from '../../model/UserData';
import { UserService } from '../../service/UserService';
import { BaseDatasource } from '../../utils/BaseDatasource';
import { HttpCancel } from '../../utils/HttpUtil';

@Component
@Preview
@HMRouter({ pageUrl: PageConstant.Personal })
export struct PersonalPage {
  @StorageProp('currentBreakpoint') currentBreakpoint: string = 'sm';
  @State userInfo: UserStatistics = new UserStatistics();
  viewHistoryDatasource: BaseDatasource<ViewHistoryResponseVO> = new BaseDatasource()
  @Prop httpCancel:HttpCancel=new HttpCancel()
  aboutToDisappear(): void {
    this.httpCancel.cancel()
  }
  async aboutToAppear(): Promise<void> {
    this.userInfo = await UserService.getInstance().info({httpCancel:this.httpCancel});
    this.viewHistoryDatasource.setData(await UserService.getInstance().viewHistory({httpCancel:this.httpCancel}))
  }

  @Builder
  contentBuilder() {
    Column({ space: 10 }) {
      GridRow({
        columns: 12,
        gutter: { x: 5, y: 10 },
        breakpoints: {
          value: ["400vp", "600vp", "800vp"],
          reference: BreakpointsReference.WindowSize
        },
        direction: GridRowDirection.Row
      }) {
        GridCol({
          span: {
            xs: 12,
            sm: 12,
            md: 6,
            lg: 6
          },
          offset: 0,
          order: 0
        }) {
          Column({ space: 10 }) {
            CoverImage({
              imageTitle: this.userInfo.username,
              customBorderRadius: "50%",
              customTextColor: "#fff",
              customTextSize: 50,
              customBackgroundColor: $r("app.color.point_color")
            })
              .height(80).width(80)
            Text(this.userInfo.username)
              .fontSize(18)
              .fontColor("#fff")
            Text(`加入于${this.userInfo.createTime}`)
              .fontColor($r("app.color.text_color_remark"))
              .fontSize(12)
          }
          .width("100%")

        }

        GridCol({
          span: {
            xs: 12,
            sm: 12,
            md: 6,
            lg: 6
          },
          offset: 0,
          order: 0
        }) {
          Column({ space: 10 }) {
            Row({ space: 10 }) {
              Text(`${this.userInfo.userStatistics.movieAmount}`).fontColor("#fff").fontSize(18)
              Text("电影").fontColor("#fff").fontSize(12)
            }

            Row({ space: 10 }) {
              Text(`${this.userInfo.userStatistics.tvAmount}`).fontColor("#fff").fontSize(18)
              Text("电视剧").fontColor("#fff").fontSize(12)
            }

            Row({ space: 10 }) {
              Text(`${this.userInfo.userStatistics.tvEpisodeAmount}`).fontColor("#fff").fontSize(18)
              Text("集").fontColor("#fff").fontSize(12)
            }

            Row({ space: 10 }) {
              Text(`${this.userInfo.userStatistics.cartoonAmount}`).fontColor("#fff").fontSize(18)
              Text("漫画").fontColor("#fff").fontSize(12)
            }

          }
          .width(this.currentBreakpoint !== 'xs' && this.currentBreakpoint !== 'sm' ? 300 : "80%")
          // .margin(20)
          .borderRadius(15)
          .padding(10)
          .alignItems(HorizontalAlign.Center)
          .backgroundColor($r("app.color.background_color3"))
        }
      }
      .width("100%")
      .onBreakpointChange((breakpoint) => {
      })


      Text("我的观看历史").fontColor("#fff").width("100%").textAlign(TextAlign.Start).padding(10)

      Grid() {
        LazyForEach(this.viewHistoryDatasource, (item: ViewHistoryResponseVO) => {
          GridItem() {
            ViewHistoryCard({ data: item })
          }
          .height(this.currentBreakpoint === 'sm' ? 180 : 250)
        }, (item: ViewHistoryResponseVO) => JSON.stringify(item))
      }
      .columnsTemplate(this.currentBreakpoint === 'sm' ? '1fr 1fr 1fr' : '1fr 1fr 1fr 1fr 1fr')
      .columnsGap(10)
      .nestedScroll({ scrollForward: NestedScrollMode.PARENT_FIRST, scrollBackward: NestedScrollMode.SELF_FIRST })
      .rowsGap(10)
      .scrollBar(BarState.Off)
      .height("100%")
      .width("100%")
      .padding({ top: 2, left: 16, right: 16 })

    }
    .width("100%")
    .backgroundColor($r("app.color.background_color1"))

  }

  build() {
    BaseDetailPage({
      title: "个人资料",
      paddingHeader: true,
      customBackgroundColor: $r("app.color.background_color1"),
      // headerBackgroundOpacity: 1.0,
      detailBuilder: () => {
        this.contentBuilder();
      },
    })
      .width("100%")
      .height("100%")
  }
}