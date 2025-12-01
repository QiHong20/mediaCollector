import { LogConstants } from '../../common/LogConstants';
import { FilterSelectItem } from '../../model/BaseData';
import { PropertyData } from '../../model/LibraryData';
import { logInfo } from '../../utils/LogUtils';
import { ListPageViewModel } from '../../viewmodel/base/ListPageViewModel';


@CustomDialog
export struct ListFilterSelect {
  controller?: CustomDialogController
  @Link listPageViewModel: ListPageViewModel;

  //第二级的子选项
  // @State property2OptionOptions: FilterSelectItem<string>[] = []
  aboutToAppear(): void {
    // this.property2OptionOptions=this.listPageViewModel.property2OptionOptions
  }

  @Builder
  property1ValueView() {
    Column() {
      GridRow({
        columns: 6,
        gutter: { x: 5, y: 10 },
        breakpoints: {
          value: ["400vp", "600vp", "800vp"],
          reference: BreakpointsReference.WindowSize
        },
        direction: GridRowDirection.Row
      }) {
        ForEach(this.listPageViewModel.property1Options, (item: PropertyData) => {
          GridCol({
            span: {
              xs: 3,
              sm: 3,
              md: 3,
              lg: 3
            },
            offset: 0,
            order: 0
          }) {
            Text(item.name)
              .fontColor(this.listPageViewModel.selectedProperty1.property === item.property ?
                $r("app.color.point_color") : "#fff")
          }
          .onClick(() => {
            this.listPageViewModel.selectedProperty1 = item
            this.listPageViewModel.search()
            this.controller?.close();
          })
          .padding(10)
        }, (item: PropertyData) => item.property)


      }

      if (this.listPageViewModel.queryModeOptions.length > 0) {
        Divider()
          .vertical(false)
          .strokeWidth(2)
          .color($r("app.color.point_color"))
          .margin({ left: 8, right: 8 })
      }
      //queryMode
      GridRow({
        columns: 6,
        gutter: { x: 5, y: 10 },
        breakpoints: {
          value: ["400vp", "600vp", "800vp"],
          reference: BreakpointsReference.WindowSize
        },
        direction: GridRowDirection.Row
      }) {
        ForEach(this.listPageViewModel.queryModeOptions, (item: PropertyData) => {
          GridCol({
            span: {
              xs: 3,
              sm: 3,
              md: 3,
              lg: 3
            },
            offset: 0,
            order: 0
          }) {
            Text(item.name)
              .fontColor(this.listPageViewModel.selectedQueryMode.property === item.property ?
                $r("app.color.point_color") : "#fff")
          }
          .onClick(() => {
            this.listPageViewModel.selectedQueryMode = item
            this.listPageViewModel.search()
            this.controller?.close();
          })
          .padding(10)
        }, (item: PropertyData) => item.property)


      }

      Divider()
        .vertical(false)
        .strokeWidth(2)
        .color($r("app.color.point_color"))
        .margin({ left: 8, right: 8 })

      GridRow({
        columns: 6,
        gutter: { x: 5, y: 10 },
        breakpoints: {
          value: ["400vp", "600vp", "800vp"],
          reference: BreakpointsReference.WindowSize
        },
        direction: GridRowDirection.Row
      }) {
        ForEach(this.listPageViewModel.property2Options, (item: PropertyData) => {
          GridCol({
            span: {
              xs: 3,
              sm: 3,
              md: 3,
              lg: 3
            },
            offset: 0,
            order: 0
          }) {
            Text(item.name)
              .fontColor(this.listPageViewModel.selectedProperty2.map(v => v.property).indexOf(item.property) >= 0 ?
                $r("app.color.point_color") : "#fff")
          }
          .onClick(() => {

            // this.listPageViewModel.currentProperty2 = item
            this.listPageViewModel.searchProperty2(item)

          })
          .padding(10)
        }, (item: PropertyData) => item.property)


      }

    }
  }

  @Builder
  property2ValueView() {
    Column() {
      Row({ space: 5 }) {
        Image($r("app.media.back"))
          .height(20)
          .width(20)
          .fillColor($r("app.color.point_color"))
          .onClick(() => {
            this.listPageViewModel.currentProperty2 = undefined
            logInfo(LogConstants.component,
              "now selected2 is " + JSON.stringify(this.listPageViewModel.selectedProperty2))
          })
          .padding(5)
        Text(this.listPageViewModel.currentProperty2!.name)
          .fontColor("#fff")
        Blank()

        Text("清空")
          .fontColor($r("app.color.point_color"))
          .onClick(() => {
            this.listPageViewModel.clearSelectedProperty2()
          })
        Text("关闭")
          .fontColor($r("app.color.point_color"))
          .onClick(() => {
            this.controller?.close()
          })
      }.width("100%")
      .padding(10)
      .alignItems(VerticalAlign.Center)
      .backgroundColor($r("app.color.background_color1"))

      TextInput()
        .backgroundColor($r("app.color.background_color3"))
        .borderRadius(10)
        .height(25)
        .width("100%")
        .fontColor("#fff")
        .fontSize(8)
        .margin({ left: 10 })
        .placeholderColor("#fff")
        .onChange((text) => {
          this.listPageViewModel.filterProperty2(text)
        })

      if (this.listPageViewModel.property2OptionLoading) {
        Row() {
          LoadingProgress()
            .height(50)
            .width(50)
            .color($r("app.color.point_color"))
        }.height(100)
        .width("100%")
        .justifyContent(FlexAlign.Center)
        .alignItems(VerticalAlign.Center)
      } else {
        GridRow({
          columns: 6,
          gutter: { x: 5, y: 10 },
          breakpoints: {
            value: ["400vp", "600vp", "800vp"],
            reference: BreakpointsReference.WindowSize
          },
          direction: GridRowDirection.Row
        }) {
          LazyForEach(this.listPageViewModel.property2OptionOptions,
            (item: FilterSelectItem<string>) => {
              GridCol({
                span: {
                  xs: 6,
                  sm: 6,
                  md: 6,
                  lg: 6
                }
              }) {
                Text(item.itemLabel)// .fontColor("#fff")
                  .fontColor(item.selected ? $r("app.color.point_color") :
                    "#fff")
                  .width("100%")
                  .textAlign(TextAlign.Start)
              }
              .padding(10)
              .onClick(() => {
                logInfo(LogConstants.component, `click item ${item.itemLabel} :${item.itemId} ${item.selected}`)
                this.listPageViewModel.toggleProperty2(item);
              })
            }, (item: FilterSelectItem<string>) => JSON.stringify(item))


        }
      }


    }
  }

  build() {
    Scroll() {
      if (this.listPageViewModel.currentProperty2?.property) {
        this.property2ValueView()
      } else {
        this.property1ValueView()
      }
    }.width(300)

    .constraintSize({ minHeight: 50, maxHeight: 400 })
    .backgroundColor($r("app.color.background_color1"))

  }
}