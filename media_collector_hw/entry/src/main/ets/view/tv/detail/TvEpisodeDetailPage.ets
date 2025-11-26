import { HMRouter, HMRouterMgr } from '@hadss/hmrouter';
import { PageConstant } from '../../../constant/PageConstant';
import { ResourceService } from '../../../service/ResourceService';
import { CoverImage } from '../../../components/CoverImage';
import { BaseDetailPage } from '../../../components/BaseDetailPage';
import { ActorCard } from '../../../components/card/ActorCard';
import { ActorListResponseVO } from '../../../model/ActorData';
import { BaseEntityData } from '../../../model/BaseData';
import { LengthMetrics } from '@kit.ArkUI';
import { TvEpisodeDetailViewModel } from '../../../viewmodel/TvEpisodeDetailViewModel';
import { CommonConstants } from '../../../common/CommonConstants';
import { DetailLabelModifier, DetailPlotModifier, DetailValueModifier } from '../../../style/DetailStyle';
import { DialogUtils, } from '../../../utils/DialogUtils';
import { SheetDialogParam } from '../../../utils/dialog/Sheet';
import { VideoPreviewList } from '../../../components/VideoPreviewList';
import { RateSelect } from '../../../components/RateSelectComponent';
import { TvDetailPageParam } from './TvDetailPage';
import { TvSeasonDetailPageParam } from './TvSeasonDetailPage';
import { displaySync } from '@kit.ArkGraphics2D';
import { LogConstants } from '../../../common/LogConstants';
import { logInfo } from '../../../utils/LogUtils';
import { ViewLogPageParam } from '../../viewLog/ViewLogPage';

export interface TvEpisodeDetailPageParam {
  id: number;
  title?: string;
}

@Component
@Preview
@HMRouter({ pageUrl: PageConstant.TV_EPISODE_DETAIL })
export struct TvEpisodeDetailPage {
  @State tvEpisodeDetailViewModel: TvEpisodeDetailViewModel = new TvEpisodeDetailViewModel()
  @StorageProp('currentBreakpoint') currentBreakpoint: string = 'sm';
  @State title: string = ''
  private displaySync: displaySync.DisplaySync | undefined = undefined;
  @State frame: number = 0
  async aboutToAppear(): Promise<void> {
    let param = HMRouterMgr.getCurrentParam() as TvEpisodeDetailPageParam
    this.tvEpisodeDetailViewModel.tvEpisodeId = param.id
    this.title = param.title ? param.title : '';
    await this.tvEpisodeDetailViewModel.init(this.getUIContext())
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
    this.tvEpisodeDetailViewModel.destroy()
    this.displaySync?.stop();
  }

