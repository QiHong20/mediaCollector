import { HMRouter, HMRouterMgr } from '@hadss/hmrouter';
import { PageConstant } from '../../../constant/PageConstant';
import { ResourceService } from '../../../service/ResourceService';
import { CoverImage } from '../../../components/CoverImage';
import { BaseDetailPage } from '../../../components/BaseDetailPage';
import { BaseEntityData } from '../../../model/BaseData';
import { CollectionDetailViewModel } from '../../../viewmodel/CollectionDetailViewModel';
import { SortSelectPopupBuilder } from '../../../components/dialog/CustomSelectComponent';
import { ListFilterSelect } from '../../../components/dialog/CustomFilterComponent';

import { MovieCard } from '../../../components/card/MovieCard';
import { MovieListResponseVO } from '../../../model/MovieData';
import { TvCard } from '../../../components/card/TvCard';
import { TvListResponseVO } from '../../../model/TvData';
import { CartoonListResponseVO } from '../../../model/CartoonData';
import { CartoonCard } from '../../../components/card/CartoonCard';
import { CommonConstants } from '../../../common/CommonConstants';
import { LogConstants } from '../../../common/LogConstants';
import { logInfo } from '../../../utils/LogUtils';
import { LengthMetrics } from '@kit.ArkUI';
import { DialogUtils } from '../../../utils/DialogUtils';
import { SheetDialogParam } from '../../../utils/dialog/Sheet';
import { RateSelect } from '../../../components/RateSelectComponent';
import { AnimationUtils } from '../../../utils/AnimationUtils';

export interface CollectionDetailPageParam {
  id: number;
  title: string;
}

@Component
@Preview
@HMRouter({ pageUrl: PageConstant.COLLECTION_DETAIL })
export struct CollectionDetailPage {
  @State collectionDetailViewModel: CollectionDetailViewModel = new CollectionDetailViewModel()
  @StorageProp('currentBreakpoint') currentBreakpoint: string = 'sm';
  @State title: string = ''

  dialogController: CustomDialogController = new CustomDialogController({
    builder: ListFilterSelect({
      listPageViewModel: this.collectionDetailViewModel,
    }),
    autoCancel: true,
    onWillDismiss: (dismissDialogAction: DismissDialogAction) => {
      console.info("reason=" + JSON.stringify(dismissDialogAction.reason))
      console.log("dialog onWillDismiss")

      if (this.collectionDetailViewModel.optionsChanged) {
        this.collectionDetailViewModel.search()
        this.collectionDetailViewModel.optionsChanged = false;
      }

      if (dismissDialogAction.reason == DismissReason.PRESS_BACK) {
        dismissDialogAction.dismiss()
      }
      if (dismissDialogAction.reason == DismissReason.TOUCH_OUTSIDE) {
        dismissDialogAction.dismiss()
      }
    },
    alignment: DialogAlignment.Center,
    offset: { dx: 0, dy: -20 },
    gridCount: 4,
    showInSubWindow: false,
    isModal: true,
    customStyle: true,
    cornerRadius: 0,
  })
  selectController = new CustomDialogController({
    builder: SortSelectPopupBuilder({
      listPageViewModel: this.collectionDetailViewModel,
    }),
    autoCancel: true,
    onWillDismiss: (dismissDialogAction: DismissDialogAction) => {
      console.info("reason=" + JSON.stringify(dismissDialogAction.reason))
      console.log("dialog onWillDismiss")
      if (dismissDialogAction.reason == DismissReason.PRESS_BACK) {
        dismissDialogAction.dismiss()
      }
      if (dismissDialogAction.reason == DismissReason.TOUCH_OUTSIDE) {
        dismissDialogAction.dismiss()
      }
    },
    alignment: DialogAlignment.Center,
    // alignment: DialogAlignment.TopStart,
    offset: { dx: 0, dy: -20 },
    // offset: { dx: xOffset, dy: (event.target.area.globalPosition.y as number) + 30 },
    gridCount: 4,
    showInSubWindow: false,
    isModal: true,
    customStyle: true,
    cornerRadius: 0,
  })

