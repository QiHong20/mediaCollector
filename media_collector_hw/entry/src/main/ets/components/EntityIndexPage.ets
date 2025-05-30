import { LibraryListResponseVO } from '../model/LibraryData';
import { MainPageViewModel } from '../viewmodel/MainPageViewModel';

export interface TabData {
  //名称
  name: string;
  icon: Resource;
  contentBuilder: WrappedBuilder<[string]>
}

/**
 * 实体主页基类
 */
@Component
@Preview
export struct EntityIndexPage {
  //当前所在库
  @Consume("currLibrary") library: LibraryListResponseVO;
  private controller: TabsController = new TabsController();
  @StorageProp("deviceNavHeight") navHeight: number = 0;

  //侧边控制器
  @Consume("drawerViewModel") drawerViewModel: MainPageViewModel;
  //当前index
  @State currIndex: number = 1;
  @Prop tabData: Array<TabData> = []

  aboutToAppear() {


  }

  @Builder
  tabBar(title: string, icon: Resource, index: number) {
    Column() {

      Image(icon)
        .fillColor(this.currIndex === index ? $r("app.color.text_color_selected") :
        $r("app.color.text_color_unselected"))
        .layoutWeight(1)
        .padding(12)
      Text(title)
        .fontSize(12)
        .fontColor(this.currIndex === index ? $r("app.color.text_color_selected") :
        $r("app.color.text_color_unselected"))
    }
    // .backgroundColor($r("app.color.background_color1"))
    .alignItems(HorizontalAlign.Center)
    .height(60)

  }

  build() {
    Column() {
      //内容
      Tabs({ barPosition: BarPosition.Start, controller: this.controller, index: this.currIndex }) {
        ForEach(this.tabData, (item: TabData, index: number) => {
          TabContent() {
            item.contentBuilder.builder(item.name)
          }
          .width("100%")
          .height("100%")
          // .padding({ bottom: 60 })
          .tabBar(this.tabBar(item.name, item.icon, index))
        }, (item: TabData) => {
          return item.name;
        })
      }
      .barWidth('100%') // 设置TabBar宽度
      .barHeight(60)
      .barPosition(BarPosition.End)
      .barOverlap(false)
      .barBackgroundColor($r("app.color.background_color1"))
      // .barBackgroundColor("#f00")
      .animationDuration(10)
      .barMode(BarMode.Fixed)
      .width('100%') // 设置Tabs组件宽度
      .height('100%') // 设置Tabs组件高度
      .scrollable(false)
      .onChange((index: number) => {
        this.currIndex = index
      })
    }
    .width('100%')
    .height('100%')
    .backgroundColor($r("app.color.text_color3"))
  }
}