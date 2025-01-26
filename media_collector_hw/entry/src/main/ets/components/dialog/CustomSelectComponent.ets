import { LogConstants } from '../../common/LogConstants';
import { BaseSelectItem, SortSelectItem } from '../../model/BaseData';
import { logInfo } from '../../utils/LogUtils';
import { ListPageViewModel } from '../../viewmodel/base/ListPageViewModel';


//自定义弹框
@CustomDialog
export struct SortSelectPopupBuilder {
  controller?: CustomDialogController
  @Link listPageViewModel: ListPageViewModel;
  private scroller: ListScroller = new ListScroller()
  @Prop initIndex: number = 0;

  aboutToAppear(): void {
    logInfo(LogConstants.component, "aboutToAppear sortSelectPopup" + this.listPageViewModel.sortOptions.length)
    // this.scroller.scrollToIndex(5,true,ScrollAlign.CENTER)
    for (let i = 0; i < this.listPageViewModel.sortOptions.length; i++) {
      let data = this.listPageViewModel.sortOptions[i]
      if (data.itemId === this.listPageViewModel.selectSortOption.itemId) {
        this.initIndex = i;
        break;
      }
    }
  }

  build() {
    List({ initialIndex: this.initIndex, scroller: this.scroller }) {
      ForEach(this.listPageViewModel.sortOptions, (item: SortSelectItem<string>) => {
        ListItem() {
          Row() {
            Text(item.itemLabel)
              .fontColor(this.listPageViewModel.selectSortOption.itemId === item.itemId ? $r("app.color.point_color") :
                "#fff")
            Image(item.asc ? $r("app.media.toTop") : $r("app.media.toBottom"))
              .fillColor($r("app.color.point_color"))
              .height(20)
              .width(20)
              .visibility(this.listPageViewModel.selectSortOption.itemId === item.itemId ? Visibility.Visible :
              Visibility.Hidden)
          }
          .width("100%")
          .justifyContent(FlexAlign.SpaceBetween)
          .padding(10)
          .alignItems(VerticalAlign.Center)

        }.onClick(() => {
          this.listPageViewModel.selectSortOption = item
          this.listPageViewModel.selectSortOption.asc = !this.listPageViewModel.selectSortOption.asc
          logInfo(LogConstants.component, "select is " + JSON.stringify(item))
          logInfo(LogConstants.component, "select is " + this.listPageViewModel.datasource.totalCount())
          this.listPageViewModel.search()
          this.controller?.close()
        })

      }, (item: BaseSelectItem<string>) => {
        return item.itemId?.toString()
      })
    }
    .gesture(
      PanGesture()
        .onActionStart((event) => {
        })
        .onActionUpdate((event: GestureEvent) => {
        })
        .onActionEnd((_: GestureEvent) => {
        })
    )
    .height("100%")
    .width("100%")
    .backgroundColor($r("app.color.background_color3"))
    // .width(options.width)
    .constraintSize({
      minHeight: 50,
      maxHeight: 300,
      minWidth: 240,
      maxWidth: "80%"
    })

  }
}