  async aboutToAppear(): Promise<void> {
    let param = HMRouterMgr.getCurrentParam() as CollectionDetailPageParam
    this.collectionDetailViewModel.collectionId = param.id
    this.title = param.title
    await this.collectionDetailViewModel.init()
  }

  @Builder
  baseInfo() {
    Column({ space: 10 }) {
      Text(this.collectionDetailViewModel.data.name ? this.collectionDetailViewModel.data.name : this.title)
        .fontColor($r("app.color.text_color1"))
        .fontSize(20)
      Flex({ wrap: FlexWrap.Wrap, space: { main: LengthMetrics.vp(5), cross: LengthMetrics.vp(5) } }) {
        Image($r("app.media.toplay"))
          .fillColor($r("app.color.point_color"))
          .padding(5)
          .width(28)
          .height(28)
          .onClick(async () => {
            this.collectionDetailViewModel.play()
          })
        if (!this.collectionDetailViewModel.loading) {
          Image($r("app.media.edit"))
            .fillColor("#ffababab")
            .padding(5)
            .width(28)
            .height(28)
            .onClick(async () => {
            })
            .transition(AnimationUtils.detailBoxTransitionAnimation(300))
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
            .transition(AnimationUtils.detailBoxTransitionAnimation(300))


          Row() {
            RateSelect({
              rating: this.collectionDetailViewModel.data.userRate,
              ratingIndicator: true,
              ratingStepSize: 0.5,
              onChange: (value: number) => {
                this.collectionDetailViewModel.rate(value)
              }
            })
          }.height(28)
          .alignItems(VerticalAlign.Center)
          .transition(AnimationUtils.detailBoxTransitionAnimation(300))
        }
      }

    }
    .alignItems(HorizontalAlign.Start)
  }

  @Builder
  contentBuilder() {
    // Scroll() {
    Column() {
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
            customBackgroundColor: $r("app.color.background_color1"),
            imageUrl: ResourceService.getInstance()
              .getCollectionPosterUrl({
                id: this.collectionDetailViewModel.collectionId,
                width: 320,
                version: this.collectionDetailViewModel.data.posterVersion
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
          this.baseInfo();
        }
        .padding(10)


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
            Row({ space: 5 }) {
              Image($r("app.media.filter"))
                .fillColor("#fff")
                .width(20)
                .height(20)
                .onClick((event) => {
                  logInfo(LogConstants.component, `event is ${JSON.stringify(event)}`)
                  this.collectionDetailViewModel.currentProperty2 = undefined
                  this.dialogController.open()
                })
                .visibility(this.collectionDetailViewModel.property1Options.length <= 1 &&
                  this.collectionDetailViewModel.property2Options.length <= 0 ? Visibility.None :
                Visibility.Visible)

              Row() {
                Text(this.collectionDetailViewModel.selectSortOption.itemLabel)
                  .fontColor($r("app.color.text_color_selected"))
                Image($r("app.media.select_icon"))
                  .fillColor($r("app.color.text_color_selected"))
                  .width(10)
                  .height(10)

              }.onClick((event) => {
                // LogUtil.info(`event is ${JSON.stringify(event)}`)
                this.selectController.open()
              })

              TextInput()
                .borderColor($r("app.color.text_color_selected"))
                .fontColor($r("app.color.text_color_selected"))
                .borderRadius(10)
                .outlineColor($r("app.color.text_color_selected"))
                .border({
                  width: 1,
                  style: BorderStyle.Solid,
                  radius: 10,
                  color: $r("app.color.text_color_selected")
                })
                .width(150)
                .fontSize(10)
                .padding({ top: 0, bottom: 0 })
                .foregroundColor($r("app.color.text_color_selected"))// .margin({top:5,bottom:5})
                .height(25)
                .onChange((text: string) => {
                  this.collectionDetailViewModel.keyword = text
                  this.collectionDetailViewModel.search()
                })

              Text(`${this.collectionDetailViewModel.total}`)
                .fontColor("#fff")

            }.width("100%")
          }

        }
        .padding(10)

      }
      .width("100%")


