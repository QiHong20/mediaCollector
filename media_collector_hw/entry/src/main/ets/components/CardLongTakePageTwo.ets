import { HMRouter } from "@hadss/hmrouter";
import { CommonConstants } from "../common/CommonConstants";

@HMRouter({ pageUrl: 'CardLongTakePageTwo' })
@Component
export struct CardLongTakePageTwo {
  @Prop indexValue: number;

  build() {
    Column() {
      Text("123123123")
        .margin({ top: 20 }).padding(10)
      Text("123123123")
        .margin({ top: 20 }).padding(10)
      Text("123123123")
        .margin({ top: 20 }).padding(10)
      Text("123123123")
        .margin({ top: 20 }).padding(10)
      Text("123123123")
        .margin({ top: 20 }).padding(10)
      Text("123123123")
        .margin({ top: 20 }).padding(10)
      Text("123123123")
        .margin({ top: 20 }).padding(10)
      Text("123123123")
        .margin({ top: 20 }).padding(10)
      Text("123123123")
        .margin({ top: 20 }).padding(10)


      Column() {
        Image($r("app.media.message"))
          .fillColor("#000")
          .height(CommonConstants.header_icon_width)
          .width(CommonConstants.header_icon_width)
      }
      .id("targetId")
      // .id("sourceId")
      Text("123123123")
        .margin({ top: 20 }).padding(10)
    }.backgroundColor(Color.White)
    .expandSafeArea([SafeAreaType.SYSTEM])
    .backgroundColor(Color.White)
  }
}