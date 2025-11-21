import { HMRouter, HMRouterMgr } from '@hadss/hmrouter';
import { PageConstant } from '../../../constant/PageConstant';
import { EntityCollection, MovieGenre, MovieListResponseVO, MovieTag } from '../../../model/MovieData';
import { ResourceService } from '../../../service/ResourceService';
import { CoverImage } from '../../../components/CoverImage';
import { BaseDetailPage } from '../../../components/BaseDetailPage';
import { ActorCard } from '../../../components/card/ActorCard';
import { ActorListResponseVO } from '../../../model/ActorData';
import { BaseDatasource } from '../../../utils/BaseDatasource';
import { BaseEntityData } from '../../../model/BaseData';
import { LengthMetrics } from '@kit.ArkUI';
import { CollectionEntityDataItem, MovieDetailViewModel } from '../../../viewmodel/MovieDetailViewModel';
import { MovieCard } from '../../../components/card/MovieCard';
import { CommonConstants } from '../../../common/CommonConstants';
import { VideoPreviewList } from '../../../components/VideoPreviewList';

import { displaySync } from '@kit.ArkGraphics2D';
import {
  DetailLabelModifier,
  DetailPlotModifier,
  DetailValueModifier,
  DetailValueRandomColorModifier
} from '../../../style/DetailStyle';
import { LogConstants } from '../../../common/LogConstants';
import { logInfo } from '../../../utils/LogUtils';
import { AnimationUtils } from '../../../utils/AnimationUtils';
import { rateBuilder } from '../../../components/RateShowComponet';
import { MatchPageParam } from '../../match/MatchPage';
import { DialogUtils } from '../../../utils/DialogUtils';
import { SheetDialogParam, SheetOperate } from '../../../utils/dialog/Sheet';
import { TypeDetailPageParam } from '../../typeList/TypeListPage';
import { RateSelect } from '../../../components/RateSelectComponent';
import { CollectionDetailPageParam } from '../../collection/detail/CollectionDetailPage';
import { PlayerParam, PlayListItem } from '../../video/VideoPlayerPage';
import { EntityEditPageParam } from '../../entity/EntityEditPage';
import { ViewLogPageParam } from '../../viewLog/ViewLogPage';
import { NotificationUtils } from '../../../utils/NotificationUtils';
import { DownloadButton } from '../../../components/DownloadButton';

export interface MovieDetailPageParam {
  id: number;
  title?: string;
}

@Component
@Preview
@HMRouter({ pageUrl: PageConstant.MOVIE_DETAIL })
export struct MovieDetailPage {
  @State movieDetailViewModel: MovieDetailViewModel = new MovieDetailViewModel()
  @StorageProp('currentBreakpoint') currentBreakpoint: string = 'sm';
  private displaySync: displaySync.DisplaySync | undefined = undefined;
  @State frame: number = 0

  async aboutToAppear(): Promise<void> {
    let param = HMRouterMgr.getCurrentParam() as MovieDetailPageParam
    this.movieDetailViewModel.movieId = param.id

    await this.movieDetailViewModel.init(this.getUIContext())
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
    this.movieDetailViewModel.destroy()
    this.displaySync?.stop();
  }

