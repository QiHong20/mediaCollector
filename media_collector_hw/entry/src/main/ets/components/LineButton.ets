

@Component
@Preview
export struct LineButton {
  title: string = '123'

  build() {
    // Button(this.title,{ type: ButtonType.Normal, stateEffect: true })
    //   .backgroundColor($r("app.color.background_color3"))
    //   .borderRadius(8)
    //   .borderStyle(BorderStyle.Solid)
    //   .borderWidth(1)
    //   .padding({
    //     top:3,left:15,bottom:3,right:15
    //   })
    //   .fontSize(12)
    //   .borderColor($r("app.color.text_color_unselected"))

    Text(this.title,)
      .backgroundColor($r("app.color.background_color3"))
      .borderRadius(5)
      .borderStyle(BorderStyle.Solid)
      .borderWidth(1)
      .fontColor("#fff")
      .padding({
        top: 7,
        left: 15,
        bottom: 7,
        right: 15
      })
      .fontSize(14)
      .borderColor($r("app.color.text_color_unselected"))

  }
}