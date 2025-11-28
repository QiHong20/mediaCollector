import { HMRouterMgr } from '@hadss/hmrouter';
import { LogConstants } from '../../common/LogConstants';

import { PageConstant } from '../../constant/PageConstant';
import { CartoonPageShowVO } from '../../model/CartoonData';
import { ResourceService } from '../../service/ResourceService';
import { CardTitleModifier } from '../../style/CardStyle';
import { HttpCancel } from '../../utils/HttpUtil';
import { logInfo } from '../../utils/LogUtils';
import { CartoonViewVO } from '../../view/cartoonViewer/CartoonViewerPage';
import { PlayerParam } from '../../view/video/VideoPlayerPage';
import { CoverImage } from '../CoverImage';


@Component
  // @Reusable
@Preview
export struct CartoonPageCard {
  @ObjectLink data: CartoonPageShowVO
  @Prop cartoonTitle: string = ""
  @Prop showFavoriteIcon: boolean = true;


  private httpCancel: HttpCancel = new HttpCancel()
  onClickHandle: Function = () => {
    if(!this.data.isVideo){
      let param: CartoonViewVO = {
        cartoonId: this.data.cartoonId,
        pageId: this.data.id,
        title: this.cartoonTitle
      }
      HMRouterMgr.push({ pageUrl: PageConstant.CartoonViewerPage, param })
    }else{
      let param: PlayerParam = {
        movieFileId: this.data.id,
        title: this.data.fileName,
        posterUrl:ResourceService.getInstance()
          .getCartoonPageUrl({
            id: this.data.id, width: 320, uuid: this.data.uuid
          }),
        // playList: this.datasource.data.map(v => {
        //   let playItem: PlayListItem = {
        //     title: (v as MovieListResponseVO).title,
        //     movieFileId: (v as MovieListResponseVO).videoFileId,
        //     posterUrl:ResourceService.getInstance()
        //       .getMoviePosterUrl({
        //         id: (v as MovieListResponseVO).id,
        //         width: 320,
        //         version:(v as MovieListResponseVO).posterVersion
        //       }),
        //   }
        //   return playItem;
        // })
      }
      HMRouterMgr.push({
        pageUrl: PageConstant.VideoPlayerPage,
        param
      })
    }

  }
  onLongPressHandle?: (data: CartoonPageShowVO) => void;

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
      Stack() {
        CoverImage({
          imageUrl: this.data.isVideo?
            ResourceService.getInstance()
              .getMovieFilePosterUrl({
                id: this.data.id, width: 320
              })
            :ResourceService.getInstance()
            .getCartoonPageUrl({
              id: this.data.cartoonId, width: 320, uuid: this.data.uuid
            }),
          customDraggable: !this.onLongPressHandle
        })
          .width("100%")
          .layoutWeight(1)
        //收藏按钮
        if (this.data.isFavorite === 1 && this.showFavoriteIcon) {
          Image($r("app.media.favorite"))
            .fillColor($r("app.color.point_color"))
            .padding(5)
            .width(30)
            .height(30)
          // .backgroundColor("#ff0")
        }
      }
      .width("100%")
      .layoutWeight(1)
      .alignContent(Alignment.TopEnd)


      Text(this.data.title)
        .attributeModifier(new CardTitleModifier())


    }
    .onClick(() => {
      this.onClickHandle()
    })
    .gesture(LongPressGesture({ repeat: false }).onAction(() => {
      if (this.onLongPressHandle) {
        this.onLongPressHandle(this.data);
      }
    }))
    .height('100%')
    .width('100%')

  }
}