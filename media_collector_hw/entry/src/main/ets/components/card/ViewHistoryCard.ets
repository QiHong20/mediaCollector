import { HMRouterMgr } from '@hadss/hmrouter';
import { LogConstants } from '../../common/LogConstants';

import { PageConstant } from '../../constant/PageConstant';
import { ViewHistoryResponseVO } from '../../model/UserData';
import { ResourceService } from '../../service/ResourceService';
import { CardSecondLineModifier, CardTitleModifier } from '../../style/CardStyle';
import { HttpCancel } from '../../utils/HttpUtil';
import { logInfo } from '../../utils/LogUtils';
import { CartoonDetailPageParam } from '../../view/cartoon/detail/CartoonDetailPage';
import { MovieDetailPageParam } from '../../view/movie/detail/MovieDetailPage';
import { TvDetailPageParam } from '../../view/tv/detail/TvDetailPage';
import { TvEpisodeDetailPageParam } from '../../view/tv/detail/TvEpisodeDetailPage';
import { TvSeasonDetailPageParam } from '../../view/tv/detail/TvSeasonDetailPage';
import { CoverImage } from '../CoverImage';


@Component
@Preview
  // @Reusable
export struct ViewHistoryCard {
  @Prop data: ViewHistoryResponseVO = new ViewHistoryResponseVO()
  private httpCancel: HttpCancel = new HttpCancel()
  onClickHandle: Function = () => {
    if (this.data.type === 1) {
      let param: MovieDetailPageParam = {
        id: this.data.entityId,
        title: this.data.title
      }

      HMRouterMgr.push({ pageUrl: PageConstant.MOVIE_DETAIL, param: param })
    } else if (this.data.type === 3) {
      let paramTv: TvDetailPageParam = {
        id: this.data.entityId,
        title: this.data.title
      }
      HMRouterMgr.push({ pageUrl: PageConstant.TV_DETAIL, param: paramTv })

    } else if (this.data.type === 4) {
      let paramTvSeason: TvSeasonDetailPageParam = {
        id: this.data.entityId,
        title: this.data.title
      }
      HMRouterMgr.push({ pageUrl: PageConstant.TV_SEASON_DETAIL, param: paramTvSeason })
    } else if (this.data.type === 5) {
      let paramTvEpisode: TvEpisodeDetailPageParam = {
        id: this.data.entityId,
        title: this.data.title
      }
      HMRouterMgr.push({ pageUrl: PageConstant.TV_EPISODE_DETAIL, param: paramTvEpisode })

    } else if (this.data.type === 7) {
      let paramCartoon: CartoonDetailPageParam = {
        id: this.data.entityId,
        title: this.data.title
      }
      HMRouterMgr.push({ pageUrl: PageConstant.CARTOON_DETAIL, param: paramCartoon })

    }
  }

  async aboutToAppear(): Promise<void> {
    this.httpCancel.init();
    if (this.data.entityId <= 0) {
      return;
    }
    logInfo(LogConstants.card, "appear" + this.data.title)
  }

  aboutToDisappear(): void {
    this.httpCancel.cancel()
    logInfo(LogConstants.card, "disappear" + this.data.title)
  }

  getPosterUrl() {
    if (this.data.type === 1) {
      return ResourceService.getInstance()
        .getMoviePosterUrl({
          id: this.data.entityId, width: 320, version: this.data.posterVersion
        })
    } else if (this.data.type === 3) {
      return ResourceService.getInstance()
        .getTvPosterUrl({
          id: this.data.entityId, width: 320, version: this.data.posterVersion
        })
    } else if (this.data.type === 4) {
      return ResourceService.getInstance()
        .getTvSeasonPosterUrl({
          id: this.data.entityId, width: 320, version: this.data.posterVersion
        })
    } else if (this.data.type === 5) {
      return ResourceService.getInstance()
        .getTvEpisodePosterUrl({
          id: this.data.entityId, width: 320, version: this.data.posterVersion
        })
    } else if (this.data.type === 7) {
      return ResourceService.getInstance()
        .getCartoonPosterUrl({
          id: this.data.entityId, width: 320, version: this.data.posterVersion
        })

    }
    return ''

  }

  build() {
    Column({ space: 5 }) {
      // Image(this.imagePixelMap ? this.imagePixelMap : $r("app.media.imageDefault"))
      //   .height(200)
      CoverImage({
        imageUrl: this.getPosterUrl()
      })// showIsNew: !this.data.lastViewTime && !this.data.viewed,
        // showProgress: (this.data.viewed === -1 &&(!!this.data.viewedPercent&& this.data.viewedPercent > 0 && this.data.viewedPercent < 1)),
        // progress: this.data.viewedPercent
        .layoutWeight(1)
        .width("100%")
      Text(this.data.title)
        .attributeModifier(new CardTitleModifier())
      if (this.data.type === 1) {
        Text(this.data.year)
          .attributeModifier(new CardSecondLineModifier())
      } else if (this.data.type === 3) {
        Text('    ')
          .attributeModifier(new CardSecondLineModifier())
      } else if (this.data.type === 4) {
        Text(`第${this.data.tvSeasonNumber}季·共${this.data.tvEpisodeNumber}集`)
          .attributeModifier(new CardSecondLineModifier())
      } else if (this.data.type === 5) {
        Text(`第${this.data.tvSeasonNumber}季·第${this.data.tvEpisodeNumber}集-${this.data.tvEpisodeTitle}`)
          .attributeModifier(new CardSecondLineModifier())
      } else if (this.data.type === 7) {
        Text(`共${this.data.pageAmount}页`)
          .attributeModifier(new CardSecondLineModifier())
      }


    }

    .onClick
    (() => {
      this
        .onClickHandle()
    }

    )
    .height('100%')
    .width('100%')

  }
}