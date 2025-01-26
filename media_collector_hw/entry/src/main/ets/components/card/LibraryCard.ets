import { LogConstants } from '../../common/LogConstants';

import { LibraryListResponseVO } from '../../model/LibraryData';
import { CardSecondLineModifier } from '../../style/CardStyle';
import { logInfo } from '../../utils/LogUtils';
import { LibraryCardViewModel } from '../../viewmodel/card/LibraryCardViewModel';


@Component
@Preview
export struct LibraryCard {
  @ObjectLink data: LibraryListResponseVO
  @State libraryCardViewModel: LibraryCardViewModel = new LibraryCardViewModel();

  async aboutToAppear(): Promise<void> {
    this.libraryCardViewModel.init(getContext(this), this.data);
    logInfo(LogConstants.card, "appear" + this.data.name)
  }

  aboutToDisappear(): void {
    this.libraryCardViewModel.destroy();
    logInfo(LogConstants.card, "disappear" + this.data.name)
  }

  build() {
    Stack() {
      Column({ space: 10 }) {
        Row() {
          Text(this.data.name)
            .fontSize(16)
            .fontColor("#fff")
          Blank()
          Text(this.data.type === 1 ? "电影" :
            this.data.type === 2 ? "漫画" :
              this.data.type === 3 ? "电视剧" : "未知"
          )
            .fontSize(14)
            .fontColor("#ffa9a9a9")
        }.width("100%")

        Text(`占用空间：剩余`)
          .attributeModifier(new CardSecondLineModifier())
      }
      .backgroundColor($r("app.color.background_color1"))
      .padding(10)
      .borderRadius(10)
      .height('100%')
      .width('100%')
      .justifyContent(FlexAlign.SpaceAround)

      if (this.libraryCardViewModel.loading) {
        Column() {
          LoadingProgress()
            .height(35)
            .width(35)
            .color($r("app.color.point_color"))
        }
        .backgroundColor("#b3000000")
        .justifyContent(FlexAlign.Center)
        .alignItems(HorizontalAlign.Center)
        .height('100%')
        .width('100%')
      }
    }
    .height('100%')
    .width('100%')
  }
}