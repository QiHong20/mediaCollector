import { HMRouterMgr } from '@hadss/hmrouter';
import { LogConstants } from '../../common/LogConstants';

import { PageConstant } from '../../constant/PageConstant';
import { TvEpisodeSimpleInfoResponseVO } from '../../model/TvData';
import { ResourceService } from '../../service/ResourceService';
import { CardTitleModifier } from '../../style/CardStyle';
import { HttpCancel } from '../../utils/HttpUtil';
import { logInfo } from '../../utils/LogUtils';
import { TvEpisodeDetailPageParam } from '../../view/tv/detail/TvEpisodeDetailPage';
import { CoverImage } from '../CoverImage';


@Component
@Preview
export struct TvEpisodeCard {
  @ObjectLink data: TvEpisodeSimpleInfoResponseVO
  private httpCancel: HttpCancel = new HttpCancel()
  onClickHandle: Function = () => {
    let paramTvEpisode: TvEpisodeDetailPageParam = {
      id: this.data.id,
      title: this.data.title
    }
    HMRouterMgr.push({ pageUrl: PageConstant.TV_EPISODE_DETAIL, param: paramTvEpisode })
  }

  async aboutToAppear(): Promise<void> {
    this.httpCancel.init();
    if (this.data.id <= 0) {
      return;
    }
    logInfo(LogConstants.card, "appear" + this.data.title)
  }

  aboutToDisappear(): void {
    this.httpCancel.cancel()
    logInfo(LogConstants.card, "disappear" + this.data.title)
  }

  build() {
    Column({ space: 5 }) {
      // Image(this.imagePixelMap ? this.imagePixelMap : $r("app.media.imageDefault"))
      //   .height(200)
      CoverImage({
        imageUrl: ResourceService.getInstance()
          .getTvEpisodePosterUrl({
            id: this.data.id, width: 320, version: this.data.posterVersion
          }),
        showIsNew: !this.data.lastViewTime && !this.data.viewed,
        // showProgress: (this.data.viewed === -1 && this.data.viewedPercent > 0 && this.data.viewedPercent < 1),
        // progress: this.data.viewedPercent
      })
        .layoutWeight(1)
        .width("100%")
      Text(`第${this.data.number}集`)
        .attributeModifier(new CardTitleModifier())
    }
    .onClick(() => {
      this.onClickHandle()
    })
    .height('100%')
    .width('100%')

  }
}