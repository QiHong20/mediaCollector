import { HMRouterMgr } from '@hadss/hmrouter';
import { CommonConstants } from '../common/CommonConstants';
import { doNothing } from './BaseDetailPage';


@Component
@Preview
export struct HeaderBar {
  onSearch?: Function;
  @Prop backgroundOpacity: number = 0.0
  @StorageProp("deviceStatusHeight") statusHeight: number = 0;
  @StorageProp("navHeight") navHeight: number = 0;
  @Prop statusBackground: Resource = $r("app.color.background_color1")
  @Prop headerBackground: string | Resource = $r("app.color.background_color3")
  @Prop title?: string;
  @BuilderParam
  contentBuilder: () => void = doNothing;

  backClick: Function = () => {
    HMRouterMgr.pop()
  }

  @Builder
  backgroundBox() {
    Column() {
      //状态栏占位
      Row()
        .height(this.statusHeight)
        .width("100%")

        .backgroundColor(this.statusBackground)
      //头部占位
      Row()
        .height(CommonConstants.header_height)
        .width("100%")
        .backgroundColor(this.headerBackground)

    }
    .hitTestBehavior(HitTestMode.None)
    .height(CommonConstants.header_height + this.statusHeight)
    .width("100%")

    .opacity(this.backgroundOpacity)
    .animation({
      duration: 200,
      curve: Curve.EaseOut,
      playMode: PlayMode.Normal
    })
  }

  build() {
    Stack() {
      this.backgroundBox()

      Column() {
        Blank()
          .hitTestBehavior(HitTestMode.None)
        Row({ space: 10 }) {
          Column() {
            Image($r("app.media.back"))
              .height(CommonConstants.header_icon_width)
              .width(CommonConstants.header_icon_width)
              .fillColor($r("app.color.point_color"))
          }
          .justifyContent(FlexAlign.Center)
          .height(CommonConstants.header_height)
          .width(CommonConstants.header_height)
          .onClick(() => {
            this.backClick()
          })

          if (this.title) {
            Text(this.title)
              .fontColor("#fff")
              .fontSize(14)
              .maxLines(1)
              .layoutWeight(1)
              .opacity(this.backgroundOpacity)
          }
          this.contentBuilder();
          Blank()

        }
        .padding(10)
        .height(CommonConstants.header_height)
        .alignItems(VerticalAlign.Center)
        .width("100%")
        .hitTestBehavior(HitTestMode.None)
      }
      .height(CommonConstants.header_height + this.statusHeight)
      .width("100%")
      .hitTestBehavior(HitTestMode.None)

    }
    .alignContent(Alignment.TopStart)
    .height(CommonConstants.header_height + this.statusHeight)
    .width("100%")
    .hitTestBehavior(HitTestMode.None)
    .expandSafeArea([SafeAreaType.KEYBOARD])
  }
}