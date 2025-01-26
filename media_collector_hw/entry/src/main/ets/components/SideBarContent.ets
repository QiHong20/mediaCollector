import { HMRouterMgr } from '@hadss/hmrouter';
import { PageConstant } from '../constant/PageConstant';
import { LibraryListResponseVO } from '../model/LibraryData';
import { UserInfo } from '../model/UserData';
import { MainPageViewModel } from '../viewmodel/MainPageViewModel';
import { customRefreshComponent } from './BaseDetailPage';
import { CoverImage } from './CoverImage';
import { ComponentContent } from '@kit.ArkUI';

/**
 * 侧边栏
 */
@Component
export struct SideBarContent {
  @Consume("drawerViewModel") drawerViewModel: MainPageViewModel;
  @Consume("currLibrary") currLibrary: LibraryListResponseVO;
  @StorageProp("user") user: UserInfo = new UserInfo();
  @State refreshing: boolean = false;
  @StorageProp("statusHeight") statusHeight: number = 0;
  @StorageProp("navHeight") navHeight: number = 0;
  private refreshContentNode?: ComponentContent<Object> = undefined


  aboutToAppear(): void {
    this.drawerViewModel.itemHeight = 60
    this.refreshContentNode = new ComponentContent(this.getUIContext(), wrapBuilder(customRefreshComponent))
  }

  build() {

    Column() {
      Column() {
        Blank()
        Row() {
          CoverImage({
            imageTitle: this.user.username,
            customBorderRadius: "50%",
            customTextColor: "#fff",
            customTextSize: 50,
            customBackgroundColor: $r("app.color.point_color")
          })
            .height(80).width(80)
            .onClick(() => {
              HMRouterMgr.push({ pageUrl: PageConstant.Personal })
            })

          Column() {
            Image($r("app.media.setting"))
              .fillColor("#fff")
              .height(20)
              .width(20)
              .onClick(() => {
                HMRouterMgr.push({ pageUrl: PageConstant.SettingIndexPage })
              })
            Text("编辑")
              .fontColor("#fff")
              .fontSize(14)
          }.height("100%")
          .justifyContent(FlexAlign.SpaceBetween)

        }
        .height(170)
        .padding(10)
        .width("100%")
        .justifyContent(FlexAlign.SpaceBetween)

      }.height(170 + this.statusHeight)
      .width("100%")
      .backgroundColor($r("app.color.background_color1"))


      Refresh({ refreshing: $$this.refreshing, refreshingContent: this.refreshContentNode }) {
        List({ scroller: this.drawerViewModel.scroller }) {
          ForEach(this.drawerViewModel.libraryList, (item: LibraryListResponseVO) => {
            ListItem() {
              Row() {
                if (item.type === 1) {
                  Image($r("app.media.movie_icon"))
                    .fillColor(this.currLibrary.id === item.id ? $r("app.color.text_color_selected") :
                    $r("app.color.text_color_unselected"))
                    .width(30).height(30)
                } else if (item.type === 2) {
                  Image($r("app.media.cartoon"))
                    .fillColor(this.currLibrary.id === item.id ? $r("app.color.text_color_selected") :
                    $r("app.color.text_color_unselected"))
                    .width(30).height(30)
                } else if (item.type === 3) {
                  Image($r("app.media.tv"))
                    .fillColor(this.currLibrary.id === item.id ? $r("app.color.text_color_selected") :
                    $r("app.color.text_color_unselected"))
                    .width(30).height(30)
                }

                Text(item.name)
                  .margin({ left: 10 })
                  .width("100%")
                  .textAlign(TextAlign.Start)
                  .fontColor(this.currLibrary.id === item.id ? $r("app.color.text_color_selected") :
                  $r("app.color.text_color_unselected"))
                  .fontSize(20)
              }
              .padding(10)
              .border(this.currLibrary.id === item.id ? {
                width: {
                  left: 4
                },
                style: { left: BorderStyle.Solid },
                color: $r("app.color.point_color")
              } : null)
              .onClick(() => {
                if (this.drawerViewModel.isSorting()) {
                  return;
                }
                if (this.currLibrary.id !== item.id) {
                  this.currLibrary = item;
                }
                this.drawerViewModel.hideSideBar()
              })
              .width('100%')
            }
            .height(this.drawerViewModel.itemHeight)
            .gesture(
              GestureGroup(GestureMode.Sequence,
                LongPressGesture()
                  .onAction((event: GestureEvent) => {
                    this.drawerViewModel.startSort(item);
                  }),
                PanGesture()
                  .onActionUpdate((event: GestureEvent) => {
                    this.drawerViewModel.sortMove(item, event);
                  })
                  .onActionEnd((_: GestureEvent) => {
                    this.drawerViewModel.sortDrop(item);
                  })
              ).onCancel(() => {
                if (!this.drawerViewModel.isSorting()) {
                  return;
                }
                this.drawerViewModel.sortDrop(item);
              })
            )
            .attributeModifier(this.drawerViewModel.getModifier(item))
          }, (item: LibraryListResponseVO) => JSON.stringify(item))
        }.width('100%').height('100%')
        .onSizeChange((oldValue: SizeOptions, newValue: SizeOptions) => {

          this.drawerViewModel.containerHeight = (newValue.height as number)
        })

      }
      .onRefreshing(async () => {
        try {
          await this.drawerViewModel.init()
        } finally {
          this.refreshing = false;
        }
      })
      .layoutWeight(1)
      .width('100%')

      Line().height(this.navHeight).visibility(Visibility.Hidden)
    }
    .width('100%').height('100%')
    .backgroundColor($r('app.color.window_background'))

  }

  @Builder
  pixelMapBuilder() {
    Row() {
      Text("移动").fontColor("#fff")
    }
    .height(100)
    .width(200)
  }
}

