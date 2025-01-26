import { LogConstants } from '../../common/LogConstants';

import { LibraryListResponseVO } from '../../model/LibraryData';
import { CardSecondLineModifier, CardTitleModifier } from '../../style/CardStyle';
import { logInfo } from '../../utils/LogUtils';
import { LibraryCardViewModel } from '../../viewmodel/card/LibraryCardViewModel';


@Component
@Preview
export struct LibraryBackupCard {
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
        Text(this.data.name)
          .attributeModifier(new CardTitleModifier())
          .fontSize(16)
          .fontColor("#fff")
        Text(`备份进度：剩余`)
          .attributeModifier(new CardSecondLineModifier())

        Row({ space: 10 }) {
          Text("备份")
            .fontSize(14)
            .fontColor("#fff")
          Toggle({ type: ToggleType.Switch, isOn: false })// .selectedColor('#007DFF')
            // .switchPointColor('#FFFFFF')
            .onChange((isOn: boolean) => {
              console.info('Component status:' + isOn)
            })
          Blank()
          Text("加密")
            .fontSize(14)
            .fontColor("#fff")
          Toggle({ type: ToggleType.Switch, isOn: false })// .selectedColor('#007DFF')
            // .switchPointColor('#FFFFFF')
            .onChange((isOn: boolean) => {
              console.info('Component status:' + isOn)
            })
        }
        // .height(40)
        // .alignItems(VerticalAlign.Center)
        .width('100%')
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