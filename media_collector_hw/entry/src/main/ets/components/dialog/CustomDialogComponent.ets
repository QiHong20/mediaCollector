import { doNothing } from '../BaseDetailPage';



//自定义弹框
@CustomDialog
export struct CustomerDialogComponent {
  controller?: CustomDialogController
  @Prop customBgColor: Resource | string = $r("app.color.background_color3")
  @Prop initIndex: number = 0;
  @BuilderParam
  contentBuilder: (controller?: CustomDialogController) => void = doNothing;

  aboutToAppear(): void {

  }

  build() {
    Stack() {
      this.contentBuilder(this.controller)
    }
    .alignContent(Alignment.TopStart)
    // .height("100%")
    // .width("100%")
    .backgroundColor(this.customBgColor)
    // // .width(options.width)
    .constraintSize({
      minHeight: 50,
      maxHeight: 300,
      minWidth: 240,
      maxWidth: "80%"
    })

  }
}
