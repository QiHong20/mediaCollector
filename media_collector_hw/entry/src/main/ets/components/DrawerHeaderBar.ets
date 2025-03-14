import { HMRouter, HMRouterMgr } from '@hadss/hmrouter';
import { HMRouterTransitions } from '@hadss/hmrouter-transitions';
import _ from '@wolfx/lodash';
import { CommonConstants } from '../common/CommonConstants';
import { PageConstant } from '../constant/PageConstant';
import { WebsocketMessage } from '../service/WebsocketService';
import { MessagePageParam } from '../view/message/MessagePage';
import { MainPageViewModel } from '../viewmodel/MainPageViewModel';
import { TaskGroupVO, TaskItem, TaskViewModel } from '../viewmodel/TaskViewModel';


@Component
export struct TaskItemView {
  @ObjectLink taskItem: TaskItem;

  build() {
    Column() {
      if (this.taskItem.progressDetail) {
        Text(`${this.taskItem.taskName}:${this.taskItem.progressDetail}`)
          .fontColor("#fff")
          .fontSize(14)
      } else {
        Text(`${this.taskItem.taskName}`)
          .fontColor("#fff")
          .fontSize(14)
      }

      Progress({ value: this.taskItem.progress * 100, type: ProgressType.Linear }).width("100%")
    }
    .alignItems(HorizontalAlign.Start)
    .width("100%")
  }
}

@Component
export struct DrawerHeaderBar {
  @Consume("drawerViewModel") drawerViewModel: MainPageViewModel;
  @State taskViewModel: TaskViewModel = new TaskViewModel();
  // @StorageProp("statusHeight") statusHeight: number = 0;
  @StorageProp("deviceStatusHeight") statusHeight: number = 0;
  @StorageProp("navHeight") navHeight: number = 0;

  aboutToAppear(): void {
    this.taskViewModel.init()
  }

  aboutToDisappear(): void {
    this.taskViewModel.destroy()
  }

  @Builder
  taskGroup(item: TaskGroupVO) {
    Text(item.taskGroupName)
      .fontColor("#fff")
  }

  @Builder
  popupBuilder() {
    List() {
      ForEach(this.taskViewModel.taskGroupList, (item: TaskGroupVO) => {
        if (item.taskList.length > 0) {
          ListItemGroup({ header: this.taskGroup(item) }) {
            ForEach(item.taskList, (item: TaskItem) => {
              ListItem() {
                TaskItemView({ taskItem: item })

              }
            }, (item: TaskItem) => JSON.stringify(item))

          }
        }
      }, (item: TaskGroupVO) => JSON.stringify(item)
      )

    }.constraintSize({ maxWidth: "50%", maxHeight: "50%" }).padding(5)
    .backgroundColor($r("app.color.background_color1"))
  }

  build() {
    Column() {
      Blank().hitTestBehavior(HitTestMode.None)
      Row() {
        Column() {
          Image($r("app.media.cebian"))
            .height(CommonConstants.header_icon_width)
            .width(CommonConstants.header_icon_width)
            .fillColor($r("app.color.point_color"))

        }
        .justifyContent(FlexAlign.Center)
        .height(CommonConstants.header_height)
        .width(CommonConstants.header_height)
        .onClick(() => {
          this.drawerViewModel.showSideBar()
          // this.drawerViewModel.sideBarOpen = !this.drawerViewModel.sideBarOpen
        })

        Blank().hitTestBehavior(HitTestMode.None)
        if (this.taskViewModel.taskAmount > 0) {

          Column() {
            LoadingProgress()
              .height(CommonConstants.header_icon_width)
              .width(CommonConstants.header_icon_width)
              .color($r("app.color.point_color"))
          }
          .justifyContent(FlexAlign.Center)
          .height(CommonConstants.header_height)
          .width(CommonConstants.header_height)
          .onClick(() => {
            this.taskViewModel.showPopup = !this.taskViewModel.showPopup
          })
          .bindPopup(this.taskViewModel.showPopup, {
            builder: this.popupBuilder,
            placement: Placement.Bottom,
            mask: { color: '#33000000' },
            popupColor: $r("app.color.background_color1"),
            enableArrow: false,
            showInSubWindow: false,
            onStateChange: (e) => {
              if (!e.isVisible) {
                this.taskViewModel.showPopup = false
              }
            }
          })

        }
        Column() {
          Image($r("app.media.message"))
            .height(CommonConstants.header_icon_width)
            .width(CommonConstants.header_icon_width)
            .fillColor(this.drawerViewModel.messageLength > 0 ?
            $r("app.color.point_color") : "#ffbfbfbf")
        }
        .id("sourceId")
        .justifyContent(FlexAlign.Center)
        .height(CommonConstants.header_height)
        .width(CommonConstants.header_height)
        .onClick(() => {
          const animator = HMRouterTransitions.cardLongTake("sourceId", 'targetId', {
            onTransitionStart: () => {
            },
            onTransitionEnd: () => {
            }
          });
          HMRouterMgr.push({ pageUrl: 'CardLongTakePageTwo', param: "sourceId", animator: animator });

        })


        Column() {
          Image($r("app.media.message"))
            .height(CommonConstants.header_icon_width)
            .width(CommonConstants.header_icon_width)
            .fillColor(this.drawerViewModel.messageLength > 0 ?
            $r("app.color.point_color") : "#ffbfbfbf")
        }
        .justifyContent(FlexAlign.Center)
        .height(CommonConstants.header_height)
        .width(CommonConstants.header_height)
        .onClick(() => {
          let param: MessagePageParam = {
            messageList: this.drawerViewModel.messageList.map(v => {
              return _.assign(new WebsocketMessage(), v)
            })
          }
          HMRouterMgr.push({ pageUrl: PageConstant.Message, param })

        })


        Column() {
          Image($r("app.media.search"))
            .height(CommonConstants.header_icon_width)
            .width(CommonConstants.header_icon_width)
            .fillColor($r("app.color.point_color"))

        }
        .justifyContent(FlexAlign.Center)
        .height(CommonConstants.header_height)
        .width(CommonConstants.header_height)
        .onClick(() => {
          HMRouterMgr.push({ pageUrl: PageConstant.Search })
        })

      }
      .margin({ top: this.statusHeight })
      .padding(10)
      .height(CommonConstants.header_height)
      .alignItems(VerticalAlign.Center)
      .width("100%")
      .hitTestBehavior(HitTestMode.None)

    }
    .height(CommonConstants.header_height + this.statusHeight)
    .width("100%")
    .backgroundColor($r("app.color.background_color1"))
    .expandSafeArea([SafeAreaType.KEYBOARD])
    .hitTestBehavior(HitTestMode.None)
  }
}