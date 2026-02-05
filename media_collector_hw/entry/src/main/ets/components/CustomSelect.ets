import { LogConstants } from '../common/LogConstants';
import { logInfo } from '../utils/LogUtils';
import { display } from '@kit.ArkUI';

@Observed
export class CustomSelectValue {
  selectedValue: string = '';
  selectedIndex: number = 0;
  constructor(selectedIndex:number=0, selectedValue: string='') {
    this.selectedValue = selectedValue
    this.selectedIndex = selectedIndex
  }

}

@Component
export struct CustomSelect {
  @Prop selectOption: Array<SelectOption> = []
  @Prop optionHeight: number = 40
  @StorageProp('currentBreakpoint') @Watch("breakpointChange") currentBreakpoint: string = 'sm';
  private targetX: number = 0;
  private targetY: number = 0;
  private targetWidth: number = 0;
  private targetHeight: number = 0;
  private optionBoxWidth: number = 0;
  private optionBoxHeight: number = 0;
  @Prop selectBackgroundColor: string | Resource = "#00ffffff"
  @Prop selectBorderRadius: number = 0;
  @Prop selectHeight: number | string = "unset";
  @Prop selectWidth: number | string = "100%";
  private dialogId?: number;
  @State customerSelectValue: CustomSelectValue = new CustomSelectValue();
  onSelect: (index: number) => void = () => {
  };
  @State showOption: boolean = false;

  breakpointChange() {
    this.close();
  }

  close() {
    if (this.dialogId) {
      this.getUIContext().getPromptAction().closeCustomDialog(this.dialogId)
      this.showOption = false;
    }
  }

  @Builder
  selectOptionBuilder(controller?: CustomDialogController) {
    Scroll() {
      Column() {
        ForEach(this.selectOption, (item: SelectOption, index: number) => {
          Row() {
            Text(item.value)
              .fontColor(this.customerSelectValue.selectedIndex === index ? $r("app.color.point_color") : "#fff")
              .fontSize(14)
              .width("100%")
              .maxLines(1)
              .fontSize(14)
              .textOverflow({ overflow: TextOverflow.MARQUEE })
              .wordBreak(WordBreak.BREAK_ALL)
          }
          .padding(5)
          .height(this.optionHeight)
          .width("100%")
          .alignItems(VerticalAlign.Center)
          .onClick(() => {
            this.customerSelectValue.selectedIndex = index;
            this.customerSelectValue.selectedValue = item.value as string;
            this.onSelect(index)
            this.close();
          })
        }, (item: SelectOption) => JSON.stringify(item))
      }

    }
    .borderRadius(15)
    .clip(true)
    .backgroundColor($r("app.color.background_color1"))
    // .constraintSize({
    //   minHeight: 10,
    //   maxHeight: "30%"
    // })
    .height("100%")
    .onAreaChange((oldA: Area, newA: Area) => {
      // this.dialogWidth = newA.width as number
      // this.dialogHeight = newA.height as number

      logInfo(LogConstants.component, `oldA.height as number is ${oldA.height as number}`)
      logInfo(LogConstants.component, `oldA.width as number is ${oldA.width as number}`)
      logInfo(LogConstants.component, `newA.height as number is ${newA.height as number}`)
      logInfo(LogConstants.component, `newA.width as number is ${newA.width as number}`)
      this.optionBoxWidth = newA.width as number
      this.optionBoxHeight = newA.height as number
    })

  }

  getHeight(screenHeight: number): number {
    return Math.min(this.selectOption.length * this.optionHeight, screenHeight * 0.3)
  }

  getSelectValue() {
    return this.selectOption.length > 0 ? (this.selectOption[this.customerSelectValue.selectedIndex].value as string) :
      '';
  }

  build() {
    Row({ space: 5 }) {
      Row() {
        Text(this.selectOption.length > 0 ? this.selectOption[this.customerSelectValue.selectedIndex].value : '')
          .maxLines(1)
          .fontSize(14)
          .textOverflow({ overflow: TextOverflow.Ellipsis })
          .wordBreak(WordBreak.BREAK_ALL)
          .fontColor("#fff")
      }.layoutWeight(1)

      // Blank()
      Image($r("app.media.select_down"))
        .height(18)
        .fillColor("#fff")
        .width(18)
        .rotate({
          x: 0,
          y: 0,
          z: 1,
          angle: this.showOption ? -180 : 0
        })
        .animation({
          duration: 200,
          curve: Curve.EaseOut
        })
    }
    .width(this.selectWidth)
    .backgroundColor(this.selectBackgroundColor)
    .borderRadius(this.selectBorderRadius)
    .padding(10)
    .clip(true)
    .height(this.selectHeight)
    .onClick((event) => {
      // 打开选项
      this.targetX = (event.target.area.globalPosition.x as number)
      this.targetY = (event.target.area.globalPosition.y as number)
      this.targetWidth = (event.target.area.width as number)
      this.targetHeight = (event.target.area.height as number)

      // this.dialog.open()
      let offset: Offset = { dx: this.targetX, dy: this.targetY }
      let screenHeight = px2vp(display.getDefaultDisplaySync().height)
      let height = this.getHeight(screenHeight);
      if (this.targetY + height > screenHeight) {
        offset.dy = this.targetY - height - this.targetHeight
      }


      this.getUIContext().getPromptAction().openCustomDialog({
        builder: () => {
          this.selectOptionBuilder()
        },
        alignment: DialogAlignment.TopStart,
        // offset: { dx: this.targetX, dy: this.targetY },
        // offset: { dx: this.targetX, dy: this.targetY - this.getHeight() - this.targetHeight * 2 },
        offset: offset,
        height: height,
        width: this.targetWidth,
        cornerRadius: 15,
        backgroundColor: $r("app.color.background_color1"),
        onWillDismiss: (dismissDialogAction: DismissDialogAction) => {
          console.info("reason=" + JSON.stringify(dismissDialogAction.reason))
          console.log("dialog onWillDismiss")
          if (dismissDialogAction.reason == DismissReason.PRESS_BACK) {
            dismissDialogAction.dismiss()
            this.showOption = false;
          }
          if (dismissDialogAction.reason == DismissReason.TOUCH_OUTSIDE) {
            dismissDialogAction.dismiss()
            this.showOption = false;
          }
        },
        autoCancel: true,
        showInSubWindow: false,
        isModal: true,
      }).then((dialogId) => {
        this.dialogId = dialogId
      })
      this.showOption = true

    })
  }
}