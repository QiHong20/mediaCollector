import { EditValueModifier } from '../../style/EditStyle';

import { EntityRenameCardData } from '../../view/batchRename/BatchRenamePage';


@Component
@Preview
export struct BatchRenameCard {
  @ObjectLink data: EntityRenameCardData

  // @State libraryCardViewModel: BatchRenameCardViewModel = new BatchRenameCardViewModel();

  async aboutToAppear(): Promise<void> {
    // this.libraryCardViewModel.init(this.data);
  }

  aboutToDisappear(): void {
    // this.libraryCardViewModel.destroy();
  }

  build() {
    Stack() {
      Column({ space: 10 }) {
        Text(this.data.originalTitle)
          .fontSize(12)
          .fontColor("#ffb8b8b8")
          .width("100%")


        TextInput({ text: this.data.title })
          .attributeModifier(new EditValueModifier())
          .onChange((v => {
            this.data.changeTitle(v)
          }))
        Image($r("app.media.select_down"))
          .fillColor("#fff")
          .height(20)
          .width(20)

        Text(this.data.titleAfter)
          .fontSize(14)
          .padding(15)
          .backgroundColor($r("app.color.background_color1"))
          .borderRadius(15)
          .fontColor("#fff")
          .width("100%")

      }
      .alignItems(HorizontalAlign.Center)
      .backgroundColor($r("app.color.background_color3"))
      .padding(10)
      .borderRadius(10)
      .height('100%')
      .width('100%')
      .justifyContent(FlexAlign.SpaceAround)
    }
    .height('100%')
    .width('100%')
  }
}