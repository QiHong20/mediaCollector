import { LogConstants } from '../../common/LogConstants';
import { logInfo } from '../../utils/LogUtils';
import { doNothing } from '../BaseDetailPage';

export interface SheetItemVO {
  name: string;
  handler: () => void;
}

@Observed
export class CustomSheetDialogViewModel {
  openAnimationDuration: number = 300;
  closeAnimationDuration: number = 300;
  backgroundColor: string | Resource = $r("app.color.background_color3")
  show: boolean = false;



  open(sheetDialog: CustomDialogController) {
    this.show = true;
    sheetDialog?.open()
  }

  close(sheetDialog: CustomDialogController) {
    animateTo({
      duration: this.closeAnimationDuration,
      onFinish: () => {
        sheetDialog.close()
      }
    }, () => {
      this.show = false;
    })
  }


  onWillDismiss(dismissDialogAction: DismissDialogAction) {
    if (dismissDialogAction.reason == DismissReason.PRESS_BACK ||
      dismissDialogAction.reason == DismissReason.TOUCH_OUTSIDE) {
      animateTo({
        duration: this.closeAnimationDuration, onFinish: () => {
          dismissDialogAction.dismiss()
        }
      }, () => {
        this.show = false;
      })
    }
  }
}

//自定义sheet弹框
@CustomDialog
export struct CustomSheetDialogPopupBuilder {
  controller?: CustomDialogController
  // @Link listPageViewModel: ListPageViewModel;
  @Prop sheetDialogViewModel: CustomSheetDialogViewModel;
  @State y: number = 0;
  @StorageProp("statusHeight") statusHeight: number = 0;
  @StorageProp("navHeight") navHeight: number = 0;
  private dialogWidth: number = 0
  private dialogHeight: number = 0
  @State showFlag: Visibility = Visibility.Visible;
  @BuilderParam
  contentBuilder: Function = doNothing

  aboutToAppear(): void {
  }

  build() {
    Column({ space: 10 }) {
      this.contentBuilder()
    }
    .gesture(
      PanGesture()
        .onActionStart((event) => {

        })
        .onActionUpdate((event: GestureEvent) => {

          // animateTo({duration:100},()=>{
          if (event.offsetY < 0) {
            this.y = 0
          } else {
            this.y = event.offsetY
          }
          // })
          logInfo(LogConstants.component, `this.y is ${this.y}`)
        })
        .onActionEnd((_: GestureEvent) => {
          if (this.y > this.dialogHeight / 3) {
            this.sheetDialogViewModel.close(this.controller!)
          } else {
            animateTo({ duration: 300 }, () => {
              this.y = 0
            })
          }
        })
    )
    .padding({
      bottom: this.navHeight,
      left: 10,
      right: 10,
      top: 10
    })
    .offset({ y: this.sheetDialogViewModel.show ? this.y : this.dialogHeight + 120 })

    .onAreaChange((old: Area, newA: Area) => {
      this.dialogWidth = newA.width as number
      this.dialogHeight = newA.height as number
    })
    // .height("100%")
    .width("100%")
    .backgroundColor(this.sheetDialogViewModel.backgroundColor)
    .transition(TransitionEffect.asymmetric(
      TransitionEffect.OPACITY.animation({ duration: this.sheetDialogViewModel.openAnimationDuration }).combine(
        TransitionEffect.move(TransitionEdge.BOTTOM)
          .animation({ duration: this.sheetDialogViewModel.openAnimationDuration })),
      TransitionEffect.OPACITY.animation({
        delay: this.sheetDialogViewModel.closeAnimationDuration,
        duration: this.sheetDialogViewModel.closeAnimationDuration
      })
      // .combine(
      // TransitionEffect.move(TransitionEdge.BOTTOM).animation({ duration: this.sheetDialogViewModel.closeAnimationDuration }))
    ))

  }
}
