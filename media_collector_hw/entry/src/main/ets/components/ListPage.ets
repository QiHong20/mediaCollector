import { BaseEntityData } from '../model/BaseData';
import { ListPageViewModel } from '../viewmodel/base/ListPageViewModel';
import { SortSelectPopupBuilder } from './dialog/CustomSelectComponent';
import { ListFilterSelect } from './dialog/CustomFilterComponent';
import { JSON } from '@kit.ArkTS';
import { customRefreshComponent, doNothing } from './BaseDetailPage';
import { ComponentContent } from '@kit.ArkUI';
import { LogConstants } from '../common/LogConstants';
import { logInfo } from '../utils/LogUtils';
import { EntityEditPageParam } from '../view/entity/EntityEditPage';
import { HMRouterMgr } from '@hadss/hmrouter';
import { PageConstant } from '../constant/PageConstant';
import { DialogUtils } from '../utils/DialogUtils';
import { SheetDialogParam } from '../utils/dialog/Sheet';
import { BatchRenamePageParam, EntityRenameData } from '../view/batchRename/BatchRenamePage';


@Component
@Preview
export struct ListPage {
  @Prop listPageViewModel: ListPageViewModel;
  @BuilderParam entityCardBuilder: (data: BaseEntityData) => void = doNothing;
  @Prop @Watch("onLibraryChange") libraryId: number;
  @State refreshing: boolean = false;
  @Prop gridItemHeight?: number;
  @Prop gridColumnsTemplate?: string;
  @Prop gridColumnsGap: number = 10;
  @Prop gridRowsGap: number = 20;
  @Prop canMultiSelect: boolean = false;
  @StorageProp('currentBreakpoint') currentBreakpoint: string = 'sm';
  private refreshContentNode?: ComponentContent<Object> = undefined
  //左上角筛选弹出框控制器
  filterDialogController: CustomDialogController = new CustomDialogController({
    builder: ListFilterSelect({
      listPageViewModel: this.listPageViewModel,
    }),
    autoCancel: true,
    onWillDismiss: (dismissDialogAction: DismissDialogAction) => {
      console.info("reason=" + JSON.stringify(dismissDialogAction.reason))
      console.log("dialog onWillDismiss")

      if (this.listPageViewModel.optionsChanged) {
        this.listPageViewModel.search()
        this.listPageViewModel.optionsChanged = false;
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
      listPageViewModel: this.listPageViewModel,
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

  async onLibraryChange() {
    this.init()
  }

  async init() {
    this.listPageViewModel.init(this.libraryId)
  }

  async aboutToAppear(): Promise<void> {
    let uiContext = this.getUIContext();
    this.refreshContentNode = new ComponentContent(uiContext, wrapBuilder(customRefreshComponent))
    this.init()
  }

  aboutToDisappear(): void {
    this.listPageViewModel.destroy()
  }



  @Builder
  multiSelectBox() {
    Row({ space: 5 }) {
      Image($r("app.media.selected"))// .fillColor(this.listPageViewModel.selectedItemId.length===this.listPageViewModel.datasource.totalCount()?$r("app.color.point_color"):"#fff")
        .fillColor("#fff")
        .width(20)
        .height(20)

        .onClick(async () => {
          this.listPageViewModel.selectAll()

        })
      Blank()
      Image($r("app.media.edit"))
        .fillColor("#fff")
        .padding(5)
        .width(28)
        .height(28)
        .onClick(async () => {
          let param: EntityEditPageParam = {
            idList: this.listPageViewModel.selectedItemId,
            type: this.listPageViewModel.entityType
          }
          HMRouterMgr.push({ pageUrl: PageConstant.ENTITY_EDIT, param: param })
        })
      Image($r("app.media.plus"))
        .fillColor("#fff")
        .padding(5)
        .width(28)
        .height(28)
        .onClick(async () => {
          let param: SheetDialogParam = new SheetDialogParam([{
            name: "添加至播放列表",
            handler: (operate) => {
              operate.close()
            }
          }, {
            name: "添加至收藏集",
            handler: (operate) => {
              operate.close()
            }
          }])
          DialogUtils.openSheetDialog(this.getUIContext(), param)
        })
      Image($r("app.media.setting"))
        .fillColor("#fff")
        .padding(5)
        .width(28)
        .height(28)
        .onClick(async () => {
          logInfo(LogConstants.component, `打开`)
          let param: SheetDialogParam = new SheetDialogParam([{
            name: "修改名称",
            handler: (operate) => {
              operate.close()

              let param: BatchRenamePageParam = {
                data: this.listPageViewModel.getSelectedItemList()
                  .map(v => {
                    let entityRenameData = new EntityRenameData();
                    entityRenameData.title = v.title ?? '';
                    entityRenameData.titleAfter = v.title ?? '';
                    entityRenameData.id = v.id;
                    return entityRenameData;
                  }),
                libraryId: this.listPageViewModel.libraryId ?? 0,
                type: this.listPageViewModel.libraryType
              }
              HMRouterMgr.push({ pageUrl: PageConstant.BatchRename, param: param })
              this.listPageViewModel.cancelSelect()

            }
          }])
          DialogUtils.openSheetDialog(this.getUIContext(), param)
        })
      Blank()
      Image($r("app.media.cancel_selected"))
        .fillColor("#fff")
        .padding(5)
        .width(28)
        .height(28)
        .onClick(async () => {
          this.listPageViewModel.cancelSelect()

        })
    }
    .alignItems(VerticalAlign.Center)
    .justifyContent(FlexAlign.Center)
    .width("100%")
    .padding({
      top: 5,
      bottom: 5,
      left: 15,
      right: 15
    })
    .height("100%")
    .backgroundColor($r("app.color.background_color1"))

  }

  @Builder
  headerBox() {
    Row({ space: 5 }) {
      //过滤图标
      Column() {
        Image($r("app.media.filter"))
          .fillColor(this.listPageViewModel.selectedProperty2.length > 0 ||
            this.listPageViewModel.selectedProperty1.property !== 'all' ? $r("app.color.point_color") : "#fff")
          .width(18)
          .height(18)
      }
      .onClick((event) => {
        //打开筛选
        logInfo(LogConstants.component, `event is ${JSON.stringify(event)}`)
        this.listPageViewModel.currentProperty2 = undefined
        this.filterDialogController.open()
      })
      .visibility(this.listPageViewModel.property1Options.length <= 1 &&
        this.listPageViewModel.property2Options.length <= 0 ? Visibility.None : Visibility.Visible)
      .padding(5)

      if (this.listPageViewModel.sortOptions.length > 0) {
        Row() {
          Text(this.listPageViewModel.selectSortOption.itemLabel)
            .fontColor($r("app.color.text_color_selected"))
            .fontSize(14)

          Image($r("app.media.select_icon"))
            .fillColor($r("app.color.text_color_selected"))
            .width(10)
            .height(10)

        }.onClick((event) => {
          // LogUtil.info(`event is ${JSON.stringify(event)}`)
          this.selectController.open()
        })
        .padding({
          top: 5,
          right: 5,
          left: 0,
          bottom: 5
        })
      }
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
        .height(20)
        .onChange((text: string) => {
          this.listPageViewModel.keyword = text
          this.listPageViewModel.search()
        })

      Text(`${this.listPageViewModel.total}`)
        .fontColor("#fff")
        .fontSize(14)

      Blank()
      Image(this.listPageViewModel.gridMode ? $r("app.media.line") : $r("app.media.grid"))
        .fillColor($r("app.color.point_color"))
        .height(20)
        .height(20)
        .padding(3)
        .onClick(() => {
          // grid line 切换
          this.listPageViewModel.gridMode = !this.listPageViewModel.gridMode;
        })

    }
    .alignItems(VerticalAlign.Center)
    .width("100%")
    .height("100%s")
    .padding(5)
  }

  build() {
    Refresh({ refreshing: $$this.refreshing, refreshingContent: this.refreshContentNode }) {
      Column() {
        //头部
        Stack() {
          if (this.listPageViewModel.selectMode) {
            this.multiSelectBox()
          } else {
            this.headerBox();
          }
        }
        .width("100%")
        .height(40)

        Stack() {
          if (this.listPageViewModel.loading) {
            Row() {
              LoadingProgress()
                .height(50)
                .width(50)
                .color($r("app.color.point_color"))
            }.layoutWeight(1)
            .width("100%")
            .justifyContent(FlexAlign.Center)
            .alignItems(VerticalAlign.Center)
          }
          if (!this.listPageViewModel.loading) {
            Grid() {
              LazyForEach(this.listPageViewModel.datasource, (item: BaseEntityData, index: number) => {
                GridItem() {
                  Stack() {
                    if (!this.listPageViewModel.gridMode) {
                      LineEntity({ data: item })
                    }
                    Row() {
                      this.entityCardBuilder(item)
                    }
                    .width("100%")
                    .height("100%")
                    .opacity(this.listPageViewModel.gridMode ? 1 : 0)

                  }.width("100%")
                  .height("100%")

                }
                .onClick(() => {
                  if (this.listPageViewModel.selectMode) {
                    this.listPageViewModel.selectedItem(item)
                    return true;
                  }
                  return false;
                })
                .gesture(LongPressGesture().onAction(() => {
                  if (!this.canMultiSelect) {
                    return;
                  }

                  this.listPageViewModel.selectedItem(item)
                }))
                .height(this.listPageViewModel.gridMode ?
                  (this.gridItemHeight ? this.gridItemHeight : (this.currentBreakpoint === 'sm' ? 180 : 250)) : 80)
              }, (item: BaseEntityData) => JSON.stringify(item))

            }
            .onReachEnd(() => {
              this.listPageViewModel.nextPage()
            })
            .columnsTemplate(this.listPageViewModel.gridMode ? (this.gridColumnsTemplate ? this.gridColumnsTemplate :
              (this.currentBreakpoint === 'sm' ? '1fr 1fr 1fr' : '1fr 1fr 1fr 1fr 1fr')) : "1fr")
            .columnsGap(this.gridColumnsGap)
            .rowsGap(this.gridRowsGap)
            .scrollBar(BarState.Off)
            // .height("100%")
            .layoutWeight(1)
            .width("100%")
            .padding({
              top: 2,
              left: 16,
              right: 16,
              bottom: 60
            })
          }

        }

      }
      .height("100%")
      .width("100%")
      .backgroundColor($r("app.color.background_color3"))
    }

    .onRefreshing(async () => {
      try {
        await this.listPageViewModel.search()
      } catch (e) {
      } finally {
        this.refreshing = false;
      }
    })
    .height("100%")
    .width("100%")
  }
}

@Component
export struct LineEntity {
  @Prop data: BaseEntityData;

  build() {
    Row({ space: 10 }) {
      Column() {
        Text(this.data.title)
          .fontColor("#fff")
          .fontSize(14)
          .hitTestBehavior(HitTestMode.None)
      }.layoutWeight(1)
      .justifyContent(FlexAlign.Center)
      .height("100%")

      if (this.data.year) {
        Text(this.data.year)
          .fontColor("#ffbababa")
          .fontSize(14)
          .hitTestBehavior(HitTestMode.None)
      }
    }
    .width("100%")
    .height("100%")
    .hitTestBehavior(HitTestMode.None)
    .backgroundColor($r("app.color.background_color1"))
    .borderColor((this.data.selectStatus === 1 ? $r("app.color.point_color") : "#ff818181"))
    .borderWidth(this.data.selectStatus === 0 ? 0 : 1)
  }
}

