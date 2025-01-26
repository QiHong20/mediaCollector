import { RectShape } from '@kit.ArkUI';
import { LogConstants } from '../common/LogConstants';
import { logInfo } from '../utils/LogUtils';


/**
 * 评分
 */
@Component
export struct RateSelect {
  @Prop rating: number = 0;
  @State ratingIndicator: boolean = true;
  @State ratingStepSize: number = 0.5;
  @Prop rateWidth: number = 20
  @Prop unSelectColor: string | Resource = "#ff727272"
  @Prop selectedColor: string | Resource = $r("app.color.point_color")
  @Prop space: number = 10
  onChange: (value: number) => void = () => {
  };

  @Builder
  unSelect() {
    Image($r("app.media.rate3"))
      .fillColor(this.unSelectColor)
      .width(this.rateWidth)
      .height(this.rateWidth)
  }

  /**
   * rate (rate-1)-rate 为该rate所属空间
   * @param rate
   */
  @Builder
  selected(rate: number) {
    Image($r("app.media.rate1"))
      .fillColor(this.selectedColor)
      .clipShape(new RectShape()
        .width(this.rating >= rate ? this.rateWidth :
          (this.rating <= (rate - 1) ? 0 : (1 - (rate - this.rating)) / 1 * this.rateWidth))
        .height(this.rateWidth))
      .width(this.rateWidth)
      .height(this.rateWidth)

  }

  getRating(localX: number): number {
    // let rating =  localX / ((this.rateWidth + this.space))
    //
    // return Math.floor(rating/this.ratingStepSize)*this.ratingStepSize
    //

    let index = Math.floor(localX / ((this.rateWidth + this.space)))

    let x = localX % (this.rateWidth + this.space);
    let offset: number = 0;
    if (x > this.rateWidth) {
      offset = 1
    } else {
      offset = localX % ((this.rateWidth + this.space)) / this.rateWidth
    }
    let rating = index + offset

    let result = Math.ceil(rating / this.ratingStepSize) * this.ratingStepSize
    result = Math.max(result, 0)
    result = Math.min(result, 5)
    return result
  }

  build() {

    Row({ space: this.space }) {
      Stack() {
        this.unSelect()
        this.selected(1)

      }
      .width(this.rateWidth)
      .height(this.rateWidth)

      Stack() {
        this.unSelect()
        this.selected(2)

      }.width(this.rateWidth)
      .height(this.rateWidth)

      Stack() {
        this.unSelect()
        this.selected(3)
      }.width(this.rateWidth)
      .height(this.rateWidth)

      Stack() {
        this.unSelect()
        this.selected(4)
      }.width(this.rateWidth)
      .height(this.rateWidth)

      Stack() {
        this.unSelect()
        this.selected(5)
      }.width(this.rateWidth)
      .height(this.rateWidth)
    }
    .alignItems(VerticalAlign.Center)
    .gesture(
      GestureGroup(GestureMode.Exclusive,
        TapGesture({ count: 1 }).onAction((event: GestureEvent) => {
          if (!this.ratingIndicator) {
            return;
          }
          logInfo(LogConstants.component, `start click component is ${JSON.stringify(event)}`)
          this.rating = this.getRating(event.fingerList[0].localX)
          logInfo(LogConstants.component, `当前rating=${this.rating}`)
          this.onChange(this.rating)
        }),
        PanGesture({ direction: PanDirection.Horizontal })
          .onActionStart((event) => {
            // logInfo(LogConstants.component, `start component is ${JSON.stringify(event.target.area.globalPosition)}`)
          })
          .onActionUpdate((event: GestureEvent) => {
            if (!this.ratingIndicator) {
              return;
            }
            logInfo(LogConstants.component, `update event is ${JSON.stringify(event)}`)
            this.rating = this.getRating(event.fingerList[0].localX)
            logInfo(LogConstants.component, `当前rating=${this.rating}`)
          })
          .onActionEnd((_: GestureEvent) => {
            if (!this.ratingIndicator) {
              return;
            }
            this.onChange(this.rating)
          }))
    )

  }
}