import { HMRouter, HMRouterMgr } from '@hadss/hmrouter';
import { PageConstant } from '../../../constant/PageConstant';
import { ResourceService } from '../../../service/ResourceService';
import { CoverImage } from '../../../components/CoverImage';
import { BaseDetailPage } from '../../../components/BaseDetailPage';
import { MovieListResponseVO } from '../../../model/MovieData';
import { TvListResponseVO } from '../../../model/TvData';
import { BaseEntityData } from '../../../model/BaseData';
import { MovieCard } from '../../../components/card/MovieCard';
import { TvCard } from '../../../components/card/TvCard';
import { DetailLabelModifier, DetailValueRandomColorModifier } from '../../../style/DetailStyle';
import { ActorDetailViewModel } from '../../../viewmodel/ActorDetailViewModel';
import { CommonConstants } from '../../../common/CommonConstants';
import { LengthMetrics } from '@kit.ArkUI';
import { SheetDialogParam } from '../../../utils/dialog/Sheet';
import { DialogUtils } from '../../../utils/DialogUtils';
import { logInfo } from '../../../utils/LogUtils';
import { LogConstants } from '../../../common/LogConstants';
import { RateSelect } from '../../../components/RateSelectComponent';
import { AnimationUtils } from '../../../utils/AnimationUtils';
import { ActorEditPageParam } from '../edit/ActorEditPage';


export interface ActorDetailPageParam {
  id: number;
  title: string;
}


@Component
@Preview
@HMRouter({ pageUrl: PageConstant.ACTOR_DETAIL })
export struct ActorDetailPage {
  @State actorDetailViewModel: ActorDetailViewModel = new ActorDetailViewModel()
  @StorageProp('currentBreakpoint') currentBreakpoint: string = 'sm';
  //背景图片
  @State imageBackgroundPixelMap: PixelMap | null = null;
  scroller: Scroller = new Scroller()
  @State title: string = ''

  async aboutToAppear(): Promise<void> {
    let param = HMRouterMgr.getCurrentParam() as ActorDetailPageParam
    this.actorDetailViewModel.actorId = param.id
    this.title = param.title
    await this.actorDetailViewModel.init(this.getUIContext())


  }

  aboutToDisappear(): void {
    this.actorDetailViewModel.destroy()
  }

