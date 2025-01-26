import { LogConstants } from '../../common/LogConstants';
import { doNothing } from '../../components/BaseDetailPage';
import { logInfo } from '../LogUtils';
import { BaseDialogParam, DialogParam } from './CustomDialog';

export enum DrawerDirection {
  leftToRight, rightToLeft, bottomToTop, topToBottom
}

@Observed
export class CustomDrawerDialogParam extends BaseDialogParam {
  backgroundColor: string | Resource = $r("app.color.background_color3")
  direction: DrawerDirection = DrawerDirection.leftToRight
  needPan: boolean = true
}

@Observed
export class _CustomDrawerDialogParam extends CustomDrawerDialogParam implements DialogParam {
  y: number = 0;
  x: number = 0;
  openAnimationDuration: number = 300;
  closeAnimationDuration: number = 300;
  contentNode?: ComponentContent<Array<Object>>;
  context?: UIContext;
  dialogWidth: number = 0
  dialogHeight: number = 0
  show: boolean = true;
}

export interface SheetOperate {
  close: () => void;
}

@Component
export struct CustomDrawerDialogComponent {
  @ObjectLink param: _CustomDrawerDialogParam
  @BuilderParam
  builder: () => void = doNothing
  @StorageProp("statusHeight") statusHeight: number = 0;
  @StorageProp("navHeight") navHeight: number = 0;

  @Builder
  buildContent() {
    this.builder()
  }

  close() {
    animateTo({
      duration: this.param.closeAnimationDuration, onFinish: () => {
        this.param.onClose();
        this.param.context!.getPromptAction().closeCustomDialog(this.param.contentNode)
      }
    }, () => {
      this.param.show = false;
    })
  }

  getX() {
    if (this.param.direction === DrawerDirection.rightToLeft) {
      return (this.param.show ? this.param.x : this.param.dialogWidth + 120)
    } else if (this.param.direction === DrawerDirection.leftToRight) {
      return (this.param.show ? this.param.x : -(AppStorage.get("windowWidth") as number) - 120)
    } else {
      return this.param.x
    }


  }

  getY() {
    if (this.param.direction === DrawerDirection.bottomToTop) {
      return (this.param.show ? this.param.y : this.param.dialogHeight + 120)
    } else if (this.param.direction === DrawerDirection.topToBottom) {
      return (this.param.show ? this.param.y : -(AppStorage.get("windowHeight") as number) - 120)
    } else {
      return this.param.y
    }


  }

  build() {

    Column({ space: 10 }) {
      this.buildContent()
    }
    .gesture(
      PanGesture()
        .onActionStart((event) => {
          if (!this.param.needPan) {
            return;
          }
        })
        .onActionUpdate((event: GestureEvent) => {

          if (!this.param.needPan) {
            return;
          }


          if (this.param.direction === DrawerDirection.bottomToTop) {
            if (event.offsetY < 0) {
              this.param.y = 0
            } else {
              this.param.y = event.offsetY
            }
          } else if (this.param.direction === DrawerDirection.topToBottom) {
            if (event.offsetY > 0) {
              this.param.y = 0
            } else {
              this.param.y = event.offsetY
            }
          } else if (this.param.direction === DrawerDirection.leftToRight) {
            if (event.offsetX > 0) {
              this.param.x = 0
            } else {
              this.param.x = event.offsetX
            }
          } else if (this.param.direction === DrawerDirection.rightToLeft) {
            if (event.offsetX < 0) {
              this.param.x = 0
            } else {
              this.param.x = event.offsetX
            }
          }

          logInfo(LogConstants.component, `this.y is ${this.param.y}`)
        })
        .onActionEnd((_: GestureEvent) => {
          if (!this.param.needPan) {
            return;
          }
          if (this.param.direction === DrawerDirection.bottomToTop) {
            if (this.param.y > this.param.dialogHeight / 3) {
              this.close();

            } else {
              animateTo({ duration: 300 }, () => {
                this.param.y = 0
              })
            }
          } else if (this.param.direction === DrawerDirection.topToBottom) {
            if (this.param.y < -(this.param.dialogHeight / 3)) {
              this.close();

            } else {
              animateTo({ duration: 300 }, () => {
                this.param.y = 0
              })
            }
          } else if (this.param.direction === DrawerDirection.leftToRight) {
            if (this.param.x < -(this.param.dialogWidth / 3)) {
              this.close();

            } else {
              animateTo({ duration: 300 }, () => {
                this.param.x = 0
              })
            }
          } else if (this.param.direction === DrawerDirection.rightToLeft) {
            if (this.param.x > this.param.dialogWidth / 3) {
              this.close();

            } else {
              animateTo({ duration: 300 }, () => {
                this.param.x = 0
              })
            }
          }

        })
    )
    .offset({
      y: this.getY()
    , x: this.getX()
    })

    .onAreaChange((old: Area, newA: Area) => {
      this.param.dialogWidth = newA.width as number
      this.param.dialogHeight = newA.height as number
    })
    .height((this.param.direction === DrawerDirection.leftToRight ||
      this.param.direction === DrawerDirection.rightToLeft) ? "100%" : "unset")

    .width((this.param.direction === DrawerDirection.bottomToTop ||
      this.param.direction === DrawerDirection.topToBottom) ? "100%" : "unset")
    .backgroundColor(this.param.backgroundColor)
    .transition(TransitionEffect.asymmetric(
      TransitionEffect.OPACITY.animation({ duration: this.param.openAnimationDuration })
        .combine(
          TransitionEffect.move(this.param.direction === DrawerDirection.bottomToTop ?
          TransitionEdge.BOTTOM :
            this.param.direction === DrawerDirection.topToBottom ?
            TransitionEdge.TOP : this.param.direction === DrawerDirection.leftToRight ?
            TransitionEdge.START : TransitionEdge.END
          )
            .animation({ duration: this.param.openAnimationDuration })
        ),
      TransitionEffect.OPACITY.animation({
        delay: this.param.closeAnimationDuration,
        duration: this.param.closeAnimationDuration
      })
      // .combine(
      // TransitionEffect.move(TransitionEdge.BOTTOM).animation({ duration: this.param.closeAnimationDuration }))
    ))
  }
}


// @Builder
// export function CustomDrawerDialogBox( builder: CustomBuilder, param: _CustomDrawerDialogParam) {
//   CustomDrawerDialogComponent({ param: param,builder:builder })
// }



