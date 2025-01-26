import { doNothing } from '../../components/BaseDetailPage';
import { ComponentContent, UIContext } from '@kit.ArkUI';

@Observed
export class BaseDialogParam {
  onClose: () => void = () => {
  };
}

@Observed
export class CustomDialogParam extends BaseDialogParam {
  backgroundColor: string | Resource = $r("app.color.background_color3")

}

@Observed
export class _CustomDialogParam extends CustomDialogParam implements DialogParam {
  openAnimationDuration: number = 300;
  closeAnimationDuration: number = 300;
  contentNode?: ComponentContent<Array<Object>>;
  context?: UIContext;
  dialogWidth: number = 0
  dialogHeight: number = 0
  show: boolean = true;
}

export interface DialogParam {
  contentNode?: ComponentContent<Object>;
  context?: UIContext;
  show: boolean;
  onClose: () => void;
}

export interface SheetOperate {
  close: () => void;
}

@Component
export struct CustomDialogComponent {
  @ObjectLink param: _CustomDialogParam
  @BuilderParam
  builder: () => void = doNothing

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

  build() {

    Column({ space: 10 }) {
      this.buildContent()
    }
    .onAreaChange((old: Area, newA: Area) => {
      this.param.dialogWidth = newA.width as number
      this.param.dialogHeight = newA.height as number
    })
    // .height(this.param.dialogHeight)
    // .width(this.param.dialogWidth)
    .backgroundColor(this.param.backgroundColor)

    // .transition(TransitionEffect.asymmetric(
    //   TransitionEffect.OPACITY.animation({ duration: this.param.openAnimationDuration })
    //     .combine(
    //       TransitionEffect.move(this.param.direction === Direction.bottomToTop ?
    //       TransitionEdge.BOTTOM :
    //         this.param.direction === Direction.topToBottom ?
    //         TransitionEdge.TOP : this.param.direction === Direction.leftToRight ?
    //         TransitionEdge.START : TransitionEdge.END
    //       )
    //         .animation({ duration: this.param.openAnimationDuration })
    //     ),
    //   TransitionEffect.OPACITY.animation({
    //     delay: this.param.closeAnimationDuration,
    //     duration: this.param.closeAnimationDuration
    //   })
    // ))
  }
}





