import { HMLifecycle, HMLifecycleContext, HMRouter, HMRouterMgr, IHMLifecycle } from '@hadss/hmrouter';
import { AnimationHelper } from '@pura/harmony-dialog';
import { PageConstant } from '../../constant/PageConstant';
import { UserInfo } from '../../model/UserData';
import { LoginPageViewModel } from '../../viewmodel/LoginPageViewModel';
import { KeyboardAvoidMode } from '@kit.ArkUI';
import { WindowUtils } from '../../utils/WindowUtils';


@HMLifecycle({ lifecycleName: 'LoginExitAppLifecycle' })
export class LoginExitAppLifecycle implements IHMLifecycle {
  lastTime: number = 0;
  loginPageViewModel: LoginPageViewModel = new LoginPageViewModel()

  onBackPressed(ctx: HMLifecycleContext): boolean {
    if (this.loginPageViewModel.isPreparedLogin) {
      animateToImmediately({
        delay: 0,
        curve: Curve.EaseOut,
        duration: 300

      }, () => {
        this.loginPageViewModel.cancelPrepareLogin()
      })
      return true;
    }
    return false;
  }
}


@Styles
function keyboardPressedStyles() {
  .backgroundColor("#ff696969")
}

@Styles
function keyboardNormalStyles() {
  .backgroundColor("#00000000")
}

@Builder
function keyboardItem(code: string | Resource, onClick: Function) {
  GridCol({
    span: 4,
    offset: 0,
    order: 0
  }) {
    if (typeof code === 'string') {
      Text(code)
        .fontColor("#ff5b5b5b")
        .fontSize(20)
      // .padding(15)
      // .borderRadius("50%")
    } else {
      Image(code)
        .fillColor("#ff5b5b5b")
        .height(25)
        .width(25)
      // .padding(15)
      // .borderRadius("50%")
    }
  }
  .stateStyles({
    pressed: keyboardPressedStyles,
    normal: keyboardNormalStyles
  })
  .onClick(() => {
    onClick(code)
  })
  .padding({
    top: 20,
    bottom: 20,
    left: 10,
    right: 10
  })
}

@HMRouter({ pageUrl: PageConstant.LOGIN, lifecycle: "LoginExitAppLifecycle" })
@Component
@Entry
export struct LoginPage {
  private username: string = ''
  private password: string = ''
  @State loginPageViewModel: LoginPageViewModel = new LoginPageViewModel()
  @StorageProp("statusHeight") statusHeight: number = 0;
  @StorageProp("navHeight") navHeight: number = 0;
  @StorageProp("windowWidth") windowWidth: number = 0;

  aboutToAppear(): void {

    WindowUtils.hideStatus()

    let loginExitAppLifecycle: LoginExitAppLifecycle =
      HMRouterMgr.getCurrentLifecycleOwner()?.getLifecycle() as LoginExitAppLifecycle
    this.getUIContext().setKeyboardAvoidMode(KeyboardAvoidMode.RESIZE);
    this.loginPageViewModel = loginExitAppLifecycle.loginPageViewModel
    this.loginPageViewModel.uiContext = this.getUIContext()
    this.loginPageViewModel.init()


  }

  aboutToDisappear(): void {
    this.getUIContext().setKeyboardAvoidMode(KeyboardAvoidMode.OFFSET);

  }

  @Builder
  codeItem(index: number) {
    Stack() {
      if (this.loginPageViewModel.code.length >= index) {
        Circle()
          .width(10)
          .height(10)
          .fill(this.loginPageViewModel.codePointColor)
          .strokeWidth(0)
      }
    }
    .alignContent(Alignment.Center)
    .height(55)
    .width(35)

    .backgroundColor(this.loginPageViewModel.code.length === (index - 1) ? "#ff696969" : "#323232")
  }

