import { HMRouter, HMRouterMgr } from '@hadss/hmrouter';
import { PageConstant } from '../../../constant/PageConstant';
import { TvEpisodeSimpleInfoResponseVO } from '../../../model/TvData';
import { ResourceService } from '../../../service/ResourceService';
import { CoverImage } from '../../../components/CoverImage';
import { BaseDetailPage } from '../../../components/BaseDetailPage';
import { ActorCard } from '../../../components/card/ActorCard';
import { ActorListResponseVO } from '../../../model/ActorData';
import { BaseEntityData } from '../../../model/BaseData';
import { LengthMetrics } from '@kit.ArkUI';
import { TvSeasonDetailViewModel } from '../../../viewmodel/TvSeasonDetailViewModel';
import { CommonConstants } from '../../../common/CommonConstants';
import { TvEpisodeCard } from '../../../components/card/TvEpisodeCard';
import { DetailLabelModifier, DetailPlotModifier, DetailValueModifier } from '../../../style/DetailStyle';
import { DialogUtils } from '../../../utils/DialogUtils';
import { SheetDialogParam } from '../../../utils/dialog/Sheet';
import { RateSelect } from '../../../components/RateSelectComponent';
import { TvDetailPageParam } from './TvDetailPage';
import { displaySync } from '@kit.ArkGraphics2D';
import { LogConstants } from '../../../common/LogConstants';
import { logInfo } from '../../../utils/LogUtils';
import { ViewLogPageParam } from '../../viewLog/ViewLogPage';

export interface TvSeasonDetailPageParam {
  id: number;
  title?: string;
}

@Component
@Preview
@HMRouter({ pageUrl: PageConstant.TV_SEASON_DETAIL })
export struct TvSeasonDetailPage {
  @State tvSeasonDetailViewModel: TvSeasonDetailViewModel = new TvSeasonDetailViewModel()
  @StorageProp('currentBreakpoint') currentBreakpoint: string = 'sm';
  @State title: string = ''
  private displaySync: displaySync.DisplaySync | undefined = undefined;
  @State frame: number = 0

  async aboutToAppear(): Promise<void> {

    let param = HMRouterMgr.getCurrentParam() as TvSeasonDetailPageParam
    this.tvSeasonDetailViewModel.tvSeasonId = param.id
    this.title = param.title ? param.title : '';

    await this.tvSeasonDetailViewModel.init(this.getUIContext())
    this.displaySync = displaySync.create()
    // 设置期望帧率
    const range: ExpectedFrameRateRange = {
      expected: 120,
      min: 60,
      max: 120
    };
    this.displaySync.setExpectedFrameRateRange(range);
    // 添加帧回调
    this.displaySync.on('frame', () => {
      this.frame += 1;
      if (this.frame > 120) {
        this.displaySync?.stop();
      }
    });
    // 开启帧回调监听
    this.displaySync.start();
  }

  aboutToDisappear(): void {
    this.tvSeasonDetailViewModel.destroy()
    this.displaySync?.stop();
  }

  @Builder
  wrapperContentBuilder() {
    Stack() {
      this.contentBuilder()

      RelativeContainer() {
        if (this.tvSeasonDetailViewModel.loading) {
          LoadingProgress()
            .height(50)
            .width(50).color($r("app.color.point_color"))
            .alignRules(
              {
                center: { anchor: "__container__", align: VerticalAlign.Center },
                middle: { anchor: "__container__", align: HorizontalAlign.Center }
              })
        }
      }.height("100%")
      .width("100%").hitTestBehavior(HitTestMode.None)

    }
    .alignContent(Alignment.TopStart)
    .width("100%")
  }

