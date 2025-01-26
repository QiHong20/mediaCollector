import { HMRouterMgr } from '@hadss/hmrouter';
import { LogConstants } from '../../common/LogConstants';

import { PageConstant } from '../../constant/PageConstant';
import { CollectionListResponseVO } from '../../model/CollectionData';
import { ResourceService } from '../../service/ResourceService';
import { CardSecondLineModifier, CardTitleModifier } from '../../style/CardStyle';
import { logInfo } from '../../utils/LogUtils';
import { CollectionDetailPageParam } from '../../view/collection/detail/CollectionDetailPage';
import { CollectionCardViewModel } from '../../viewmodel/card/CollectionCardViewModel';
import { CoverImage } from '../CoverImage';
import { RateSelect } from '../RateSelectComponent';


@Component
@Preview
  // @Reusable
export struct CollectionCard {
  @ObjectLink data: CollectionListResponseVO
  @State collectionCardViewModel: CollectionCardViewModel = new CollectionCardViewModel();

  onClickHandle: Function = () => {
    let paramCollection: CollectionDetailPageParam = {
      id: this.data.id,
      title: this.data.name
    }
    HMRouterMgr.push({ pageUrl: PageConstant.COLLECTION_DETAIL, param: paramCollection })
  }

  async aboutToAppear(): Promise<void> {
    this.collectionCardViewModel.init(getContext(this), this.data);

    logInfo(LogConstants.card, "appear" + this.data.name)
  }

  aboutToDisappear(): void {
    this.collectionCardViewModel.destroy()

    logInfo(LogConstants.card, "disappear" + this.data.name)
  }

  build() {
    Stack() {
      Badge({
        count: this.data.movieAmount,
        style: { badgeColor: $r("app.color.point_color") },
        position: BadgePosition.RightTop,
      }) {
        Column({ space: 5 }) {
          // Image(this.imagePixelMap ? this.imagePixelMap : $r("app.media.imageDefault"))
          //   .height(200)
          CoverImage({
            imageUrl: ResourceService.getInstance()
              .getCollectionPosterUrl({
                id: this.data.id, width: 240, version: this.data.posterVersion
              })
          })
            .layoutWeight(1)
            .width("100%")
          Text(this.data.name)
            .attributeModifier(new CardTitleModifier())
          if (this.data?.extendPropertyType === 'userRate') {
            Column() {
              RateSelect({
                rating: this.data.userRate,
                ratingIndicator: true,
                space: 3,
                rateWidth: 15,
                onChange: (value: number) => {
                  this.collectionCardViewModel.rate(value);
                }
              })
            }.width("100%")
            .alignItems(HorizontalAlign.Start)
          } else if (this.data?.extendPropertyType === 'userAvgRate') {
            Column() {
              RateSelect({
                rating: parseFloat(this.data.extendProperty),
                ratingIndicator: false,
                space: 3,
                rateWidth: 15
              })
            }.width("100%")
            .alignItems(HorizontalAlign.Start)
          } else {
          Text(this.data?.extendProperty?.toString())
            .attributeModifier(new CardSecondLineModifier())
          }
        }
        .onClick(() => {
          this.onClickHandle()
        })
        .height('100%')
        .width('100%')
      }

      if (this.collectionCardViewModel.loading) {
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