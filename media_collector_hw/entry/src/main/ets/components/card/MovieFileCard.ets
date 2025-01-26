import { MovieFileShowVO } from '../../model/MovieData';
import { ResourceService } from '../../service/ResourceService';
import { CardTitleModifier } from '../../style/CardStyle';
import { CoverImage } from '../CoverImage';


@Component
@Preview
  // @Reusable
export struct MovieFileCard {
  @ObjectLink data: MovieFileShowVO
  onClickHandle: Function = () => {

  }

  async aboutToAppear(): Promise<void> {
  }

  aboutToDisappear(): void {
  }

  build() {
    Stack() {
      Column({ space: 5 }) {
        // Image(this.imagePixelMap ? this.imagePixelMap : $r("app.media.imageDefault"))
        //   .height(200)
        CoverImage({
          imageUrl: ResourceService.getInstance()
            .getMovieFilePosterUrl({
              id: this.data.id, width: 360,
            }),
        })
          .layoutWeight(1)
          .width("100%")
        Text(this.data.fileName)
          .attributeModifier(new CardTitleModifier())


      }
      .onClick(() => {
        this.onClickHandle()
      })
      .height('100%')
      .width('100%')

    }
    .height('100%')
    .width('100%')
  }
}