  @Builder
  wrapperContentBuilder() {
    Stack() {
      this.contentBuilder()

      RelativeContainer() {
        if (this.tvEpisodeDetailViewModel.loading) {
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
            .getTvEpisodePosterUrl({
              id: this.tvEpisodeDetailViewModel.tvEpisodeId,
              width: 320,
              version: this.tvEpisodeDetailViewModel.data.posterVersion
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
          Text(this.tvEpisodeDetailViewModel.data.title ? this.tvEpisodeDetailViewModel.data.title : this.title)

            .fontColor($r("app.color.text_color1"))
            .fontSize(20)
          Text(this.tvEpisodeDetailViewModel.data.year && this.tvEpisodeDetailViewModel.data.year.length > 1 ?
          this.tvEpisodeDetailViewModel.data.year :
            (this.tvEpisodeDetailViewModel.data.premiered &&
              this.tvEpisodeDetailViewModel.data.premiered.length > 1 ? this.tvEpisodeDetailViewModel.data.premiered :
              " "))
            .fontColor($r("app.color.text_color1"))

          Flex({ wrap: FlexWrap.Wrap, space: { main: LengthMetrics.vp(5), cross: LengthMetrics.vp(5) } }) {
            Image($r("app.media.toplay"))
              .fillColor($r("app.color.point_color"))
              .padding(5)
              .width(28)
              .height(28)
              .onClick(async () => {
                this.tvEpisodeDetailViewModel.play()
              })
            if (!this.tvEpisodeDetailViewModel.loading) {
              Image($r("app.media.played"))
                .fillColor(this.tvEpisodeDetailViewModel.viewed === 1 ? $r("app.color.point_color") : "#ffababab")
                .padding(5)
                .width(28)
                .height(28)
                .onClick(async () => {
                  this.tvEpisodeDetailViewModel.toggleViewed()
                })
              // Image($r("app.media.edit"))
              //   .fillColor("#ffababab")
              //   .padding(5)
              //   .width(28)
              //   .height(28)
              //   .onClick(async () => {
              //   })
              Stack() {

                if (this.tvEpisodeDetailViewModel.fileDownloadStatus === 0) {
                  Progress({ value: this.tvEpisodeDetailViewModel.fileDownloadProgress, total: 100, type: ProgressType.Ring })
                    .style({ strokeWidth: 3, enableScanEffect: false })
                    .color($r("app.color.point_color"))// .color({ colors:[[$r("app.color.point_color"),2],[$r("app.color.point_color"),2]] })
                    .height("100%")
                    .width("100%")
                  Image($r("app.media.download_pause"))
                    .fillColor($r("app.color.point_color"))
                    .padding(5)
                    .width(28)
                    .height(28)
                } else {
                  if (this.tvEpisodeDetailViewModel.fileDownloadStatus === 1) {
                    Progress({
                      value: this.tvEpisodeDetailViewModel.fileDownloadProgress,
                      total: 100,
                      type: ProgressType.Ring
                    })
                      .style({ strokeWidth: 3, enableScanEffect: true })
                      .color($r("app.color.point_color"))// .color({ colors:[[$r("app.color.point_color"),2],[$r("app.color.point_color"),2]] })
                      .height("100%")
                      .width("100%")
                  }
                  Image($r("app.media.download"))
                    .fillColor(this.tvEpisodeDetailViewModel.fileDownloadStatus === 2 ? $r("app.color.point_color") :
                      "#ffababab")
                    .padding(5)
                    .width(28)
                    .height(28)
                }

              }
              .width(28)
              .height(28)
              .onClick(async () => {
                if(this.tvEpisodeDetailViewModel.fileDownloadStatus !== -1){
                  return;
                }
                //下载文件
                DialogUtils.openConfirmDialog(this.getUIContext(), {
                  title: `是否下载该影片至本地`,
                  onConfirm: async () => {
                    this.tvEpisodeDetailViewModel.downloadFile()
                  },
                  onCancel() {
                  }
                })
              })
              Image($r("app.media.more"))
                .fillColor("#ffababab")
                .padding(5)
                .width(28)
                .height(28)
                .onClick(async () => {
                  let param: SheetDialogParam = new SheetDialogParam([{
                    name: "转到季", handler: (operate) => {

                      let paramTvSeason: TvSeasonDetailPageParam = {
                        id: this.tvEpisodeDetailViewModel.data.tvSeasonInfo.id,
                      }
                      HMRouterMgr.push({ pageUrl: PageConstant.TV_SEASON_DETAIL, param: paramTvSeason })
                      operate.close()

                    }
                  },
                    {
                      name: "转到电视剧", handler: (operate) => {
                      let paramTv: TvDetailPageParam = {
                        id: this.tvEpisodeDetailViewModel.data.tvId,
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
                          tvEpisodeId: this.tvEpisodeDetailViewModel.tvEpisodeId,
                          title: this.tvEpisodeDetailViewModel.data.title
                        }
                        HMRouterMgr.push({ pageUrl: PageConstant.ViewLogPage, param: param })
                        operate.close()
                      }
                    }]);
                  DialogUtils.openSheetDialog(this.getUIContext(), param)


                })

              Row() {
                RateSelect({
                  rating: this.tvEpisodeDetailViewModel.data.userRate,
                  ratingIndicator: true,
                  ratingStepSize: 0.5,
                  onChange: (value: number) => {
                    this.tvEpisodeDetailViewModel.rate(value)
                  }
                })
              }.height(28)
              .alignItems(VerticalAlign.Center)
            }
          }

          Text(this.tvEpisodeDetailViewModel.data.plot ?
          this.tvEpisodeDetailViewModel.data.plot :
          this.tvEpisodeDetailViewModel.data.outline)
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
            if (this.tvEpisodeDetailViewModel.data.createTime) {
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
                    Text(this.tvEpisodeDetailViewModel.data.createTime)
                      .attributeModifier(new DetailValueModifier())
                  }
                  .layoutWeight(1)
                }
                .alignItems(VerticalAlign.Top)
                .width("100%")

              }
            }
            if (this.tvEpisodeDetailViewModel.data.premiered) {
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
                    Text(this.tvEpisodeDetailViewModel.data.premiered)
                      .attributeModifier(new DetailValueModifier())
                  }
                  .layoutWeight(1)
                }
                .alignItems(VerticalAlign.Top)
                .width("100%")
              }

            }
            if (this.tvEpisodeDetailViewModel.data.lastViewTime) {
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
                  Text("上一次观看").attributeModifier(new DetailLabelModifier())
                  Flex() {
                    Text(this.tvEpisodeDetailViewModel.data.lastViewTime)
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
      .padding({ left:10,right:10 })


      if (this.frame > 20 && this.tvEpisodeDetailViewModel.actorAmount > 0) {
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

      if (this.frame > 30 && this.tvEpisodeDetailViewModel.previewList &&
        this.tvEpisodeDetailViewModel.previewList.length > 0) {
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
          Column() {
            VideoPreviewList({ previewList: this.tvEpisodeDetailViewModel.previewList })
          }
        }
        .padding(10)
      }


    }
    .width("100%")

  }

  @Builder
  actorList() {
    List({ space: 5 }) {
      LazyForEach(this.tvEpisodeDetailViewModel.actorList, (item: BaseEntityData) => {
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
      title: this.tvEpisodeDetailViewModel.data.title,
      backgroundImageUrl: ResourceService.getInstance()
        .getTvEpisodeBackgroundUrl({
          id: this.tvEpisodeDetailViewModel.tvEpisodeId,
          version: this.tvEpisodeDetailViewModel.data.backgroundVersion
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


