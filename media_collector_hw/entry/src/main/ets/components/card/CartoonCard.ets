import { HMRouterMgr } from '@hadss/hmrouter';
import { LogConstants } from '../../common/LogConstants';

import { PageConstant } from '../../constant/PageConstant';
import { CartoonListResponseVO } from '../../model/CartoonData';
import { ResourceService } from '../../service/ResourceService';
import { CardSecondLineModifier, CardThirdLineModifier, CardTitleModifier } from '../../style/CardStyle';
import { logInfo } from '../../utils/LogUtils';
import { CartoonDetailPageParam } from '../../view/cartoon/detail/CartoonDetailPage';
import { CartoonCardViewModel } from '../../viewmodel/card/CartoonCardViewModel';
import { CoverImage } from '../CoverImage';
import { RateSelect } from '../RateSelectComponent';


@Component
  // @Reusable
@Preview
export struct CartoonCard {
  @ObjectLink data: CartoonListResponseVO
  @State cartoonCardViewModel: CartoonCardViewModel = new CartoonCardViewModel();

  onClickHandle: Function = () => {
    let paramCartoon: CartoonDetailPageParam = {
      id: this.data.id,
      title: this.data.title
    }
    HMRouterMgr.push({ pageUrl: PageConstant.CARTOON_DETAIL, param: paramCartoon })
  }

  async aboutToAppear(): Promise<void> {
    this.cartoonCardViewModel.init(getContext(this), this.data);

    logInfo(LogConstants.card, "appear" + this.data.title)
  }

  aboutToDisappear(): void {
    this.cartoonCardViewModel.destroy()

    logInfo(LogConstants.card, "disappear" + this.data.title)
  }

  build() {
    Stack() {
      Column({ space: 5 }) {
        // Image(this.imagePixelMap ? this.imagePixelMap : $r("app.media.imageDefault"))
        //   .height(200)
        CoverImage({
          imageUrl: ResourceService.getInstance()
            .getCartoonPosterUrl({
              id: this.data.id, width: 320, version: this.data.coverVersion
            }),
          showIsNew: !this.data.lastViewTime && !this.data.viewed,
          showProgress: (this.data.viewed === -1 && this.data.viewedPercent > 0 && this.data.viewedPercent < 1),
          progress: this.data.viewedPercent
        })
          .width("100%")
          .layoutWeight(1)

        Text(this.data.title)
          .attributeModifier(new CardTitleModifier())
        if(this.data.pageAmount){
        Text(`共${this.data.pageAmount}页`)
          .attributeModifier(new CardSecondLineModifier())
        }else if(this.data.childAmount){
          Text(`共${this.data.childAmount}集`)
            .attributeModifier(new CardSecondLineModifier())
        }
        if (this.data?.extendPropertyType === 'userRate') {
          Column() {
            RateSelect({
              rating: this.data.userRate,
              ratingIndicator: true,
              space: 3,
              rateWidth: 15,
              onChange: (value: number) => {
                this.cartoonCardViewModel.rate(value);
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
            .attributeModifier(new CardThirdLineModifier())
        }

      }
      .onClick(() => {
        this.onClickHandle()
      })
      .height('100%')
      .width('100%')

      if (this.cartoonCardViewModel.loading) {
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


      if (this.data.selectStatus !== 0) {
        Column() {
          if (this.data.selectStatus === 1) {
            Image($r("app.media.selected"))
              .fillColor($r("app.color.point_color"))
              .width(20)
              .height(20)

          } else {
            Image($r("app.media.unselected"))
              .fillColor("#ff949494")
              .width(20)
              .height(20)
          }
        }
        .padding(10)
        .backgroundColor(this.data.selectStatus === 1 ? "#80000000" : "unset")
        .borderWidth({ bottom: this.data.selectStatus === 1 ? 1 : 0 })
        .borderColor($r("app.color.point_color"))
        .alignItems(HorizontalAlign.Start)
        .height('100%')
        .width('100%')
      }

    }
    .height('100%')
    .width('100%')

  }
}