  @Builder
  baseInfo() {
    Column({ space: 10 }) {
      Text(this.movieDetailViewModel.title)
        .fontColor($r("app.color.text_color1"))
        .fontSize(20)
      Row() {
        Text(this.movieDetailViewModel.data.year)
          .fontColor($r("app.color.text_color1"))
        Text(this.movieDetailViewModel.data.runtime)
          .fontColor($r("app.color.text_color1"))
      }


      Flex({ wrap: FlexWrap.Wrap, space: { main: LengthMetrics.vp(5), cross: LengthMetrics.vp(5) } }) {
        Image($r("app.media.toplay"))
          .fillColor($r("app.color.point_color"))
          .padding(5)
          .width(28)
          .height(28)
          .onClick(async () => {
            this.movieDetailViewModel.play()
          })
        if (!this.movieDetailViewModel.loading) {
          Image($r("app.media.played"))
            .fillColor(this.movieDetailViewModel.viewed === 1 ? $r("app.color.point_color") : "#ffababab")
            .padding(5)
            .width(28)
            .height(28)
            .onClick(async () => {
              this.movieDetailViewModel.toggleViewed()
              // connection.getDefaultNet().then((netHandle: connection.NetHandle) => {
              //   connection.getConnectionProperties(netHandle,
              //     (error: BusinessError, data: connection.ConnectionProperties) => {
              //       if (error) {
              //         console.error(`Failed to get connection properties. Code:${error.code}, message:${error.message}`);
              //         return;
              //       }
              //       console.info('Succeeded to get data: ' + JSON.stringify(data));
              //     })
              // });
            })
          Image($r("app.media.edit"))
            .fillColor("#ffababab")
            .padding(5)
            .width(28)
            .height(28)
            .onClick(async () => {
              let param: EntityEditPageParam = {
                id: this.movieDetailViewModel.movieId,
                title: this.movieDetailViewModel.data.title,
                type: "movie"
              }
              HMRouterMgr.push({ pageUrl: PageConstant.ENTITY_EDIT, param: param })
              // const documentSaveOptions = new picker.DocumentSaveOptions(); // 创建文件管理器选项实例
              // documentSaveOptions.newFileNames = ["DocumentViewPicker01.txt"]; // 保存文件名（可选）
              // const documentViewPicker = new picker.DocumentViewPicker(); // 创建文件选择器实例
              // let documentSaveResult: Array<string> = await documentViewPicker.save(documentSaveOptions)
              //
              // let URI = documentSaveResult[0];
              // console.info('documentViewPicker.save to file succeed and URI is:' + URI);

            })

          DownloadButton({
            downloadStatus: this.movieDetailViewModel.fileDownloadStatus,
            downloadProgress: this.movieDetailViewModel.fileDownloadProgress,
            download: () => {
              this.movieDetailViewModel.downloadFile()
            },
            resume: () => {
              this.movieDetailViewModel.downloadFileResume()
            },
            pause: () => {
              this.movieDetailViewModel.downloadFilePause()
            },
          })
          // Stack() {
          //   //暂停下载
          //   if (this.movieDetailViewModel.fileDownloadStatus === 0) {
          //     Progress({ value: this.movieDetailViewModel.fileDownloadProgress, total: 100, type: ProgressType.Ring })
          //       .style({ strokeWidth: 3, enableScanEffect: false })
          //       .color($r("app.color.point_color"))// .color({ colors:[[$r("app.color.point_color"),2],[$r("app.color.point_color"),2]] })
          //       .height("100%")
          //       .width("100%")
          //     Image($r("app.media.download"))
          //       .fillColor($r("app.color.point_color"))
          //       .padding(5)
          //       .width(28)
          //       .height(28)
          //   }
          //   else if(this.movieDetailViewModel.fileDownloadStatus === -1){
          //
          //   }
          //
          //   else {
          //     if (this.movieDetailViewModel.fileDownloadStatus === 1) {
          //       Progress({
          //         value: this.movieDetailViewModel.fileDownloadProgress,
          //         total: 100,
          //         type: ProgressType.Ring
          //       })
          //         .style({ strokeWidth: 3, enableScanEffect: true })
          //         .color($r("app.color.point_color"))// .color({ colors:[[$r("app.color.point_color"),2],[$r("app.color.point_color"),2]] })
          //         .height("100%")
          //         .width("100%")
          //     }
          //     Image($r("app.media.download"))
          //       .fillColor(this.movieDetailViewModel.fileDownloadStatus === 2 ? $r("app.color.point_color") :
          //         "#ffababab")
          //       .padding(5)
          //       .width(28)
          //       .height(28)
          //   }
          //
          // }
          // .width(28)
          // .height(28)
          // .onClick(async () => {
          //   if(this.movieDetailViewModel.fileDownloadStatus !== -1){
          //     return;
          //   }
          //   //下载文件
          //   DialogUtils.openConfirmDialog(this.getUIContext(), {
          //     title: `是否下载该影片至本地`,
          //     onConfirm: async () => {
          //       this.movieDetailViewModel.downloadFile()
          //     },
          //     onCancel() {
          //     }
          //   })
          // })

          Image($r("app.media.more"))
            .fillColor("#ffababab")
            .padding(5)
            .width(28)
            .height(28)
            .onClick(async () => {

              let param: SheetDialogParam = new SheetDialogParam([{
                name: "匹配", handler: (operate) => {
                  let param: MatchPageParam = {
                    entityId: this.movieDetailViewModel.movieId,
                    type: 1,
                    title: this.movieDetailViewModel.data.title
                  }
                  operate.close()
                  HMRouterMgr.push({ pageUrl: PageConstant.Match_Page, param: param })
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
                    movieId: this.movieDetailViewModel.movieId,
                    title: this.movieDetailViewModel.data.title
                  }
                  HMRouterMgr.push({ pageUrl: PageConstant.ViewLogPage, param: param })
                  operate.close()
                }
              }, {
                name: "测试", handler: (operate) => {
                  NotificationUtils.notificationText(getContext(this), new Date().getTime(), "123")
                  operate.close()
                }
              }]);
              DialogUtils.openSheetDialog(this.getUIContext(), param)
            })
          Row() {
            RateSelect({
              rating: this.movieDetailViewModel.data.userRate,
              ratingIndicator: true,
              ratingStepSize: 0.5,
              onChange: (value: number) => {
                this.movieDetailViewModel.rate(value)
              }
            })
          }.height(28)
          .alignItems(VerticalAlign.Center)
        }

        // .backgroundColor("#fff")
      }

      Text(this.movieDetailViewModel.data.plot ? this.movieDetailViewModel.data.plot :
        this.movieDetailViewModel.data.outline)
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
        if (this.movieDetailViewModel.data.createTime) {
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
                Text(this.movieDetailViewModel.data.createTime)
                  .attributeModifier(new DetailValueModifier())
              }
              .layoutWeight(1)
            }
            .alignItems(VerticalAlign.Top)
            .width("100%")

          }
        }
        if (this.movieDetailViewModel.data.premiered) {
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
              Text("发行时间").fontColor($r("app.color.text_color1"))
                .attributeModifier(new DetailLabelModifier())

              Flex() {
                Text(this.movieDetailViewModel.data.premiered).fontColor($r("app.color.text_color1"))
                  .attributeModifier(new DetailValueModifier())

              }
              .layoutWeight(1)
            }
            .alignItems(VerticalAlign.Top)
            .width("100%")
          }

        }
        if (this.movieDetailViewModel.data.lastViewTime) {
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
              Text("上一次观看").fontColor($r("app.color.text_color1"))
                .attributeModifier(new DetailLabelModifier())

              Flex() {
                Text(this.movieDetailViewModel.data.lastViewTime)
                  .attributeModifier(new DetailValueModifier())

              }
              .layoutWeight(1)
            }
            .width("100%")
            .alignItems(VerticalAlign.Top)

          }
        }
        if (this.movieDetailViewModel.data.genres.length > 0) {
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
              Text("类别").fontColor($r("app.color.text_color1"))
                .attributeModifier(new DetailLabelModifier())

              Flex({ wrap: FlexWrap.Wrap, space: { main: LengthMetrics.vp(5), cross: LengthMetrics.vp(5) } }) {
                ForEach(this.movieDetailViewModel.data.genres, (item: MovieGenre) => {
                  Text(item.genre)
                    .attributeModifier(new DetailValueRandomColorModifier(item.genreId))
                    .onClick(() => {
                      let param: TypeDetailPageParam = {
                        propertyName: '类别',
                        property: "genre",
                        propertyValue: item.genreId,
                        libraryId: this.movieDetailViewModel.data.libraryId,
                        libraryType: 1,
                        title: item.genre,
                      }
                      HMRouterMgr.push({
                        pageUrl: PageConstant.Type_Detail, param: param
                      })
                    })
                }, (item: MovieGenre) => {
                  return item.id.toString()
                })
              }

              .layoutWeight(1)
            }
            .width("100%")
            .alignItems(VerticalAlign.Top)

          }
        }
        if (this.movieDetailViewModel.data.tags.length > 0) {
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
              Text("标签").fontColor($r("app.color.text_color1"))
                .attributeModifier(new DetailLabelModifier())

              Flex({ wrap: FlexWrap.Wrap, space: { main: LengthMetrics.vp(5), cross: LengthMetrics.vp(5) } }) {
                ForEach(this.movieDetailViewModel.data.tags, (item: MovieTag) => {
                  Text(item.tag)
                    .attributeModifier(new DetailValueRandomColorModifier(item.tagId))
                    .onClick(() => {
                      let param: TypeDetailPageParam = {
                        propertyName: '标签',
                        property: "tag",
                        propertyValue: item.tagId,
                        title: item.tag,
                        libraryId: this.movieDetailViewModel.data.libraryId,
                        libraryType: 1
                      }
                      HMRouterMgr.push({
                        pageUrl: PageConstant.Type_Detail, param: param
                      })
                    })
                }, (item: MovieTag) => {
                  return item.id.toString()
                })
              }

              .layoutWeight(1)
            }
            .width("100%")
            .alignItems(VerticalAlign.Top)

          }
        }
        if (this.movieDetailViewModel.data.originalLanguageName) {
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
              Text("原始语言").fontColor($r("app.color.text_color1"))
                .attributeModifier(new DetailLabelModifier())

              Flex() {
                Text(this.movieDetailViewModel.data.originalLanguageName)
                  .attributeModifier(new DetailValueRandomColorModifier(this.movieDetailViewModel.data.originalLanguageName))

              }
              .layoutWeight(1)
            }
            .width("100%")
            .alignItems(VerticalAlign.Top)
          }
        }
        if (this.movieDetailViewModel.data.collections.length > 0) {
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

              Text("合集").fontColor($r("app.color.text_color1"))
                .attributeModifier(new DetailLabelModifier())

              Flex({ space: { cross: LengthMetrics.vp(5), main: LengthMetrics.vp(5) } }) {
                ForEach(this.movieDetailViewModel.data.collections, (item: EntityCollection) => {
                  Text(item.name)
                    .attributeModifier(new DetailValueRandomColorModifier(item.collectionId))
                    .onClick(() => {
                      let paramCollection: CollectionDetailPageParam = {
                        id: item.collectionId,
                        title: item.name
                      }
                      HMRouterMgr.push({
                        pageUrl: PageConstant.COLLECTION_DETAIL, param: paramCollection
                      })
                    })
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
        if (this.movieDetailViewModel.loading) {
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
  rateBox() {
    Column({ space: 10 }) {
      if (this.movieDetailViewModel.data.doubanRate) {
        rateBuilder($r("app.media.douban"), "#409E57",
          parseFloat(this.movieDetailViewModel.data.doubanRate), 10)
      }

      if (this.movieDetailViewModel.data.imdbRate) {
        rateBuilder($r("app.media.imdbLogo"), "#F6C700",
          parseFloat(this.movieDetailViewModel.data.imdbRate), 10)

      }
      if (this.movieDetailViewModel.data.tmdbRate) {
        rateBuilder($r("app.media.tmdbLogo"), "#0EB5DE",
          parseFloat(this.movieDetailViewModel.data.tmdbRate), 10)
      }
      if (this.movieDetailViewModel.data.dmmRate) {

        rateBuilder($r("app.media.dmm"), "#FFFFFF", this.movieDetailViewModel.data.dmmRate, 10)

      }
      if (this.movieDetailViewModel.data.fc2Rate) {
        rateBuilder($r("app.media.fc2Logo"), "#FFFFFF", this.movieDetailViewModel.data.fc2Rate, 10)
      }

    }.width("100%")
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
        Stack() {
          CoverImage({
            imageUrl: ResourceService.getInstance()
              .getMoviePosterUrl({
                id: this.movieDetailViewModel.movieId,
                width: 320,
                version: this.movieDetailViewModel.data.posterVersion
              })
          })
            .width("100%")
            .height(400)
            .id("poster")
          if (this.currentBreakpoint === 'xs' || this.currentBreakpoint === 'sm') {
            Row() {
              Blank()
                .hitTestBehavior(HitTestMode.None)
              Column() {
                this.rateBox()
              }
              .hitTestBehavior(HitTestMode.None)

              .width(50)
              .padding(10)
              .height("100%")

            }.width("100%").height(400)
            .hitTestBehavior(HitTestMode.None)

          }

        }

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

      }.padding({ left: 10, right: 10 })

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

        this.rateBox()

      }.padding(10)

      if (this.frame > 20 && this.movieDetailViewModel.actorAmount > 0) {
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
        .transition(AnimationUtils.detailBoxTransitionAnimation())
      }

      if (this.frame > 30 && this.movieDetailViewModel.previewList.length > 0) {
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
            VideoPreviewList({ previewList: this.movieDetailViewModel.previewList })
          }
        }
        .transition(AnimationUtils.detailBoxTransitionAnimation())
        .padding(10)
      }


      if (this.frame > 40 && this.movieDetailViewModel.otherList.length > 0) {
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
            VideoPreviewList({ previewList: this.movieDetailViewModel.otherList, title: "额外的视频" })
          }
        }
        .transition(AnimationUtils.detailBoxTransitionAnimation())
        .padding(10)
      }
      if (this.frame > 40 && this.movieDetailViewModel.interviewList.length > 0) {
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
            VideoPreviewList({ previewList: this.movieDetailViewModel.interviewList, title: "采访片段" })
          }
        }
        .transition(AnimationUtils.detailBoxTransitionAnimation())
        .padding(10)
      }
      if (this.frame > 40) {
        ForEach(this.movieDetailViewModel.collectionEntityDataList, (item: CollectionEntityDataItem) => {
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
              this.movieList(item.entityList)
            }
          }
          .padding(10)
          .transition(AnimationUtils.detailBoxTransitionAnimation())
        }, (item: CollectionEntityDataItem) => JSON.stringify(item))
      }
      if (this.frame > 50 && this.movieDetailViewModel.sameActorMovieData) {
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
            Text("更多" + this.movieDetailViewModel.sameActorMovieData.name)
              .fontColor("#fff")
              .width("100%")
              .textAlign(TextAlign.Start)
            this.movieList(this.movieDetailViewModel.sameActorMovieData.entityList)
          }
        }
        .padding(10)
        .transition(AnimationUtils.detailBoxTransitionAnimation())
      }

      if (this.frame > 60 && this.movieDetailViewModel.relationMovieData) {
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
            this.movieList(this.movieDetailViewModel.relationMovieData)
          }
        }
        .padding(10)
        .transition(AnimationUtils.detailBoxTransitionAnimation())
      }

      if (this.frame > 70 && this.movieDetailViewModel.sameNameMovieData) {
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
            this.movieList(this.movieDetailViewModel.sameNameMovieData)
          }
        }
        .padding(10)
        .transition(AnimationUtils.detailBoxTransitionAnimation())
      }

    }
    .width("100%")
  }

  @Builder
  actorList() {
    List({ space: 10 }) {
      LazyForEach(this.movieDetailViewModel.actorList, (item: BaseEntityData) => {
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
  movieList(movieList: BaseDatasource<MovieListResponseVO>) {
    List({ space: 10 }) {
      LazyForEach(movieList, (item: MovieListResponseVO) => {
        ListItem() {
          MovieCard({ data: item })
        }
        .gesture(LongPressGesture({ repeat: false })
          .onAction((event: GestureEvent) => {
            let param: SheetDialogParam = new SheetDialogParam([{
              name: "跳转播放",
              handler: (operate: SheetOperate) => {
                let param: PlayerParam = {
                  movieFileId:item.videoFileId,
                  title: (item as MovieListResponseVO).title,
                  playList: movieList.data.map((v: MovieListResponseVO) => {
                    let item: PlayListItem = {
                      title: v.title,
                      movieFileId: v.videoFileId,
                      posterUrl: ResourceService.getInstance()
                        .getMoviePosterUrl({
                          id:  v.id,
                          width: 320,
                          version: v.posterVersion
                        })
                    }
                    return item;
                  }),
                  posterUrl: ResourceService.getInstance()
                    .getMoviePosterUrl({
                      id: item.id,
                      width: 320,
                      version:item.posterVersion
                    }),
                }
                HMRouterMgr.push({
                  pageUrl: PageConstant.VideoPlayerPage,
                  param
                })
                operate.close()
              }
            }])
            DialogUtils.openSheetDialog(this.getUIContext(), param)
          }))

        .width(CommonConstants.getBoxConfigType(this.currentBreakpoint).movie.line.width)
        .height("100%")
      }, (item: BaseEntityData) => JSON.stringify(item))
    }
    .scrollBar(BarState.Off)
    .width("100%")
    .height(CommonConstants.getBoxConfigType(this.currentBreakpoint).movie.line.height)
    .listDirection(Axis.Horizontal)
  }

  build() {

    BaseDetailPage({
      title: this.movieDetailViewModel.title,
      backgroundImageUrl: ResourceService.getInstance()
        .getMovieBackgroundUrl({
          id: this.movieDetailViewModel.movieId,
          version: this.movieDetailViewModel.data.backgroundVersion
        }),
      detailBuilder: () => {
        this.wrapperContentBuilder();
      },
    })
      .width("100%")
      .height("100%")

  }
}


