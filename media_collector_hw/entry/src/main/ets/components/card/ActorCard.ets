import { HMRouterMgr } from '@hadss/hmrouter';
import { LogConstants } from '../../common/LogConstants';

import { PageConstant } from '../../constant/PageConstant';
import { ActorListResponseVO } from '../../model/ActorData';
import { ResourceService } from '../../service/ResourceService';
import { CardSecondLineModifier, CardTitleModifier } from '../../style/CardStyle';
import { logInfo } from '../../utils/LogUtils';
import { ActorDetailPageParam } from '../../view/actor/detail/ActorDetailPage';
import { ActorCardViewModel } from '../../viewmodel/card/ActorCardViewModel';
import { CoverImage } from '../CoverImage';
import { RateSelect } from '../RateSelectComponent';


@Component
  // @Reusable
@Preview
export struct ActorCard {
  @ObjectLink data: ActorListResponseVO
  @State actorCardViewModel: ActorCardViewModel = new ActorCardViewModel();
  onClickHandle: Function = () => {
    let param: ActorDetailPageParam = {
      id: this.data.actorId,
      title: this.data.name
    }

    HMRouterMgr.push({ pageUrl: PageConstant.ACTOR_DETAIL, param: param })
  }

  async aboutToAppear(): Promise<void> {
    this.actorCardViewModel.init(getContext(this), this.data);

    logInfo(LogConstants.card, "appear" + this.data.name)
  }

  aboutToDisappear(): void {
    this.actorCardViewModel.destroy()
    logInfo(LogConstants.card, "disappear" + this.data.name)
  }

  build() {
    Stack() {
      Column({ space: 5 }) {
        CoverImage({
          imageTitle: this.data.name,
          imageUrl: ResourceService.getInstance()
            .getActorPosterUrl({
              id: this.data.actorId, width: 240, version: this.data.thumbVersion
            })
        })
          .layoutWeight(1)
          .width("100%")
        Text(this.data.name)
          .attributeModifier(new CardTitleModifier())

        Text(this.data?.role?.toString())
          .attributeModifier(new CardSecondLineModifier())
        if (this.data?.extendPropertyType === 'userRate') {
          Column() {
            RateSelect({
              rating: this.data.userRate,
              ratingIndicator: true,
              space: 3,
              rateWidth: 15,
              onChange: (value: number) => {
                this.actorCardViewModel.rate(value);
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

      if (this.actorCardViewModel.loading) {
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