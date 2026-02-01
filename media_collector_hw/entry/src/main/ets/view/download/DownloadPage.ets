import { HMRouter, HMRouterMgr } from '@hadss/hmrouter';

import { HeaderBar } from '../../components/HeaderBar';
import { PageConstant } from '../../constant/PageConstant';
import { DownloadTaskListResponseVO } from '../../model/DownloadTaskData';
import { DownloadPageViewModel } from '../../viewmodel/DownloadTaskPageViewModel';
import { DownloadTaskCard } from '../../components/card/DownloadTaskCard';
import { DialogUtils } from '../../utils/DialogUtils';
import { SheetDialogParam } from '../../utils/dialog/Sheet';


@HMRouter({ pageUrl: PageConstant.DownloadPage })
@Component
export struct DownloadPage {
  @State downloadPageViewModel: DownloadPageViewModel = new DownloadPageViewModel()
  @StorageProp("navHeight") navHeight: number = 0;
  @StorageProp('currentBreakpoint') currentBreakpoint: string = 'sm';

  aboutToAppear(): void {
    this.downloadPageViewModel.init()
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
        .layoutWeight(1)
        .layoutWeight(1)
        .margin({ left: 10 })
        .placeholderColor($r("app.color.text_color_unselected"))
        .onChange((text) => {
          this.downloadPageViewModel.text = text
          this.downloadPageViewModel.search()
        })
      Image($r("app.media.plus"))
        .fillColor(this.downloadPageViewModel.type !== 0 ? $r("app.color.point_color") : "#ff989898")
        .height("100%")
        .onClick(() => {
          // 跳转任务添加页面
          HMRouterMgr.push({ pageUrl: PageConstant.DownloadTaskAddPage })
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
        if (this.downloadPageViewModel.loading) {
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
            LazyForEach(this.downloadPageViewModel.searchDatasource, (item: DownloadTaskListResponseVO) => {
              GridItem() {
                DownloadTaskCard({ data: item })
                  .gesture(LongPressGesture().onAction(() => {
                    let param: SheetDialogParam = new SheetDialogParam([{
                      name: "删除", handler: (operate) => {
                        //todo 提示是否删除源文件
                        this.downloadPageViewModel.deleteTask(item, true)
                        operate.close()
                      }
                    }]);
                    DialogUtils.openSheetDialog(this.getUIContext(), param)
                  }))
              }
              .width("100%")
              .height(100)
            }, (item: DownloadTaskListResponseVO) => item.id.toString())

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

