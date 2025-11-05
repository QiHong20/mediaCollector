import { HMRouter, HMRouterMgr } from '@hadss/hmrouter';
import { PageConstant } from '../../../constant/PageConstant';
import { EntityCollection, TvGenre, TvListResponseVO, TvSeasonSimpleResponseVO, TvTag } from '../../../model/TvData';
import { ResourceService } from '../../../service/ResourceService';
import { CoverImage } from '../../../components/CoverImage';
import { BaseDetailPage } from '../../../components/BaseDetailPage';
import { ActorCard } from '../../../components/card/ActorCard';
import { ActorListResponseVO } from '../../../model/ActorData';
import { BaseDatasource } from '../../../utils/BaseDatasource';
import { BaseEntityData } from '../../../model/BaseData';
import { LengthMetrics } from '@kit.ArkUI';
import { CollectionEntityDataItem, TvDetailViewModel } from '../../../viewmodel/TvDetailViewModel';
import { TvCard } from '../../../components/card/TvCard';
import { CommonConstants } from '../../../common/CommonConstants';
import { TvSeasonCard } from '../../../components/card/TvSeasonCard';
import { displaySync } from '@kit.ArkGraphics2D';
import {
  DetailLabelModifier,
  DetailPlotModifier,
  DetailValueModifier,
  DetailValueRandomColorModifier
} from '../../../style/DetailStyle';
import { rateBuilder } from '../../../components/RateShowComponet';
import { LogConstants } from '../../../common/LogConstants';
import { logInfo } from '../../../utils/LogUtils';
import { MatchPageParam } from '../../match/MatchPage';
import { DialogUtils } from '../../../utils/DialogUtils';
import { SheetDialogParam } from '../../../utils/dialog/Sheet';
import { TypeDetailPageParam } from '../../typeList/TypeListPage';
import { RateSelect } from '../../../components/RateSelectComponent';
import { EntityEditPageParam } from '../../movie/edit/MovieEditPage';
import { ViewLogPageParam } from '../../viewLog/ViewLogPage';

export interface TvDetailPageParam {
  id: number;
  title?: string;
}

@Component
@Preview
@HMRouter({ pageUrl: PageConstant.TV_DETAIL })
export struct TvDetailPage {
  @State tvDetailViewModel: TvDetailViewModel = new TvDetailViewModel()
  @StorageProp('currentBreakpoint') currentBreakpoint: string = 'sm';
  private displaySync: displaySync.DisplaySync | undefined = undefined;
  @State frame: number = 0
  @State title: string = ''

  async aboutToAppear(): Promise<void> {
    let param = HMRouterMgr.getCurrentParam() as TvDetailPageParam
    this.tvDetailViewModel.tvId = param.id
    this.title = param.title ? param.title : '';
    await this.tvDetailViewModel.init(this.getUIContext())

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
    this.tvDetailViewModel.destroy()
    this.displaySync?.stop();
  }

