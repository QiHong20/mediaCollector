@Component
export struct SubmitButton {
  @Prop loading: boolean = false;
  @Prop title: string = ''
  @Prop color: string |Resource= $r("app.color.point_color")

  build() {
    Button({ stateEffect: true }) {
      Row({space:10}) {
        LoadingProgress()
          .width(20)
          .height(20)
          // .margin({ left: 12 })
          .color(this.color)
          .visibility(this.loading ? Visibility.Visible : Visibility.Hidden)
        Text(this.title)
          .fontSize(14)
          .fontColor(this.color)
          // .margin({ left: 5, right: 12 })
        LoadingProgress()
          .width(20)
          .height(20)
          // .margin({ left: 12 })
          .color(this.color)
          .visibility(Visibility.Hidden)
      }
      .alignItems(VerticalAlign.Center).width(90).height(40)
      .justifyContent(FlexAlign.Center)
    }
    .backgroundColor($r("app.color.background_color1"))
    .height(40)
    .width("100%")
  }
}