import { LogConstants } from '../../common/LogConstants';

import { MatchListResponseVO } from '../../model/MatchPageData';
import { HttpCancel } from '../../utils/HttpUtil';
import { logInfo } from '../../utils/LogUtils';
import { CoverImage } from '../CoverImage';


@Component
  // @Reusable
@Preview
export struct MatchCard {
  @ObjectLink data: MatchListResponseVO
  private httpCancel: HttpCancel = new HttpCancel()

  async aboutToAppear(): Promise<void> {
    this.httpCancel.init();
    logInfo(LogConstants.card, "appear" + this.data.title)
  }

  aboutToDisappear(): void {
    this.httpCancel.cancel()
    logInfo(LogConstants.card, "disappear" + this.data.title)
  }

  build() {
    Row({ space: 10 }) {
      CoverImage({
        imageTitle: this.data.title,
        imageUrl: this.data.posterUrl
      })
        .borderRadius(5)
        .height('100%')
        .width(100)
      Column({ space: 5 }) {
        Row({ space: 5 }) {
          Text(this.data.title)
            .maxLines(1)
            .textOverflow({ overflow: TextOverflow.Ellipsis })
            .wordBreak(WordBreak.BREAK_ALL)
            .textAlign(TextAlign.Start)
            .fontColor("#fff")
            .fontSize(14)
        }

        Text(this.data.year)
          .maxLines(1)
          .textOverflow({ overflow: TextOverflow.Ellipsis })
          .wordBreak(WordBreak.BREAK_ALL)
          .textAlign(TextAlign.Start)
          .fontColor("#ffc6c6c6")
          .fontSize(12)
      }
      .layoutWeight(1)
      .justifyContent(FlexAlign.Center)
      .alignItems(HorizontalAlign.Start)
      .height('100%')

      Blank()
    }
    .padding({
      left: 10,
      right: 10,
      top: 10,
      bottom: 10
    })
    .height('100%')
    .borderRadius(5)
    .width('100%')
    .backgroundColor($r("app.color.background_color1"))

  }
}