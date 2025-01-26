import { HMRouter } from '@hadss/hmrouter';

import { HeaderBar } from '../../components/HeaderBar';
import { SearchCard } from '../../components/card/SearchCard';
import { PageConstant } from '../../constant/PageConstant';
import { LibraryListResponseVO, LibrarySearchAllResponseVO } from '../../model/LibraryData';
import { SearchPageViewModel, SearchTypeVO } from '../../viewmodel/SearchPageViewModel';
import { CustomerDialogComponent } from '../../components/dialog/CustomDialogComponent';


@HMRouter({ pageUrl: PageConstant.Search })
@Component
export struct SearchPage {
  @State searchPageViewModel: SearchPageViewModel = new SearchPageViewModel()
  @StorageProp("navHeight") navHeight: number = 0;
  @StorageProp('currentBreakpoint') currentBreakpoint: string = 'sm';

  aboutToAppear(): void {
    this.searchPageViewModel.init()
  }

  selectController = new CustomDialogController({
    builder: CustomerDialogComponent({
      contentBuilder: () => {
        this.librarySelectBoxBuilder()
      },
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
    offset: { dx: 0, dy: 0 },
    // offset: { dx: xOffset, dy: (event.target.area.globalPosition.y as number) + 30 },
    gridCount: 4,
    showInSubWindow: false,
    isModal: true,
    customStyle: true,
    cornerRadius: 0,
  })

  @Builder
  filterTypeBuilder(name: string, type: number) {
    Row() {
      Text(name)
        .fontColor(this.searchPageViewModel.type === type ? $r("app.color.point_color") : "#fff")
        .fontSize(16)
    }
    .width("100%")
    .onClick(() => {
      if (this.searchPageViewModel.type !== type) {
        this.searchPageViewModel.type = type;
        this.searchPageViewModel.libraryId = 0
      }
      this.searchPageViewModel.search()
    })

  }

  @Builder
  filterLibraryBuilder(name: string, libraryId: number) {
    Row() {
      Text(name)
        .fontColor(this.searchPageViewModel.libraryId === libraryId ? $r("app.color.point_color") : "#fff")
        .fontSize(16)
    }
    .width("100%")
    .onClick(() => {
      this.searchPageViewModel.libraryId = libraryId;
      this.searchPageViewModel.search()
    })

  }

  @Builder
  librarySelectBoxBuilder() {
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
            xs: 6,
            sm: 6,
            md: 6,
            lg: 6
          },
          offset: 0,
          order: 0
        }) {
          List({ space: 10 }) {

            ForEach(this.searchPageViewModel.typeList, (item: SearchTypeVO) => {
              ListItem() {
                this.filterTypeBuilder(item.name, item.type)

              }
            })
          }
        }
        .border({
          style: { right: BorderStyle.Solid },
          width: {
            left: 0,
            top: 0,
            bottom: 0,
            right: 1
          },
          color: $r("app.color.point_color")
        })

        GridCol({
          span: {
            xs: 6,
            sm: 6,
            md: 6,
            lg: 6
          },
          offset: 0,
          order: 0
        }) {
          List({ space: 10 }) {
            ListItem() {
              this.filterLibraryBuilder("全部", 0)
            }

            ForEach(this.searchPageViewModel.libraryList, (item: LibraryListResponseVO) => {
              if (this.searchPageViewModel.type === 2 || this.searchPageViewModel.type === 7) {
                ListItem() {
                  this.filterLibraryBuilder(item.name, item.id)
                }
              } else if (this.searchPageViewModel.type === 1 && (item.type === 1 || item.type === 3)) {
                ListItem() {
                  this.filterLibraryBuilder(item.name, item.id)
                }
              } else if (this.searchPageViewModel.type === 3 && (item.type === 1)) {
                ListItem() {
                  this.filterLibraryBuilder(item.name, item.id)
                }
              } else if ((this.searchPageViewModel.type === 4 || this.searchPageViewModel.type === 5) &&
                (item.type === 3)) {
                ListItem() {
                  this.filterLibraryBuilder(item.name, item.id)
                }
              } else if ((this.searchPageViewModel.type === 6 || this.searchPageViewModel.type === 8) &&
                (item.type === 2)) {
                ListItem() {
                  this.filterLibraryBuilder(item.name, item.id)
                }
              } else if ((this.searchPageViewModel.type === 9) && (item.type === 1 || item.type === 3)) {
                ListItem() {
                  this.filterLibraryBuilder(item.name, item.id)
                }
              }


            }, (item: LibraryListResponseVO) => JSON.stringify(item))

          }

        }
      }

    }
    .padding(10)
    .alignItems(HorizontalAlign.Start)
  }

  @Builder
  searchBuilder() {
    Row({ space: 5 }) {
      TextInput({ placeholder: "搜索" })
        .backgroundColor($r("app.color.background_color1"))
        .borderRadius(10)
        .height("100%")
        .fontColor("#fff")
        .padding(0)
        .defaultFocus(true)
        .layoutWeight(1)
        .layoutWeight(1)
        .margin({ left: 10 })
        .placeholderColor($r("app.color.text_color_unselected"))
        .onChange((text) => {
          this.searchPageViewModel.text = text
          this.searchPageViewModel.search()
        })
      Image($r("app.media.setting"))
        .fillColor(this.searchPageViewModel.type !== 0 ? $r("app.color.point_color") : "#ff989898")
        .height("100%")
        .onClick(() => {
          this.selectController.open()
          this.getUIContext().getFocusController().clearFocus();
        })


    }.layoutWeight(1)
  }

  build() {
    Column() {
      HeaderBar({
        contentBuilder: () => {
          this.searchBuilder()
        },
        backgroundOpacity: 1,
        headerBackground: $r("app.color.background_color1"),
        statusBackground: $r("app.color.background_color3")
      })

      //列表
      Column() {
        if (this.searchPageViewModel.loading) {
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
            LazyForEach(this.searchPageViewModel.searchDatasource, (item: LibrarySearchAllResponseVO) => {
              GridItem() {
                SearchCard({ data: item })
              }
              .width("100%")
              .height(100)
            }, (item: LibrarySearchAllResponseVO) => item.itemId.toString())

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