  @Builder
  codeInputBox() {
    Column({ space: 15 }) {
      Row({ space: 10 }) {
        this.codeItem(1)
        this.codeItem(2)
        this.codeItem(3)
        this.codeItem(4)
      }
      .offset({ x: this.loginPageViewModel.codeRectOffsetX, y: this.loginPageViewModel.codeRectOffsetY })
      .alignItems(VerticalAlign.Center)
      .justifyContent(FlexAlign.Center)
      .width("100%")
      .transition(AnimationHelper.transitionInDown())

      GridRow({
        columns: 12,
        gutter: { x: 0, y: 0 },
        breakpoints: {
          value: ["400vp", "600vp", "800vp"],
          reference: BreakpointsReference.WindowSize
        },
        direction: GridRowDirection.Row
      }) {
        keyboardItem("1", (code: string | Resource) => {
          if (this.loginPageViewModel.code.length >= 4) {
            return;
          }
          this.loginPageViewModel.putCode(code as string)
        })
        keyboardItem("2", (code: string | Resource) => {
          if (this.loginPageViewModel.code.length >= 4) {
            return;
          }
          this.loginPageViewModel.putCode(code as string)
        })
        keyboardItem("3", (code: string | Resource) => {
          if (this.loginPageViewModel.code.length >= 4) {
            return;
          }
          this.loginPageViewModel.putCode(code as string)
        })
        keyboardItem("4", (code: string | Resource) => {
          if (this.loginPageViewModel.code.length >= 4) {
            return;
          }
          this.loginPageViewModel.putCode(code as string)
        })
        keyboardItem("5", (code: string | Resource) => {
          if (this.loginPageViewModel.code.length >= 4) {
            return;
          }
          this.loginPageViewModel.putCode(code as string)
        })
        keyboardItem("6", (code: string | Resource) => {
          if (this.loginPageViewModel.code.length >= 4) {
            return;
          }
          this.loginPageViewModel.putCode(code as string)
        })
        keyboardItem("7", (code: string | Resource) => {
          if (this.loginPageViewModel.code.length >= 4) {
            return;
          }
          this.loginPageViewModel.putCode(code as string)
        })
        keyboardItem("8", (code: string | Resource) => {
          if (this.loginPageViewModel.code.length >= 4) {
            return;
          }
          this.loginPageViewModel.putCode(code as string)
        })
        keyboardItem("9", (code: string | Resource) => {
          if (this.loginPageViewModel.code.length >= 4) {
            return;
          }
          this.loginPageViewModel.putCode(code as string)
        })
        keyboardItem($r("app.media.keyboarddown"), () => {
          animateToImmediately({
            delay: 0,
            curve: Curve.EaseOut,
            duration: 300

          }, () => {
            this.loginPageViewModel.cancelPrepareLogin()
          })
        })
        keyboardItem("0", (code: string | Resource) => {
          if (this.loginPageViewModel.code.length >= 4) {
            return;
          }
          this.loginPageViewModel.putCode(code as string)
        })
        keyboardItem($r("app.media.deleteTxt"), () => {
          if (this.loginPageViewModel.code.length <= 0) {
            animateToImmediately({
              delay: 0,
              curve: Curve.EaseOut,
              duration: 300

            }, () => {
              this.loginPageViewModel.cancelPrepareLogin()
            })
          } else {
            this.loginPageViewModel.code = this.loginPageViewModel.code.substring(0, this.loginPageViewModel.code
              .length - 1)
          }
        })
      }
      .padding({
        bottom: 25, left: 25, right: 25
      })
      .transition(AnimationHelper.transitionInDown())
    }.width("100%")
    .id("codeInput")
    .alignRules({
      bottom: { anchor: "__container__", align: VerticalAlign.Bottom },
    })

  }

  @Builder
  firstLoginBox() {
    Column({ space: 10 }) {
      TextInput({ placeholder: '请输入用户名' })
        .fontColor("#CECECE")
        .borderRadius(25)
        .placeholderFont({ size: 14 })
        .placeholderColor("#CECECE")
        .fontSize(14)
        .backgroundColor("#3B3B3B")
        .type(InputType.USER_NAME)
        .onChange((text) => {
          this.username = text
        })
      TextInput({ placeholder: '请输入密码' })
        .backgroundColor("#3B3B3B")
        .borderRadius(25)
        .placeholderFont({ size: 14 })
        .placeholderColor("#CECECE")
        .fontColor("#CECECE")
        .fontSize(14)
        .type(InputType.NEW_PASSWORD)
        .onChange((text) => {
          this.password = text
        })
      Button("登录")
        .margin({ top: 30 })
        .backgroundColor($r("app.color.point_color"))
        .width("100%")
        .fontColor($r("app.color.background_color1"))
        .borderRadius(25)
        .padding({ top: 5, bottom: 5 })
        .onClick(async () => {
          await this.loginPageViewModel.login(this.username, this.password)
        })
    }
    .borderRadius(15)
    .padding({
      left: 50,
      right: 50,
      top: 20,
      bottom: 20
    })

    .alignRules(this.loginPageViewModel.isPreparedLogin ? {
      bottom: { anchor: "__container__", align: VerticalAlign.Bottom },
    } : {
      center: { anchor: "__container__", align: VerticalAlign.Center },
    })
    // .alignItems(VerticalAlign.Center)
    .width("100%")
    .margin({ bottom: this.loginPageViewModel.inputBoxBottomMargin })
    .id("input_box")
  }

