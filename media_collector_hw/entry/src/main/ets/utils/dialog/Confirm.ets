@Builder
export function ConfirmDialogBox(param: _ConfirmDialogParam) {
  Column({ space: 20 }) {
    Text(param.title)
      .fontSize(16)
      .fontColor("#fff")
      .width("100%")
      .textAlign(TextAlign.Center)
    Row() {
      Text("取消")
        .fontColor("#FFF")
        .onClick(() => {
          param.onCancel()
          param.context.getPromptAction().closeCustomDialog(param.contentNode)

        })
        .padding(15)
      Text("确认")
        .fontColor($r("app.color.point_color"))
        .onClick(() => {
          param.onConfirm()
          param.context.getPromptAction().closeCustomDialog(param.contentNode)
        })
        .padding(15)
    }
    .width("100%")
    .justifyContent(FlexAlign.SpaceAround)
  }
  .borderWidth(1)
  .borderColor("#ff62000d")
  .backgroundColor($r("app.color.background_color1"))
  .borderRadius(10)
  .padding({top:15})
  // .width(AppStorage.get('currentBreakpoint') === 'sm' ? "80%" : "40%")
  .width("80%")

}


export interface _ConfirmDialogParam extends ConfirmDialogParam {
  contentNode?: ComponentContent<_ConfirmDialogParam>;
  context: UIContext;
}

export interface ConfirmDialogParam {
  title: string,
  onConfirm: () => void;
  onCancel: () => void;
}