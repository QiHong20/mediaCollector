import { HMRouterMgr } from '@hadss/hmrouter';

import { PageConstant } from '../../constant/PageConstant';
import { TvListResponseVO } from '../../model/TvData';
import { ResourceService } from '../../service/ResourceService';
import { CardSecondLineModifier, CardThirdLineModifier, CardTitleModifier } from '../../style/CardStyle';
import { CoverImage } from '../CoverImage';
import { TvCardViewModel } from '../../viewmodel/card/TvCardViewModel';
import { LogConstants } from '../../common/LogConstants';
import { logInfo } from '../../utils/LogUtils';
import { TvDetailPageParam } from '../../view/tv/detail/TvDetailPage';
import { RateSelect } from '../RateSelectComponent';


@Component
@Preview
export struct TvCard {
  @ObjectLink data: TvListResponseVO
  @State tvCardViewModel: TvCardViewModel = new TvCardViewModel();
  onClickHandle: Function = () => {
    let paramTv: TvDetailPageParam = {
      id: this.data.id,
      title: this.data.title
    }
    HMRouterMgr.push({ pageUrl: PageConstant.TV_DETAIL, param: paramTv })


  }


  async aboutToAppear(): Promise<void> {
    this.tvCardViewModel.init(getContext(this), this.data);
    if (this.data.id <= 0) {
      return;
    }
    logInfo(LogConstants.card, "appear" + this.data.title)
  }

  aboutToDisappear(): void {
    logInfo(LogConstants.card, "disappear" + this.data.title)
    this.tvCardViewModel.destroy()

  }

  build() {
    Stack() {
      Column({ space: 5 }) {
        // Image(this.imagePixelMap ? this.imagePixelMap : $r("app.media.imageDefault"))
        //   .height(200)
        CoverImage({
          imageUrl: ResourceService.getInstance()
            .getTvPosterUrl({
              id: this.data.id, width: 320, version: this.data.posterVersion
            }),
          showIsNew: !this.data.lastViewTime && !this.data.viewed,
          // showProgress: (this.data.viewed === -1 && this.data.viewedPercent > 0 && this.data.viewedPercent < 1),
          // progress: this.data.viewedPercent
        })
          .layoutWeight(1)
          .width("100%")
        Text(this.data.title)
          .attributeModifier(new CardTitleModifier())
        Text(`共${this.data.seasonAmount}季`)
          .attributeModifier(new CardSecondLineModifier())
        if (this.data?.extendPropertyType === 'userRate') {
          Column() {
            RateSelect({
              rating: this.data.userRate,
              ratingIndicator: true,
              space: 3,
              rateWidth: 15,
              onChange: (value: number) => {
                this.tvCardViewModel.rate(value);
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
        } else if (this.data?.extendPropertyType === 'imdbRate'
          || this.data?.extendPropertyType === 'tmdbRate') {
          Row() {
            if (this.data?.extendProperty?.toString()) {
              if (this.data?.extendPropertyType === 'imdbRate') {
                Image($r("app.media.imdbLogo")).height(15).margin({ right: 5 })
              } else if (this.data?.extendPropertyType === 'tmdbRate') {
                Image($r("app.media.tmdbLogo")).height(15).margin({ right: 5 })
              }
              Text(this.data?.extendProperty?.toString())
                .attributeModifier(new CardThirdLineModifier())
            }
          }.height(15).width("100%")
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

      if (this.tvCardViewModel.loading) {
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