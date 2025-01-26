import { HMRouterMgr } from '@hadss/hmrouter';
import { LogConstants } from '../../common/LogConstants';

import { PageConstant } from '../../constant/PageConstant';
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
export struct SearchCard {
  @ObjectLink data: LibrarySearchAllResponseVO
  private httpCancel: HttpCancel = new HttpCancel()

  @Builder
  librarySelectBoxBuilder() {
    Column({ space: 10 }) {
      Text(`选择来源`)
        .fontColor("#fff")
        .fontSize(14)


      List({ space: 10 }) {
        ForEach(this.data.sourceList, (item: SourceVO) => {
          ListItem() {
            Row({ space: 10 }) {
              CoverImage({ imageTitle: item.libraryName, customTextSize: 16 })
                .height(50)
                .width(50)
                .borderRadius(50)
                .clip(true)
              Text(item.libraryName)
                .fontColor("#fff")
                .fontSize(14)
            }
            .height("100%")
            .width("100%")
          }
          .onClick(() => {
            this.onClickHandle(item.libraryId, item.type)
            this.selectController.close()
          })
          .height(50)
          .width("100%")


        }, (item: SourceVO) => JSON.stringify(item))
      }
    }
    .padding({
      top: 10,
      bottom: 30,
      left: 10,
      right: 10
    })
    .clip(true)
    .alignItems(HorizontalAlign.Start)
  }

  selectController = new CustomDialogController({
    builder: CustomerDialogComponent({
      contentBuilder: () => {
        this.librarySelectBoxBuilder()
      },
    }),
    autoCancel: true,
    onWillDismiss: (dismissDialogAction: DismissDialogAction) => {
      console.info("reason=" + JSON.stringify(dismissDialogAction.reason))
      console.log("dialog onWillDismiss")
      if (dismissDialogAction.reason == DismissReason.PRESS_BACK) {
        dismissDialogAction.dismiss()
      }
      if (dismissDialogAction.reason == DismissReason.TOUCH_OUTSIDE) {
        dismissDialogAction.dismiss()
      }
    },
    alignment: DialogAlignment.Center,
    // alignment: DialogAlignment.TopStart,
    offset: { dx: 0, dy: 0 },
    // offset: { dx: xOffset, dy: (event.target.area.globalPosition.y as number) + 30 },
    gridCount: 4,
    showInSubWindow: false,
    isModal: true,
    customStyle: true,
    cornerRadius: 0,
  })
  onClickHandle: Function = (libraryId?: number, type?: number) => {
    this.getUIContext().getFocusController().clearFocus();
    if (this.data.sourceList.length > 1 && !libraryId) {
      this.selectController.open()
      return;
    }
    switch (this.data.type) {
    // 类别
      case 1:
        let param1: TypeDetailPageParam = {
          propertyName: '类别',
          property: "genre",
          propertyValue: this.data.queryProperty2Value!,
          libraryId: libraryId ? libraryId : this.data.sourceList[0].libraryId,
          libraryType: type ? type : this.data.sourceList[0].type,
          title: this.data.queryProperty2ValueName!,
        }
        HMRouterMgr.push({
          pageUrl: PageConstant.Type_Detail, param: param1
        })
        break;
    // 标签
      case 7:
        let param7: TypeDetailPageParam = {
          propertyName: '标签',
          property: "tag",
          propertyValue: this.data.queryProperty2Value!,
          libraryId: libraryId ? libraryId : this.data.sourceList[0].libraryId,
          libraryType: type ? type : this.data.sourceList[0].type,
          title: this.data.queryProperty2ValueName!,
        }
        HMRouterMgr.push({
          pageUrl: PageConstant.Type_Detail, param: param7
        })
        break;
    // 作者
      case 8:
        let param8: TypeDetailPageParam = {
          propertyName: '作者',
          property: "author",
          propertyValue: this.data.queryProperty2Value!,
          libraryId: libraryId ? libraryId : this.data.sourceList[0].libraryId,
          libraryType: type ? type : this.data.sourceList[0].type,
          title: this.data.queryProperty2ValueName!,
        }
        HMRouterMgr.push({
          pageUrl: PageConstant.Type_Detail, param: param8
        })
        break;
      case 2:
        let paramCollection: CollectionDetailPageParam = {
          id: this.data.id,
          title: this.data.title
        }
        HMRouterMgr.push({ pageUrl: PageConstant.COLLECTION_DETAIL, param: paramCollection })
        break;
      case 3:
        let param:MovieDetailPageParam={
          id:this.data.id,
          title:this.data.title
        }

        HMRouterMgr.push({ pageUrl: PageConstant.MOVIE_DETAIL, param: param })
        break;
      case 4:
        let paramTv:TvDetailPageParam={
          id:this.data.id,
          title:this.data.title
        }
        HMRouterMgr.push({ pageUrl: PageConstant.TV_DETAIL, param: paramTv})
        break;
      case 5:
        let paramTvEpisode:TvEpisodeDetailPageParam={
          id:this.data.id,
          title:this.data.title
        }
        HMRouterMgr.push({ pageUrl: PageConstant.TV_EPISODE_DETAIL, param: paramTvEpisode })
        break;
      case 6:
        let paramCartoon:CartoonDetailPageParam={
          id:this.data.id,
          title:this.data.title
        }
        HMRouterMgr.push({ pageUrl: PageConstant.CARTOON_DETAIL, param: paramCartoon })
        break;
      case 9:
        let paramActor: ActorDetailPageParam = {
          id: this.data.id,
          title: this.data.title
        }
        HMRouterMgr.push({ pageUrl: PageConstant.ACTOR_DETAIL, param: paramActor })
        break;
    }

  }