  @Builder
  contentBuilder() {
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
          md: 4,
          lg: 4
        },
        offset: 0,
        order: 0
      }) {
        CoverImage({
          imageUrl: ResourceService.getInstance()
            .getTvSeasonPosterUrl({
              id: this.tvSeasonDetailViewModel.tvSeasonId,
              width: 320,
              version: this.tvSeasonDetailViewModel.data.posterVersion
            })
        })
          .width("100%")
          .height(400)
      }


      GridCol({
        span: {
          xs: 12,
          sm: 12,
          md: 8,
          lg: 8
        },
        offset: 0,
        order: 0
      }) {
        Column({ space: 10 }) {
          Text(this.tvSeasonDetailViewModel.data.title ? this.tvSeasonDetailViewModel.data.title : this.title)
            .fontColor($r("app.color.text_color1"))
            .fontSize(20)
          Text(this.tvSeasonDetailViewModel.data.year && this.tvSeasonDetailViewModel.data.year.length > 1 ?
          this.tvSeasonDetailViewModel.data.year :
            (this.tvSeasonDetailViewModel.data.premiered &&
              this.tvSeasonDetailViewModel.data.premiered.length > 1 ? this.tvSeasonDetailViewModel.data.premiered :
              " "))
            .fontColor($r("app.color.text_color1"))


          Flex({ wrap: FlexWrap.Wrap, space: { main: LengthMetrics.vp(5), cross: LengthMetrics.vp(5) } }) {
            Image($r("app.media.toplay"))
              .fillColor($r("app.color.point_color"))
              .padding(5)
              .width(28)
              .height(28)
              .onClick(async () => {


                this.tvSeasonDetailViewModel.play()
              })
            if (!this.tvSeasonDetailViewModel.loading) {
              Image($r("app.media.played"))
                .fillColor(this.tvSeasonDetailViewModel.viewed === 1 ? $r("app.color.point_color") : "#ffababab")
                .padding(5)
                .width(28)
                .height(28)
                .onClick(async () => {
                  this.tvSeasonDetailViewModel.toggleViewed()
                })
              // Image($r("app.media.edit"))
              //   .fillColor("#ffababab")
              //   .padding(5)
              //   .width(28)
              //   .height(28)
              //   .onClick(async () => {
              //   })
              Image($r("app.media.more"))
                .fillColor("#ffababab")
                .padding(5)
                .width(28)
                .height(28)
                .onClick(async () => {
                  let param: SheetDialogParam = new SheetDialogParam([{
                    name: "转到电视剧", handler: (operate) => {

                      let paramTv: TvDetailPageParam = {
                        id: this.tvSeasonDetailViewModel.data.tvId,
                      }
                      HMRouterMgr.push({
                        pageUrl: PageConstant.TV_DETAIL,
                        param: paramTv
                      })
                      operate.close()
                    }
                  }, {
                    name: "观看记录", handler: (operate) => {
                      logInfo(LogConstants.component, `点击了 `)
                      let param: ViewLogPageParam = {
                        tvSeasonId: this.tvSeasonDetailViewModel.tvSeasonId,
                        title: this.tvSeasonDetailViewModel.data.title
                      }
                      HMRouterMgr.push({ pageUrl: PageConstant.ViewLogPage, param: param })
                      operate.close()
                    }
                  }]);
                  DialogUtils.openSheetDialog(this.getUIContext(), param)
                })

              Row() {
                RateSelect({
                  rating: this.tvSeasonDetailViewModel.data.userRate,
                  ratingIndicator: true,
                  ratingStepSize: 0.5,
                  onChange: (value: number) => {
                    this.tvSeasonDetailViewModel.rate(value)
                  }
                })
              }.height(28)
              .alignItems(VerticalAlign.Center)
            }
          }

          Text(this.tvSeasonDetailViewModel.data.plot ?
          this.tvSeasonDetailViewModel.data.plot :
          this.tvSeasonDetailViewModel.data.outline)
            .attributeModifier(new DetailPlotModifier())
          GridRow({
            columns: 12,
            gutter: { x: 5, y: 10 },
            breakpoints: {
              value: ["400vp", "600vp", "800vp"],
              reference: BreakpointsReference.WindowSize
            },
            direction: GridRowDirection.Row
          }) {
            if (this.tvSeasonDetailViewModel.data.createTime) {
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
                Row({ space: 10 }) {
                  Text("收录时间")
                    .attributeModifier(new DetailLabelModifier())
                  Flex() {
                    Text(this.tvSeasonDetailViewModel.data.createTime)
                      .attributeModifier(new DetailValueModifier())
                  }
                  .layoutWeight(1)
                }
                .alignItems(VerticalAlign.Top)
                .width("100%")

              }
            }
            if (this.tvSeasonDetailViewModel.data.premiered) {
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
                Row({ space: 10 }) {
                  Text("发行时间")
                    .attributeModifier(new DetailLabelModifier())
                  Flex() {
                    Text(this.tvSeasonDetailViewModel.data.premiered)
                      .attributeModifier(new DetailValueModifier())
                  }
                  .layoutWeight(1)
                }
                .alignItems(VerticalAlign.Top)
                .width("100%")
              }

            }
            if (this.tvSeasonDetailViewModel.data.lastViewTime) {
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

                Row({ space: 10 }) {
                  Text("上一次观看")
                    .attributeModifier(new DetailLabelModifier())
                  Flex() {
                    Text(this.tvSeasonDetailViewModel.data.lastViewTime)
                      .attributeModifier(new DetailValueModifier())
                  }
                  .layoutWeight(1)
                }
                .width("100%")
                .alignItems(VerticalAlign.Top)

              }
            }

          }

        }
        .alignItems(HorizontalAlign.Start)

      }
      .padding({ left: 10, right: 10 })

      if (this.frame > 20 && this.tvSeasonDetailViewModel.actorAmount > 0) {
        GridCol({
          span: {
            xs: 12,
            sm: 12,
            md: 12,
            lg: 12
          },
          offset: 0,
          order: 0
        }) {
          Column({ space: 10 }) {
            Text("主演")
              .fontColor("#fff")
              .width("100%")
              .textAlign(TextAlign.Start)
            this.actorList()
          }
        }
        .padding(10)
      }
      if (this.frame > 30) {

        GridCol({
          span: {
            xs: 12,
            sm: 12,
            md: 12,
            lg: 12
          },
          offset: 0,
          order: 0
        }) {
          Column({ space: 10 }) {
            Text(`共${this.tvSeasonDetailViewModel.episodesAmount}集`)
              .fontColor("#fff")
              .width("100%")
              .textAlign(TextAlign.Start)
            this.episodeList()
          }
        }
        .padding(10)
      }
    }
    .width("100%")
    .onBreakpointChange((breakpoint) => {
    })

    //
    // Row() {
    //   Text(this.tvSeasonInfoData.tmdbRate)
    //   Text(this.tvSeasonInfoData.doubanRate)
    //   Text(this.tvSeasonInfoData.imdbRate)
    // }


  }

  @Builder
  episodeList() {
    Grid() {
      LazyForEach(this.tvSeasonDetailViewModel.episodesData, (item: BaseEntityData) => {
        GridItem() {
          TvEpisodeCard({ data: item as TvEpisodeSimpleInfoResponseVO })
        }

        .padding(5)
        .height(CommonConstants.getBoxConfigType(this.currentBreakpoint).tvEpisode.grid.height)
      }, (item: BaseEntityData) => JSON.stringify(item))
    }
    .scrollBar(BarState.Off)
    .columnsTemplate(CommonConstants.getBoxConfigType(this.currentBreakpoint).tvEpisode.grid.columnsTemplate)
    .columnsGap(10)
    .rowsGap(10)
    .scrollBar(BarState.Off)
    .width("100%")
  }

  @Builder
  actorList() {
    List({ space: 5 }) {
      LazyForEach(this.tvSeasonDetailViewModel.actorList, (item: BaseEntityData) => {
        ListItem() {
          ActorCard({ data: item as ActorListResponseVO })
        }

        .padding(5)
        .width(CommonConstants.getBoxConfigType(this.currentBreakpoint).actor.line.width)
        .height("100%")
      }, (item: BaseEntityData) => JSON.stringify(item))
    }
    .scrollBar(BarState.Off)
    .width("100%")
    .height(CommonConstants.getBoxConfigType(this.currentBreakpoint).actor.line.height)
    .listDirection(Axis.Horizontal)
  }

  build() {

    BaseDetailPage({
      title: this.tvSeasonDetailViewModel.data.title,
      backgroundImageUrl: ResourceService.getInstance()
        .getTvSeasonBackgroundUrl({
          id: this.tvSeasonDetailViewModel.tvSeasonId,
          version: this.tvSeasonDetailViewModel.data.backgroundVersion
        }),
      detailBuilder: () => {
        this.wrapperContentBuilder();
      },
      needRefresh: false
    })
      .width("100%")
      .height("100%")

  }
}


