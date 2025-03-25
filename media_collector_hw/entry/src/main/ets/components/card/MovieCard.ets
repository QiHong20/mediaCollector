import { HMRouterMgr } from '@hadss/hmrouter';
import { HMRouterTransitions } from '@hadss/hmrouter-transitions';
import { LogConstants } from '../../common/LogConstants';

import { PageConstant } from '../../constant/PageConstant';
import { MovieListResponseVO } from '../../model/MovieData';
import { ResourceService } from '../../service/ResourceService';
import { CardSecondLineModifier, CardThirdLineModifier, CardTitleModifier } from '../../style/CardStyle';
import { logInfo } from '../../utils/LogUtils';
import { MovieDetailPageParam } from '../../view/movie/detail/MovieDetailPage';
import { MovieCardViewModel } from '../../viewmodel/card/MovieCardViewModel';
import { CoverImage } from '../CoverImage';
import { RateSelect } from '../RateSelectComponent';
import { util } from '@kit.ArkTS';


@Component
@Preview
  // @Reusable
export struct MovieCard {
  @ObjectLink data: MovieListResponseVO
  @State movieCardViewModel: MovieCardViewModel = new MovieCardViewModel();

  @State posterId:string=util.generateRandomUUID(true)
  onClickHandle: Function = () => {
    let param: MovieDetailPageParam = {
      id: this.data.id,
      title: this.data.title
    }
    const animator = HMRouterTransitions.cardLongTake(this.posterId, 'poster', {
      onTransitionStart: () => {
      },
      onTransitionEnd: () => {
      }
    });
    // HMRouterMgr.push({ pageUrl:  PageConstant.MOVIE_DETAIL, param: param});
    HMRouterMgr.push({ pageUrl:  PageConstant.MOVIE_DETAIL, param: param, animator: animator });
  }

  async aboutToAppear(): Promise<void> {
    this.movieCardViewModel.init(getContext(this), this.data);
    logInfo(LogConstants.card, "appear" + this.data.title)
  }

  aboutToDisappear(): void {
    this.movieCardViewModel.destroy();
    logInfo(LogConstants.card, "disappear" + this.data.title)
  }

  build() {
    Stack() {
      Column({ space: 5 }) {
        // Image(this.imagePixelMap ? this.imagePixelMap : $r("app.media.imageDefault"))
        //   .height(200)
        CoverImage({
          customDraggable: false,
          imageUrl: ResourceService.getInstance()
            .getMoviePosterUrl({
              id: this.data.id, width: 320, version: this.data.posterVersion
            }),
          showIsNew: !this.data.lastViewTime && !this.data.viewed,
          showProgress: (this.data.viewed === -1 &&
            (!!this.data.viewedPercent && this.data.viewedPercent > 0 && this.data.viewedPercent < 1)),
          progress: this.data.viewedPercent
        })
          .id(this.posterId)
          .layoutWeight(1)
          .width("100%")
        Text(this.data.title)
          .attributeModifier(new CardTitleModifier())
        Text(this.data.year ? this.data.year : "unknown")
          .attributeModifier(new CardSecondLineModifier())
        if (this.data?.extendPropertyType === 'userRate') {
          Column() {
            RateSelect({
              rating: this.data.userRate,
              ratingIndicator: true,
              space: 3,
              rateWidth: 15,
              onChange: (value: number) => {
                this.movieCardViewModel.rate(value);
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
          || this.data?.extendPropertyType === 'fc2Rate'
          || this.data?.extendPropertyType === 'tmdbRate'
          || this.data?.extendPropertyType === 'doubanRate'
          || this.data?.extendPropertyType === 'dmmRate') {
          Row() {
            if (this.data?.extendProperty?.toString()) {
              if (this.data?.extendPropertyType === 'imdbRate') {
                Image($r("app.media.imdbLogo")).height(15).margin({ right: 5 })
              } else if (this.data?.extendPropertyType === 'fc2Rate') {
                Image($r("app.media.fc2Logo")).height(15).margin({ right: 5 })
              } else if (this.data?.extendPropertyType === 'tmdbRate') {
                Image($r("app.media.tmdbLogo")).height(15).margin({ right: 5 })
              } else if (this.data?.extendPropertyType === 'doubanRate') {
                Image($r("app.media.douban")).height(15).margin({ right: 5 })
              } else if (this.data?.extendPropertyType === 'dmmRate') {
                Image($r("app.media.dmm")).height(15).margin({ right: 5 })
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


      if (this.movieCardViewModel.loading) {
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