  @Builder
  baseInfo() {

    Column({ space: 10 }) {
      Text(this.tvDetailViewModel.data.title ? this.tvDetailViewModel.data.title : this.title)
        .fontColor($r("app.color.text_color1"))
        .fontSize(20)
      Text(this.tvDetailViewModel.data.year && this.tvDetailViewModel.data.year.length > 1 ?
      this.tvDetailViewModel.data.year :
        (this.tvDetailViewModel.data.premiered &&
          this.tvDetailViewModel.data.premiered.length > 1 ? this.tvDetailViewModel.data.premiered : " "))
        .fontColor($r("app.color.text_color1"))


      Flex({ wrap: FlexWrap.Wrap, space: { main: LengthMetrics.vp(5), cross: LengthMetrics.vp(5) } }) {
        Image($r("app.media.toplay"))
          .fillColor($r("app.color.point_color"))
          .padding(5)
          .width(28)
          .height(28)
          .onClick(async () => {
            this.tvDetailViewModel.play()
          })
        if (!this.tvDetailViewModel.loading) {
          Image($r("app.media.played"))
            .fillColor(this.tvDetailViewModel.viewed === 1 ? $r("app.color.point_color") : "#ffababab")
            .padding(5)
            .width(28)
            .height(28)
            .onClick(async () => {
              this.tvDetailViewModel.toggleViewed()
            })
          Image($r("app.media.edit"))
            .fillColor("#ffababab")
            .padding(5)
            .width(28)
            .height(28)
            .onClick(async () => {
              let param: EntityEditPageParam = {
                id: this.tvDetailViewModel.tvId,
                title: this.tvDetailViewModel.data.title,
                type: "tv"
              }
              HMRouterMgr.push({ pageUrl: PageConstant.ENTITY_EDIT, param: param })
            })
          Image($r("app.media.more"))
            .fillColor("#ffababab")
            .padding(5)
            .width(28)
            .height(28)
            .onClick(async () => {

              let param: SheetDialogParam = new SheetDialogParam([{
                name: "匹配", handler: (operate) => {
                  let param: MatchPageParam = {
                    entityId: this.tvDetailViewModel.tvId,
                    type: 3,
                    title: this.tvDetailViewModel.data.title
                  }
                  HMRouterMgr.push({ pageUrl: PageConstant.Match_Page, param: param })
                  operate.close()
                }
              }, {
                name: "文件详情", handler: (operate) => {
                  logInfo(LogConstants.component, `点击了 `)
                  operate.close()

                }
              }, {
                name: "观看记录", handler: (operate) => {
                  logInfo(LogConstants.component, `点击了 `)
                  let param: ViewLogPageParam = {
                    tvId: this.tvDetailViewModel.tvId,
                    title: this.tvDetailViewModel.data.title
                  }
                  HMRouterMgr.push({ pageUrl: PageConstant.ViewLogPage, param: param })
                  operate.close()
                }
              }]);
              DialogUtils.openSheetDialog(this.getUIContext(), param)


            })
          // Rating({ rating: this.tvDetailViewModel.data.userRate, indicator: false })
          //   .stars(5)
          //   .stepSize(0.5)// .margin({ top: 24 })
          //   .onChange((value: number) => {
          //     //TODO 评分
          //   })
          Row() {
            RateSelect({
              rating: this.tvDetailViewModel.data.userRate,
              ratingIndicator: true,
              ratingStepSize: 0.5,
              onChange: (value: number) => {
                this.tvDetailViewModel.rate(value)
              }
            })
          }.height(28)
          .alignItems(VerticalAlign.Center)
        }
      }

      Text(this.tvDetailViewModel.data.plot ? this.tvDetailViewModel.data.plot :
      this.tvDetailViewModel.data.outline)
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
        if (this.tvDetailViewModel.data.createTime) {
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
                Text(this.tvDetailViewModel.data.createTime)
                  .attributeModifier(new DetailValueModifier())

              }
              .layoutWeight(1)
            }
            .alignItems(VerticalAlign.Top)
            .width("100%")

          }
        }
        if (this.tvDetailViewModel.data.premiered) {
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
              Text("发行时间").attributeModifier(new DetailLabelModifier())
              Flex() {
                Text(this.tvDetailViewModel.data.premiered)
                  .attributeModifier(new DetailValueModifier())

              }
              .layoutWeight(1)
            }
            .alignItems(VerticalAlign.Top)
            .width("100%")
          }

        }
        if (this.tvDetailViewModel.data.lastViewTime) {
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
                Text(this.tvDetailViewModel.data.lastViewTime)
                  .attributeModifier(new DetailValueModifier())

              }
              .layoutWeight(1)
            }
            .width("100%")
            .alignItems(VerticalAlign.Top)

          }
        }
        if (this.tvDetailViewModel.data.tags.length > 0) {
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
              Text("标签").attributeModifier(new DetailLabelModifier())
              Flex({ wrap: FlexWrap.Wrap, space: { main: LengthMetrics.vp(5), cross: LengthMetrics.vp(5) } }) {
                ForEach(this.tvDetailViewModel.data.tags, (item: TvTag) => {
                  Text(item.tag)
                    .attributeModifier(new DetailValueRandomColorModifier(item.tagId))
                    .onClick(() => {
                      let param: TypeDetailPageParam = {
                        propertyName: '标签',
                        property: "tag",
                        propertyValue: item.tagId,
                        libraryId: this.tvDetailViewModel.data.libraryId,
                        libraryType: 3,
                        title: item.tag,
                      }
                      HMRouterMgr.push({
                        pageUrl: PageConstant.Type_Detail, param: param
                      })

                    })
                }, (item: TvTag) => {
                  return item.id.toString()
                })
              }

              .layoutWeight(1)
            }
            .width("100%")
            .alignItems(VerticalAlign.Top)

          }
        }
        if (this.tvDetailViewModel.data.genres.length > 0) {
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
              Text("类别").attributeModifier(new DetailLabelModifier())
              Flex({ wrap: FlexWrap.Wrap, space: { main: LengthMetrics.vp(5), cross: LengthMetrics.vp(5) } }) {
                ForEach(this.tvDetailViewModel.data.genres, (item: TvGenre) => {
                  Text(item.genre)
                    .attributeModifier(new DetailValueRandomColorModifier(item.genreId))
                    .onClick(() => {
                      let param: TypeDetailPageParam = {
                        propertyName: '类别',
                        property: "genre",
                        propertyValue: item.genreId,
                        libraryId: this.tvDetailViewModel.data.libraryId,
                        libraryType: 3,
                        title: item.genre,
                      }
                      HMRouterMgr.push({
                        pageUrl: PageConstant.Type_Detail, param: param
                      })

                    })
                }, (item: TvGenre) => {
                  return item.id.toString()
                })
              }

              .layoutWeight(1)
            }
            .width("100%")
            .alignItems(VerticalAlign.Top)

          }
        }
        if (this.tvDetailViewModel.data.originalLanguageName) {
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
              Text("原始语言").attributeModifier(new DetailLabelModifier())
              Flex() {
                Text(this.tvDetailViewModel.data.originalLanguageName)
                  .attributeModifier(new DetailValueRandomColorModifier(this.tvDetailViewModel.data.originalLanguageName))

              }
              .layoutWeight(1)
            }
            .width("100%")
            .alignItems(VerticalAlign.Top)
          }
        }
        if (this.tvDetailViewModel.data.collections?.length > 0) {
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

              Text("合集").attributeModifier(new DetailLabelModifier())
              Flex({ space: { cross: LengthMetrics.vp(5), main: LengthMetrics.vp(5) } }) {
                ForEach(this.tvDetailViewModel.data.collections, (item: EntityCollection) => {
                  Text(item.name)
                    .attributeModifier(new DetailValueRandomColorModifier(item.collectionId))

                }, (item: EntityCollection) => {
                  return item.id.toString()
                })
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

  @Builder
  wrapperContentBuilder() {
    Stack() {
      this.contentBuilder()

      RelativeContainer() {
        if (this.tvDetailViewModel.loading) {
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
      .width("100%")
      .hitTestBehavior(HitTestMode.None)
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
            .getTvPosterUrl({
              id: this.tvDetailViewModel.tvId,
              width: 320,
              version: this.tvDetailViewModel.data.posterVersion
            })
        })
          .width("100%")
          .height(400)
      }

      GridCol({
        span: {
          xs: 12,
          sm: 12,
          md: 7,
          lg: 7
        },
        offset: 0,
        order: 0
      }) {
        this.baseInfo()
      }
      .padding({ left: 10, right: 10 })

      GridCol({
        span: {
          xs: 0,
          sm: 0,
          md: 1,
          lg: 1
        },
        offset: 0,
        order: 0
      }) {
        Column({ space: 10 }) {
          if (this.tvDetailViewModel.data.doubanRate) {
            rateBuilder($r("app.media.douban"), "#409E57",
              this.tvDetailViewModel.data.doubanRate, 10)
          }

          if (this.tvDetailViewModel.data.imdbRate) {
            rateBuilder($r("app.media.imdbLogo"), "#F6C700",
              this.tvDetailViewModel.data.imdbRate, 10)

          }
          if (this.tvDetailViewModel.data.tmdbRate) {
            rateBuilder($r("app.media.tmdbLogo"), "#0EB5DE",
              this.tvDetailViewModel.data.tmdbRate, 10)
          }

        }.width("100%")

      }.padding(10)

      if (this.frame > 10) {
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
            Text("季")
              .fontColor("#fff")
              .width("100%")
              .textAlign(TextAlign.Start)
            this.seasonList()
          }
        }
        .padding(10)
      }

      if (this.frame > 20 && this.tvDetailViewModel.actorAmount > 0) {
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
        ForEach(this.tvDetailViewModel.collectionEntityDataList, (item: CollectionEntityDataItem) => {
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
              Text(item.name)
                .fontColor("#fff")
                .width("100%")
                .textAlign(TextAlign.Start)
              this.tvList(item.entityList)
            }
          }
          .padding(10)
        }, (item: CollectionEntityDataItem) => JSON.stringify(item))
      }
      if (this.frame > 40 && this.tvDetailViewModel.sameActorTvData) {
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
            Text("更多" + this.tvDetailViewModel.sameActorTvData.name)
              .fontColor("#fff")
              .width("100%")
              .textAlign(TextAlign.Start)
            this.tvList(this.tvDetailViewModel.sameActorTvData.entityList)
          }
        }
        .padding(10)
      }

      if (this.frame > 50 && this.tvDetailViewModel.relationTvData) {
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
            Text("相似类型")
              .fontColor("#fff")
              .width("100%")
              .textAlign(TextAlign.Start)
            this.tvList(this.tvDetailViewModel.relationTvData)
          }
        }
        .padding(10)
      }

      if (this.frame > 60 && this.tvDetailViewModel.sameNameTvData) {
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
            Text("相似名称")
              .fontColor("#fff")
              .width("100%")
              .textAlign(TextAlign.Start)
            this.tvList(this.tvDetailViewModel.sameNameTvData)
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
    //   Text(this.tvInfoData.tmdbRate)
    //   Text(this.tvInfoData.doubanRate)
    //   Text(this.tvInfoData.imdbRate)
    // }


  }

  @Builder
  seasonList() {
    List({ space: 5 }) {
      ForEach(this.tvDetailViewModel.data.seasons, (item: BaseEntityData) => {
        ListItem() {
          TvSeasonCard({ data: item as TvSeasonSimpleResponseVO })
        }

        .padding(5)
        .width(CommonConstants.getBoxConfigType(this.currentBreakpoint).tvSeason.line.width)
        .height("100%")
      }, (item: BaseEntityData) => JSON.stringify(item))
    }
    .scrollBar(BarState.Off)
    .width("100%")
    .height(CommonConstants.getBoxConfigType(this.currentBreakpoint).tvSeason.line.height)
    .listDirection(Axis.Horizontal)
  }

  @Builder
  actorList() {
    List({ space: 5 }) {
      LazyForEach(this.tvDetailViewModel.actorList, (item: BaseEntityData) => {
        ListItem() {
          ActorCard({ data: item as ActorListResponseVO })
        }
        .width(CommonConstants.getBoxConfigType(this.currentBreakpoint).actor.line.width)
        .height("100%")
      }, (item: BaseEntityData) => JSON.stringify(item))
    }
    .scrollBar(BarState.Off)
    .width("100%")
    .height(CommonConstants.getBoxConfigType(this.currentBreakpoint).actor.line.height)
    .listDirection(Axis.Horizontal)
  }

  @Builder
  tvList(tvList: BaseDatasource<TvListResponseVO>) {
    List({ space: 5 }) {
      LazyForEach(tvList, (item: BaseEntityData) => {
        ListItem() {
          TvCard({ data: item as TvListResponseVO })
        }

        .padding(5)
        .width(this.currentBreakpoint === "sm" ? 130 : 180)
        .height("100%")
      }, (item: BaseEntityData) => JSON.stringify(item))
    }
    .scrollBar(BarState.Off)
    .width("100%")
    .height(this.currentBreakpoint === "sm" ? 200 : 300)
    .listDirection(Axis.Horizontal)
  }

  build() {

    BaseDetailPage({
      title: this.tvDetailViewModel.data.title,
      backgroundImageUrl: ResourceService.getInstance()
        .getTvBackgroundUrl({
          id: this.tvDetailViewModel.tvId,
          version: this.tvDetailViewModel.data.backgroundVersion
        }),
      detailBuilder: () => {
        this.wrapperContentBuilder();
      },
    })
      .width("100%")
      .height("100%")

  }
}


