@Builder
export function rateBuilder(image: Resource, color: string | Resource, rate: number, maxRate: number,) {
  Column({ space: 5 }) {
    Image(image)
      .width("100%")
    Stack() {
      Progress({
        value: rate,
        total: maxRate,
        type: ProgressType.Ring
      })
        .style({ strokeWidth: 3, enableScanEffect: false })
        .color(color)// .color({ colors:[[$r("app.color.point_color"),2],[$r("app.color.point_color"),2]] })
          // .height("100%")
        .width("100%")
      Text(`${rate}`.substring(0, 3)).fontColor("#fff")
    }
    .alignContent(Alignment.Center)
    .width("100%")

  }
  .width("100%")
}