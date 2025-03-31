import { HMRouterMgr } from '@hadss/hmrouter';
import { LogConstants } from '../../common/LogConstants';

import { PageConstant } from '../../constant/PageConstant';
import { DownloadTaskListResponseVO } from '../../model/DownloadTaskData';
import { LibrarySearchAllResponseVO, SourceVO } from '../../model/LibraryData';
import { HttpCancel } from '../../utils/HttpUtil';
import { logInfo } from '../../utils/LogUtils';
import { ActorDetailPageParam } from '../../view/actor/detail/ActorDetailPage';
import { CartoonDetailPageParam } from '../../view/cartoon/detail/CartoonDetailPage';
import { CollectionDetailPageParam } from '../../view/collection/detail/CollectionDetailPage';
import { MovieDetailPageParam } from '../../view/movie/detail/MovieDetailPage';
import { TvDetailPageParam } from '../../view/tv/detail/TvDetailPage';
import { TvEpisodeDetailPageParam } from '../../view/tv/detail/TvEpisodeDetailPage';
import { TypeDetailPageParam } from '../../view/typeList/TypeListPage';
import { CoverImage } from '../CoverImage';
import { CustomerDialogComponent } from '../dialog/CustomDialogComponent';


@Component
  // @Reusable
@Preview
export struct DownloadTaskCard {
  @ObjectLink data: DownloadTaskListResponseVO
  private httpCancel: HttpCancel = new HttpCancel()


  async aboutToAppear(): Promise<void> {
    this.httpCancel.init();
    logInfo(LogConstants.card, "appear" + this.data.name)
  }

  aboutToDisappear(): void {
    this.httpCancel.cancel()
    logInfo(LogConstants.card, "disappear" + this.data.name)
  }



  build() {
    Row({ space: 10 }) {
      // CoverImage({
      //   imageTitle: this.data.title,
      //   imageUrl: this.getUrl()
      // })
      //   .borderRadius(5)
      //   .height('100%')
      //   .width(100)
      Column({ space: 5 }) {
        Row({ space: 5 }) {
          Text(this.data.name)
            .maxLines(1)
            .textOverflow({ overflow: TextOverflow.Ellipsis })
            .wordBreak(WordBreak.BREAK_ALL)
            .textAlign(TextAlign.Start)
            .fontColor("#fff")
            .fontSize(14)
        }

        Text(this.data.name)
          .maxLines(1)
          .textOverflow({ overflow: TextOverflow.Ellipsis })
          .wordBreak(WordBreak.BREAK_ALL)
          .textAlign(TextAlign.Start)
          .fontColor("#ffc6c6c6")
          .fontSize(12)
      }
      .layoutWeight(1)
      .justifyContent(FlexAlign.Center)
      .alignItems(HorizontalAlign.Start)
      .height('100%')

      Blank()

        Image($r("app.media.play"))
          .fillColor($r("app.color.point_color"))
          .width(25)// .padding(20)
          .height(25)

    }
    .onClick(() => {
      this.onClickHandle()
    })
    .padding({
      left: 10,
      right: 10,
      top: 10,
      bottom: 10
    })
    .height('100%')
    .borderRadius(5)
    .width('100%')
    .backgroundColor($r("app.color.background_color1"))

  }

  onClickHandle() {
  }
}