  @Builder
  baseInfo() {

    Column({ space: 10 }) {
      Text(this.actorDetailViewModel.data.name ? this.actorDetailViewModel.data.name : this.title)
        .fontColor($r("app.color.text_color1"))
        .fontSize(22)
        .width("100%")
        .textAlign(TextAlign.Start)
      Text(this.actorDetailViewModel.data.birthday)
        .fontColor($r("app.color.text_color1"))
        .width("100%")
        .fontSize(18)
        .textAlign(TextAlign.Start)
        .transition(AnimationUtils.detailBoxTransitionAnimation())
      Text(this.actorDetailViewModel.data.placeOfBirth)
        .fontColor($r("app.color.text_color1"))
        .width("100%")
        .fontSize(18)
        .textAlign(TextAlign.Start)
        .transition(AnimationUtils.detailBoxTransitionAnimation())

      Flex({ wrap: FlexWrap.Wrap, space: { main: LengthMetrics.vp(5), cross: LengthMetrics.vp(5) } }) {
        Image($r("app.media.toplay"))
          .fillColor($r("app.color.point_color"))
          .padding(5)
          .width(28)
          .height(28)
          .onClick(async () => {
            this.actorDetailViewModel.play()
          })
        if (!this.actorDetailViewModel.loading) {
          Image($r("app.media.edit"))
            .fillColor("#ffababab")
            .padding(5)
            .width(28)
            .height(28)
            .onClick(async () => {
              let param: ActorEditPageParam = {
                id: this.actorDetailViewModel.actorId,
                name: this.actorDetailViewModel.data.name,
              }
              HMRouterMgr.push({ pageUrl: PageConstant.ACTOR_EDIT, param: param })
              // const documentSaveOptions = new picker.DocumentSaveOptions(); // 创建文件管理器选项实例
              // documentSaveOptions.newFileNames = ["DocumentViewPicker01.txt"]; // 保存文件名（可选）
              // const documentViewPicker = new picker.DocumentViewPicker(); // 创建文件选择器实例
              // let documentSaveResult: Array<string> = await documentViewPicker.save(documentSaveOptions)
              //
              // let URI = documentSaveResult[0];
              // console.info('documentViewPicker.save to file succeed and URI is:' + URI);





            })
          Image($r("app.media.refresh_info"))
            .fillColor(this.actorDetailViewModel.isRefreshScraper ? $r("app.color.point_color") : "#ffababab")
            .padding(5)
            .width(28)
            .height(28)
            .rotate({
              x: 0,
              y: 0,
              z: 1,
              angle: this.actorDetailViewModel.refreshRotateAngle
            })
            .onClick(async () => {
              if (this.actorDetailViewModel.isRefreshScraper) {
                return;
              }
              this.actorDetailViewModel.refreshScraper(this.getUIContext())


            })
          Image($r("app.media.more"))
            .fillColor("#ffababab")
            .padding(5)
            .width(28)
            .height(28)
            .onClick(async () => {

              let param: SheetDialogParam = new SheetDialogParam([{
                name: "文件详情", handler: (operate) => {
                  logInfo(LogConstants.component, `点击了 `)
                  operate.close()
                }
              }]);
              DialogUtils.openSheetDialog(this.getUIContext(), param)
            })


          Row() {
            RateSelect({
              rating: this.actorDetailViewModel.data.userRate,
              ratingIndicator: true,
              ratingStepSize: 0.5,
              onChange: (value: number) => {
                this.actorDetailViewModel.rate(value)
              }
            })
          }.height(28)
          .alignItems(VerticalAlign.Center)
        }

        // .backgroundColor("#fff")
      }

      Text(this.actorDetailViewModel.data.plot)
        .fontColor($r("app.color.text_color1"))
        .fontSize(14)
      GridRow({
        columns: 12,
        gutter: { x: 5, y: 10 },
        breakpoints: {
          value: ["400vp", "600vp", "800vp"],
          reference: BreakpointsReference.WindowSize
        },
        direction: GridRowDirection.Row
      }) {

        if (this.actorDetailViewModel.data.height) {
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
              Text("身高").fontColor($r("app.color.text_color1"))
                .attributeModifier(new DetailLabelModifier())

              Text(`${this.actorDetailViewModel.data.height}cm`)
                .attributeModifier(new DetailValueRandomColorModifier("身高"))
                .onClick(() => {
                  // HMRouterMgr.push({
                  //   pageUrl: PageConstant.Type_Detail, param: {
                  //     propertyName: '类别',
                  //     property: "genre",
                  //     propertyValue: item.genreId,
                  //     libraryId: this.movieDetailViewModel.movieInfoData.libraryId,
                  //     libraryType: 1
                  //   }
                  // })
                })
                .layoutWeight(1)
            }
            .width("100%")
            .alignItems(VerticalAlign.Top)

          }
        }
        if (this.actorDetailViewModel.data.cup) {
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
              Text("罩杯").fontColor($r("app.color.text_color1"))
                .attributeModifier(new DetailLabelModifier())

              Text(`${this.actorDetailViewModel.data.cup}`)
                .attributeModifier(new DetailValueRandomColorModifier(this.actorDetailViewModel.data.cup))
                .onClick(() => {
                  // HMRouterMgr.push({
                  //   pageUrl: PageConstant.Type_Detail, param: {
                  //     propertyName: '类别',
                  //     property: "genre",
                  //     propertyValue: item.genreId,
                  //     libraryId: this.movieDetailViewModel.movieInfoData.libraryId,
                  //     libraryType: 1
                  //   }
                  // })
                })
                .layoutWeight(1)
            }
            .width("100%")
            .alignItems(VerticalAlign.Top)

          }
        }
        if (this.actorDetailViewModel.data.bust) {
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
              Text("胸围").fontColor($r("app.color.text_color1"))
                .attributeModifier(new DetailLabelModifier())

              Text(`${this.actorDetailViewModel.data.bust}cm`)
                .attributeModifier(new DetailValueRandomColorModifier("胸围"))
                .onClick(() => {
                  // HMRouterMgr.push({
                  //   pageUrl: PageConstant.Type_Detail, param: {
                  //     propertyName: '类别',
                  //     property: "genre",
                  //     propertyValue: item.genreId,
                  //     libraryId: this.movieDetailViewModel.movieInfoData.libraryId,
                  //     libraryType: 1
                  //   }
                  // })
                })
                .layoutWeight(1)
            }
            .width("100%")
            .alignItems(VerticalAlign.Top)

          }
        }
        if (this.actorDetailViewModel.data.waist) {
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
              Text("腰围").fontColor($r("app.color.text_color1"))
                .attributeModifier(new DetailLabelModifier())

              Text(`${this.actorDetailViewModel.data.waist}cm`)
                .attributeModifier(new DetailValueRandomColorModifier("腰围"))
                .onClick(() => {
                  // HMRouterMgr.push({
                  //   pageUrl: PageConstant.Type_Detail, param: {
                  //     propertyName: '类别',
                  //     property: "genre",
                  //     propertyValue: item.genreId,
                  //     libraryId: this.movieDetailViewModel.movieInfoData.libraryId,
                  //     libraryType: 1
                  //   }
                  // })
                })
                .layoutWeight(1)
            }
            .width("100%")
            .alignItems(VerticalAlign.Top)

          }
        }
        if (this.actorDetailViewModel.data.hips) {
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
              Text("臀围").fontColor($r("app.color.text_color1"))
                .attributeModifier(new DetailLabelModifier())

              Text(`${this.actorDetailViewModel.data.hips}cm`)
                .attributeModifier(new DetailValueRandomColorModifier("臀围"))
                .onClick(() => {
                  // HMRouterMgr.push({
                  //   pageUrl: PageConstant.Type_Detail, param: {
                  //     propertyName: '类别',
                  //     property: "genre",
                  //     propertyValue: item.genreId,
                  //     libraryId: this.movieDetailViewModel.movieInfoData.libraryId,
                  //     libraryType: 1
                  //   }
                  // })
                })
                .layoutWeight(1)
            }
            .width("100%")
            .alignItems(VerticalAlign.Top)

          }
        }
        if (this.actorDetailViewModel.data.hobby && this.actorDetailViewModel.data.hobby !== '---') {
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
              Text("爱好").fontColor($r("app.color.text_color1"))
                .attributeModifier(new DetailLabelModifier())

              Text(`${this.actorDetailViewModel.data.hobby}`)
                .attributeModifier(new DetailValueRandomColorModifier("爱好"))
                .onClick(() => {
                  // HMRouterMgr.push({
                  //   pageUrl: PageConstant.Type_Detail, param: {
                  //     propertyName: '类别',
                  //     property: "genre",
                  //     propertyValue: item.genreId,
                  //     libraryId: this.movieDetailViewModel.movieInfoData.libraryId,
                  //     libraryType: 1
                  //   }
                  // })
                })
                .layoutWeight(1)
            }
            .width("100%")
            .alignItems(VerticalAlign.Top)

          }
        }
        if (this.actorDetailViewModel.data.deathday) {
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
              Text("去世日期").fontColor($r("app.color.text_color1"))
                .attributeModifier(new DetailLabelModifier())

              Text(`${this.actorDetailViewModel.data.deathday}`)
                .attributeModifier(new DetailValueRandomColorModifier("去世日期"))
                .onClick(() => {

                })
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
            .getActorPosterUrl({
              id: this.actorDetailViewModel.actorId,
              width: 320,
              version: this.actorDetailViewModel.data.thumbVersion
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
        Stack() {

          this.baseInfo()


        }
        .alignContent(Alignment.TopStart)

      }


      if (this.actorDetailViewModel.movieListCount > 0) {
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

            Tabs({ index: 0 }) {
              if (this.actorDetailViewModel.movieListCount > 0) {
                TabContent() {
                  Grid() {
                    LazyForEach(this.actorDetailViewModel.movieList, (item: BaseEntityData) => {
                      GridItem() {
                        MovieCard({ data: item as MovieListResponseVO })
                      }
                      .height(CommonConstants.getBoxConfigType(this.currentBreakpoint).movie.grid.height)
                    }, (item: BaseEntityData) => JSON.stringify(item))
                  }
                  .columnsTemplate(CommonConstants.getBoxConfigType(this.currentBreakpoint).movie.grid.columnsTemplate)
                  .columnsGap(10)
                  .nestedScroll({
                    scrollForward: NestedScrollMode.PARENT_FIRST,
                    scrollBackward: NestedScrollMode.SELF_FIRST
                  })
                  .rowsGap(10)
                  .scrollBar(BarState.Off)
                  // .height("100%")
                  .layoutWeight(1)
                  .width("100%")
                  .padding({ top: 2, left: 16, right: 16 })
                }.tabBar(this.tabBuilder(0, "相关影片"))
              }
              if (this.actorDetailViewModel.tvListCount > 0) {
                TabContent() {
                  Grid() {
                    LazyForEach(this.actorDetailViewModel.tvList, (item: BaseEntityData) => {
                      GridItem() {
                        TvCard({ data: item as TvListResponseVO })
                      }
                      .height(CommonConstants.getBoxConfigType(this.currentBreakpoint).tv.grid.height)
                    }, (item: BaseEntityData) => JSON.stringify(item))
                  }
                  .columnsTemplate(CommonConstants.getBoxConfigType(this.currentBreakpoint).tv.grid.columnsTemplate)
                  .columnsGap(10)
                  .nestedScroll({
                    scrollForward: NestedScrollMode.PARENT_FIRST,
                    scrollBackward: NestedScrollMode.SELF_FIRST
                  })
                  .rowsGap(10)
                  .scrollBar(BarState.Off)
                  // .height("100%")
                  .layoutWeight(1)
                  .width("100%")
                  .padding({ top: 2, left: 16, right: 16 })
                }.tabBar(this.tabBuilder(1, "相关电视剧"))
              }
            }
            .onChange((index: number) => {
              this.actorDetailViewModel.selectedIndex = index
            })

            // Text("相关影片")
            //   .fontColor("#fff")
            //   .width("100%")
            //   .textAlign(TextAlign.Start)
            //   .padding({ left: 10 })

          }
        }
      }



    }.width("100%")
    .onBreakpointChange((breakpoint) => {
    })

  }

  @Builder
  tabBuilder(index: number, name: string) {
    Column() {
      Text(name)
        .fontColor(this.actorDetailViewModel.selectedIndex === index ? "#fff" : "#ffb1b1b1")
        .fontSize(14)
      // .fontWeight(this.selectedIndex === index ? 500 : 400)
    }.width('100%')
  }

  @Builder
  wrapperContentBuilder() {
    Stack() {
      this.contentBuilder()

      RelativeContainer() {
        if (this.actorDetailViewModel.loading) {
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

  build() {
    BaseDetailPage({
      title: this.actorDetailViewModel.data.name,
      backgroundImageUrl: ResourceService.getInstance()
        .getActorPosterUrl({
          id: this.actorDetailViewModel.actorId,
          width: 1080,
          quality: 0.1,
          version: this.actorDetailViewModel.data.thumbVersion
        }),
      detailBuilder: () => {
        this.wrapperContentBuilder();
      },
      onRefreshHandle: () => {

      }
    })
      .width("100%")
      .height("100%")

  }
}


