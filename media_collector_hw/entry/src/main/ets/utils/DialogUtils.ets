import { ComponentContent } from '@kit.ArkUI';
import _ from '@wolfx/lodash';
import { LogConstants } from '../common/LogConstants';
import { _ConfirmDialogParam, ConfirmDialogBox, ConfirmDialogParam } from './dialog/Confirm';
import { _CustomDialogParam, CustomDialogComponent, CustomDialogParam, DialogParam } from './dialog/CustomDialog';
import {
  _CustomDrawerDialogParam,
  CustomDrawerDialogComponent,
  CustomDrawerDialogParam,
  DrawerDirection
} from './dialog/Drawer';
import { _SheetDialogParam, SheetDialogBox, SheetDialogParam } from './dialog/Sheet';
import { logInfo } from './LogUtils';


export class DialogUtils {
  static openConfirmDialog(context: UIContext, param: ConfirmDialogParam) {

    let dialogParam: _ConfirmDialogParam = {
      title: param.title,
      onConfirm: (): void => {
        param.onConfirm();
      },
      onCancel: (): void => {
        param.onCancel();
      },
      context: context
    }
    let contentNode = new ComponentContent(context, wrapBuilder(ConfirmDialogBox), dialogParam);
    dialogParam.contentNode = contentNode
    context.getPromptAction().openCustomDialog(contentNode, {
      alignment: DialogAlignment.Center,
      isModal: true,
      onWillDismiss: (dismissDialogAction: DismissDialogAction) => {
        console.info("reason" + JSON.stringify(dismissDialogAction.reason))
        console.log("dialog onWillDismiss")
        if (dismissDialogAction.reason == DismissReason.PRESS_BACK) {
          // param.onClose();
          dismissDialogAction.dismiss()
          context.getPromptAction().closeCustomDialog(contentNode)

        }
        if (dismissDialogAction.reason == DismissReason.TOUCH_OUTSIDE) {
          // param.onClose();
          dismissDialogAction.dismiss()
          context.getPromptAction().closeCustomDialog(contentNode)

        }
      }
    })

  }


  static openSheetDialog(context: UIContext, param: SheetDialogParam) {
    let dialogParam: _SheetDialogParam = _.assign(new _SheetDialogParam(), param)
    dialogParam.context = context
    let contentNode = new ComponentContent(context, wrapBuilder(SheetDialogBox), dialogParam);
    dialogParam.contentNode = contentNode
    context.getPromptAction().openCustomDialog(contentNode, {
      alignment: DialogAlignment.Bottom,
      // alignment: DialogAlignment.TopStart,
      offset: { dx: 0, dy: 0 },
      isModal: true,
      onWillDismiss: (dismissDialogAction: DismissDialogAction) => {
        if (dismissDialogAction.reason == DismissReason.PRESS_BACK ||
          dismissDialogAction.reason == DismissReason.TOUCH_OUTSIDE) {
          animateTo({
            duration: dialogParam.closeAnimationDuration, onFinish: () => {
              dismissDialogAction.dismiss()
              context.getPromptAction().closeCustomDialog(contentNode)

            }
          }, () => {
            param.onClose();
            dialogParam.show = false;
          })
        }
      }
    })

  }

  static openCustomDrawerDialog(context: UIContext, builder: (() => void),
    param: CustomDrawerDialogParam): DialogController {
    let dialogParam: _CustomDrawerDialogParam = _.assign(new _CustomDrawerDialogParam(), param)
    let contentNode =
      new ComponentContent(context, wrapBuilder(customDrawerDialogComponentFun), [builder, dialogParam]);
    // let contentNode = new ComponentContent(context, wrapBuilder(customDrawerDialogComponentFun), builder);
    dialogParam.contentNode = contentNode

    dialogParam.context = context
    context.getPromptAction().openCustomDialog(contentNode, {
      alignment: param.direction === DrawerDirection.rightToLeft ? DialogAlignment.TopEnd :
        param.direction === DrawerDirection.leftToRight ? DialogAlignment.TopStart :
          param.direction === DrawerDirection.bottomToTop ? DialogAlignment.BottomStart :
            param.direction === DrawerDirection.topToBottom ? DialogAlignment.TopStart : undefined
    ,
      // alignment: DialogAlignment.TopStart,
      offset: { dx: 0, dy: 0 },
      isModal: true,
      onWillDismiss: (dismissDialogAction: DismissDialogAction) => {
        logInfo(LogConstants.component, `正在关闭弹窗1 ${dialogParam.show}`)
        // if(!dialogParam.show){
        //   dismissDialogAction.dismiss()
        //   context.getPromptAction().closeCustomDialog(contentNode)
        // }

         if (dismissDialogAction.reason == DismissReason.PRESS_BACK ||
          dismissDialogAction.reason == DismissReason.TOUCH_OUTSIDE) {
          animateTo({
            duration: dialogParam.closeAnimationDuration, onFinish: () => {
              logInfo(LogConstants.component, `正在关闭弹窗`)
              dismissDialogAction.dismiss()
              context.getPromptAction().closeCustomDialog(contentNode)
            }
          }, () => {
            // setTimeout(() => {
            // },100)
            dialogParam.show = false;
            param.onClose();
            // dismissDialogAction.dismiss()


          })
        }
      }
    })
    return new DialogController(dialogParam)

  }

  static openCustomDialog(context: UIContext, builder: (() => void), param: CustomDialogParam): DialogController {
    let dialogParam: _CustomDialogParam = _.assign(new _CustomDialogParam(), param)
    let contentNode =
      new ComponentContent(context, wrapBuilder(customDialogComponentFun), [builder, dialogParam]);
    // let contentNode = new ComponentContent(context, wrapBuilder(customDialogComponentFun), builder);
    dialogParam.contentNode = contentNode

    dialogParam.context = context
    context.getPromptAction().openCustomDialog(contentNode, {
      alignment: DialogAlignment.Center,
      // alignment: DialogAlignment.TopStart,
      offset: { dx: 0, dy: 0 },
      isModal: true,

      onWillDismiss: (dismissDialogAction: DismissDialogAction) => {
        if (dismissDialogAction.reason == DismissReason.PRESS_BACK ||
          dismissDialogAction.reason == DismissReason.TOUCH_OUTSIDE) {
          animateTo({
            duration: dialogParam.closeAnimationDuration, onFinish: () => {
              dismissDialogAction.dismiss()
              context.getPromptAction().closeCustomDialog(contentNode)

            }
          }, () => {
            param.onClose();
            dialogParam.show = false;
          })
        }
      }
    })

    return new DialogController(dialogParam)

  }
}

export class DialogController {
  param: DialogParam

  constructor(param: DialogParam) {
    this.param = param;
  }

  close() {
    animateTo({
      duration: 300, onFinish: () => {
        this.param.onClose();
        this.param.context!.getPromptAction().closeCustomDialog(this.param.contentNode)
      }
    }, () => {
      this.param.show = false;
    })
  }
}

@Builder
function customDrawerDialogComponentFun(params: Array<Object>) {
  CustomDrawerDialogComponent({ builder: params[0] as () => void, param: params[1] as _CustomDrawerDialogParam })
}

@Builder
function customDialogComponentFun(params: Array<Object>) {
  CustomDialogComponent({ builder: params[0] as () => void, param: params[1] as _CustomDialogParam })
}