  build() {
    RelativeContainer() {
      //图标
      this.logoBox()
      //配置按钮
      this.settingBox();

      if (this.loginPageViewModel.inited) {
        //第一次登录框
        if (this.loginPageViewModel.isFirst) {
          this.firstLoginBox()
        } else {
          //提示语
          this.noticeBox()
          //头像选择框
          this.headerBox()
          //Code输入框
          if (this.loginPageViewModel.isPreparedLogin) {
            this.codeInputBox()
          }
        }

      }

    }
    .padding({
      bottom: this.navHeight,
      top: this.statusHeight
    })
    .width("100%")
    .height("100%")
    .backgroundColor($r("app.color.background_color1"))
  }

  @Builder
  logoBox() {
    Text("MC")
      .fontColor($r("app.color.point_color"))
      .fontSize(50)
      .scale({ x: this.loginPageViewModel.logoScale, y: this.loginPageViewModel.logoScale })
      .fontWeight("bold")
      .padding(50)
      .margin({ top: this.loginPageViewModel.inited ? 50 : 0 })
      .alignRules(this.loginPageViewModel.inited ?
        {
          top: { anchor: "__container__", align: VerticalAlign.Top },
          middle: { anchor: "__container__", align: HorizontalAlign.Center },
        } :
        {
          center: { anchor: "__container__", align: VerticalAlign.Center },
          middle: { anchor: "__container__", align: HorizontalAlign.Center }
        })

  }

  @Builder
  settingBox() {
    Image($r("app.media.setting"))
      .fillColor("#ff9d9d9d")
      .height(20)
      .width(20)// .padding(50)
      .margin({top:40,right:40})
      .opacity(this.loginPageViewModel.inited ? 1 : 0)
      .alignRules(
        {
          top: { anchor: "__container__", align: VerticalAlign.Top },
          right: { anchor: "__container__", align: HorizontalAlign.End },
        })
      .onClick(()=>{
        HMRouterMgr.push({ pageUrl: PageConstant.SettingIndexPage })
      })

  }

  @Builder
  noticeBox() {
    Text(this.loginPageViewModel.noticeText)
      .fontColor($r("app.color.point_color"))
      .textAlign(TextAlign.Center)
      .width("100%")
      .fontSize(20)
      .fontWeight("bold")
      .alignRules(this.loginPageViewModel.isPreparedLogin ?
        {
          top: { anchor: "headerBox", align: VerticalAlign.Bottom }
        } :
        {
          bottom: { anchor: "headerBox", align: VerticalAlign.Top }
        })
      .offset(this.loginPageViewModel.isPreparedLogin ? { y: 25 } : { y: -25 })
  }

  @Builder
  headerBox() {
    List({ space: 10 }) {
      ForEach(this.loginPageViewModel.loginedUser, (item: UserInfo, index: number) => {
        ListItem() {
          Column() {
            Image($r("app.media.user"))
              .layoutWeight(1)
              .fillColor("#fff")
              .margin(20)

            Column() {
              Text(item.username)
                .fontColor("#fff")
            }
            .height(30)
            .alignItems(HorizontalAlign.Center)
          }

          .width("100%")
          .height("100%")
        }
        .margin({
          left: index === 0 ? (this.windowWidth / 2) - 40 : 0
        })
        .width(80)
        .height("100%")
        .backgroundColor($r("app.color.background_color3"))
        .onClick(() => {
          animateToImmediately({
            delay: 0,
            curve: Curve.EaseOut,
            duration: 300

          }, () => {
            this.loginPageViewModel.prepareLogin(item)

          })
        })
      }, (item: UserInfo) => {
        return item.username
      })

    }
    .height(120)
    .width("100%")
    .listDirection(Axis.Horizontal)
    .id("headerBox")
    .margin({ bottom: this.loginPageViewModel.isPreparedLogin ? 70 : 0 })
    .alignRules(this.loginPageViewModel.isPreparedLogin ? {
      bottom: { anchor: "codeInput", align: VerticalAlign.Top },
    } : {
      center: { anchor: "__container__", align: VerticalAlign.Center },
    })
  }
}