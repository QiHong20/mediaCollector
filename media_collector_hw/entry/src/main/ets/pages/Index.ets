import { HMNavigation } from '@hadss/hmrouter';
import { AttributeUpdater } from '@kit.ArkUI';
import { PageConstant } from '../constant/PageConstant';

@Entry
@Component
struct Index {
  modifier: MyNavModifier = new MyNavModifier();
  @State indexPage: string = PageConstant.LOGIN

  aboutToAppear(): void {

  }

  build() {
    Column() {

      HMNavigation({
        navigationId: PageConstant.navigationId, homePageUrl: this.indexPage, options: {
          modifier: this.modifier
        }
      })


    }.width('100%').height('100%').backgroundColor($r("app.color.window_background"))

  }
}


class MyNavModifier extends AttributeUpdater<NavigationAttribute> {
  initializeModifier(instance: NavigationAttribute): void {
    instance.hideNavBar(true);
  }
}

// @Entry
// @Component
// struct SheetTransitionExample {
//   @State isShow: boolean = false
//   @State isShow2: boolean = false
//   @State sheetHeight: number = 300;
//
//   @Builder
//   myBuilder() {
//     Scroll() {
//       Column() {
//         Button("change height")
//           .margin(10)
//           .fontSize(20)
//           .onClick(() => {
//             this.sheetHeight = 500;
//           })
//
//         Button("Set Illegal height")
//           .margin(10)
//           .fontSize(20)
//           .onClick(() => {
//             this.sheetHeight = -1;
//           })
//
//         Button("close modal 1")
//           .margin(10)
//           .fontSize(20)
//           .onClick(() => {
//             this.isShow = false;
//           })
//         Button("Set Illegal height")
//           .margin(10)
//           .fontSize(20)
//           .onClick(() => {
//             this.sheetHeight = -1;
//           })
//         Button("Set Illegal height")
//           .margin(10)
//           .fontSize(20)
//           .onClick(() => {
//             this.sheetHeight = -1;
//           })
//         Button("Set Illegal height")
//           .margin(10)
//           .fontSize(20)
//           .onClick(() => {
//             this.sheetHeight = -1;
//           })
//         Button("Set Illegal height")
//           .margin(10)
//           .fontSize(20)
//           .onClick(() => {
//             this.sheetHeight = -1;
//           })
//         Button("Set Illegal height")
//           .margin(10)
//           .fontSize(20)
//           .onClick(() => {
//             this.sheetHeight = -1;
//           })
//         Button("Set Illegal height")
//           .margin(10)
//           .fontSize(20)
//           .onClick(() => {
//             this.sheetHeight = -1;
//           })
//         Button("Set Illegal height")
//           .margin(10)
//           .fontSize(20)
//           .onClick(() => {
//             this.sheetHeight = -1;
//           })
//         Button("Set Illegal height")
//           .margin(10)
//           .fontSize(20)
//           .onClick(() => {
//             this.sheetHeight = -1;
//           })
//         Button("Set Illegal height")
//           .margin(10)
//           .fontSize(20)
//           .onClick(() => {
//             this.sheetHeight = -1;
//           })
//         Button("Set Illegal height")
//           .margin(10)
//           .fontSize(20)
//           .onClick(() => {
//             this.sheetHeight = -1;
//           })
//
//
//       }
//       .width('100%')
//
//     }
//     .align(Alignment.TopStart)
//     .nestedScroll({ scrollForward: NestedScrollMode.PARENT_FIRST, scrollBackward: NestedScrollMode.SELF_FIRST })
//
//     .height('100%')
//   }
//
//   build() {
//     Column() {
//       Button("transition modal 1")
//         .onClick(() => {
//           this.isShow = true
//         })
//         .fontSize(20)
//         .margin(10)
//         .bindSheet($$this.isShow, this.myBuilder(), {
//           height: this.sheetHeight,
//           backgroundColor: Color.Green,
//           preferType: SheetType.POPUP,
//           onWillAppear: () => {
//             console.log("BindSheet onWillAppear.")
//           },
//           onAppear: () => {
//             console.log("BindSheet onAppear.")
//           },
//           onWillDisappear: () => {
//             console.log("BindSheet onWillDisappear.")
//           },
//           onDisappear: () => {
//             console.log("BindSheet onDisappear.")
//           }
//         })
//     }
//     .justifyContent(FlexAlign.Center)
//     .width('100%')
//     .height('100%')
//   }
// }