      if (this.collectionDetailViewModel.libraryType === 1) {
        Grid() {
          LazyForEach(this.collectionDetailViewModel.datasource, (item: BaseEntityData) => {
            GridItem() {
              MovieCard({ data: item as MovieListResponseVO })
            }
            .height(CommonConstants.getBoxConfigType(this.currentBreakpoint).movie.grid.height)
          }, (item: BaseEntityData) => JSON.stringify(item))
        }
        .columnsTemplate(CommonConstants.getBoxConfigType(this.currentBreakpoint).movie.grid.columnsTemplate)
        .columnsGap(10)
        .nestedScroll({ scrollForward: NestedScrollMode.PARENT_FIRST, scrollBackward: NestedScrollMode.SELF_FIRST })
        .rowsGap(10)
        .scrollBar(BarState.Off)
        .height("100%")
        // .layoutWeight(1)
        // .constraintSize({
        //   minHeight:CommonConstants.getBoxConfigType(this.currentBreakpoint).movie.grid.height,
        //   maxHeight:"100%"
        // })
        .width("100%")
        .padding({ top: 2, left: 16, right: 16 })
        .transition(AnimationUtils.detailBoxTransitionAnimation())
      } else if (this.collectionDetailViewModel.libraryType === 2) {
        Grid() {
          LazyForEach(this.collectionDetailViewModel.datasource, (item: BaseEntityData) => {
            GridItem() {
              CartoonCard({ data: item as CartoonListResponseVO })
            }
            .height(CommonConstants.getBoxConfigType(this.currentBreakpoint).cartoon.grid.height)

          }, (item: BaseEntityData) => JSON.stringify(item))
        }
        .columnsTemplate(CommonConstants.getBoxConfigType(this.currentBreakpoint).cartoon.grid.columnsTemplate)

        .columnsGap(10)
        .nestedScroll({ scrollForward: NestedScrollMode.PARENT_FIRST, scrollBackward: NestedScrollMode.SELF_FIRST })
        .rowsGap(10)
        .scrollBar(BarState.Off)
        .height("100%")
        .width("100%")
        .padding({ top: 2, left: 16, right: 16 })
        .transition(AnimationUtils.detailBoxTransitionAnimation())
      } else if (this.collectionDetailViewModel.libraryType === 3) {
        Grid() {
          LazyForEach(this.collectionDetailViewModel.datasource, (item: BaseEntityData) => {
            GridItem() {
              TvCard({ data: item as TvListResponseVO })
            }
            .height(CommonConstants.getBoxConfigType(this.currentBreakpoint).tv.grid.height)

          }, (item: BaseEntityData) => JSON.stringify(item))
        }
        .columnsTemplate(CommonConstants.getBoxConfigType(this.currentBreakpoint).tv.grid.columnsTemplate)
        .columnsGap(10)
        .nestedScroll({ scrollForward: NestedScrollMode.PARENT_FIRST, scrollBackward: NestedScrollMode.SELF_FIRST })
        .rowsGap(10)
        .scrollBar(BarState.Off)
        .height("100%")
        .width("100%")
        .padding({ top: 2, left: 16, right: 16 })
        .transition(AnimationUtils.detailBoxTransitionAnimation())
      }

    }.justifyContent(FlexAlign.Start);


    // }

  }

  @Builder
  wrapperContentBuilder() {
    Stack() {
      this.contentBuilder()

      RelativeContainer() {
        if (this.collectionDetailViewModel.loading) {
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
      title: this.collectionDetailViewModel.data.name,
      backgroundImageUrl: ResourceService.getInstance()
        .getCollectionPosterUrl({
          width: 1080,
          quality: 0.1,
          id: this.collectionDetailViewModel.collectionId,
          version: this.collectionDetailViewModel.data.backgroundVersion
        }),
      detailBuilder: () => {
        this.wrapperContentBuilder();
      },
      needRefresh: true,
      onRefreshHandle: async () => {
        await this.collectionDetailViewModel.init();
      }
    })
      .width("100%")
      .height("100%")

  }
}