  async aboutToAppear(): Promise<void> {
    this.httpCancel.init();
    logInfo(LogConstants.card, "appear" + this.data.title)
  }

  aboutToDisappear(): void {
    this.httpCancel.cancel()
    logInfo(LogConstants.card, "disappear" + this.data.title)
  }

  getUrl(): string {
    switch (this.data.type) {
      case 2:
        return `/resource/collection/${this.data.id}/poster/byte?width=240${this.data.posterVersion !== 1 ?
          '&version=' + this.data.posterVersion : ''}`
      case 3:
        return `/resource/movie/${this.data.id}/poster/byte?width=240${this.data.posterVersion !== 1 ?
          '&version=' + this.data.posterVersion : ''}`
      case 4:
        return `/resource/tv/${this.data.id}/poster/byte?width=240${this.data.posterVersion !== 1 ?
          '&version=' + this.data.posterVersion : ''}`;
      case 5:
        return `/resource/tvEpisode/${this.data.id}/poster/byte?width=240${this.data.posterVersion !== 1 ?
          '&version=' + this.data.posterVersion : ''}`;
      case 6:
        return `/resource/cartoon/${this.data.id}/cover/byte?width=240${this.data.posterVersion !== 1 ?
          '&version=' + this.data.posterVersion : ''}`;
      case 9:
        return `/resource/actor/${this.data.id}/thumb/byte?width=240${this.data.posterVersion !== 1 ?
          '&version=' + this.data.posterVersion : ''}`
      default:
        return ''

    }
  }

  build() {
    Row({ space: 10 }) {
      CoverImage({
        imageTitle: this.data.title,
        imageUrl: this.getUrl()
      })
        .borderRadius(5)
        .height('100%')
        .width(100)
      Column({ space: 5 }) {
        Row({ space: 5 }) {
          Text(this.data.title)
            .maxLines(1)
            .textOverflow({ overflow: TextOverflow.Ellipsis })
            .wordBreak(WordBreak.BREAK_ALL)
            .textAlign(TextAlign.Start)
            .fontColor("#fff")
            .fontSize(14)

          if (this.data.sourceList.length > 1) {
            Text(`+${this.data.sourceList.length}`)
              .maxLines(1)
              .textOverflow({ overflow: TextOverflow.Ellipsis })
              .wordBreak(WordBreak.BREAK_ALL)
              .textAlign(TextAlign.Start)
              .fontColor($r("app.color.point_color"))
              .fontSize(12)
          }


        }

        Text(this.data.remark)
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

      if (this.data.type === 3 || this.data.type === 4 || this.data.type === 5 || this.data.type === 6) {
        Image($r("app.media.play"))
          .fillColor($r("app.color.point_color"))
          .width(25)// .padding(20)
          .height(25)
      }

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
}