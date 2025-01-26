@Component
export struct SubmitButton {
  @Prop loading: boolean = false;
  @Prop title: string = ''

  build() {
    Button({ stateEffect: true }) {
      Row() {
        LoadingProgress()
          .width(20)
          .height(20)
          .margin({ left: 12 })
          .color($r("app.color.point_color"))
          .visibility(this.loading ? Visibility.Visible : Visibility.Hidden)
        Text(this.title)
          .fontSize(14)
          .fontColor($r("app.color.point_color"))
          .margin({ left: 5, right: 12 })
        LoadingProgress()
          .width(20)
          .height(20)
          .margin({ left: 12 })
          .color($r("app.color.point_color"))
          .visibility(Visibility.Hidden)
      }.alignItems(VerticalAlign.Center).width(90).height(40)
    }
    .backgroundColor($r("app.color.background_color1"))
    .height(40)
    .width("100%")
  }
}