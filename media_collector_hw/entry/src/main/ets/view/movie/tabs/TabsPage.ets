import { DrawerHeaderBar } from '../../../components/DrawerHeaderBar'
import { ActorCard } from '../../../components/card/ActorCard'
import { CollectionCard } from '../../../components/card/CollectionCard'
import { ListPage } from '../../../components/ListPage'
import { MovieCard } from '../../../components/card/MovieCard'
import { ActorListResponseVO } from '../../../model/ActorData'
import { BaseEntityData } from '../../../model/BaseData'
import { CollectionListResponseVO } from '../../../model/CollectionData'
import { MovieListResponseVO, MoviePreviewItemVO } from '../../../model/MovieData'
import { ActorListViewModel } from '../../../viewmodel/ActorListViewModel'
import { CollectionListViewModel } from '../../../viewmodel/CollectionListViewModel'
import { MovieListViewModel } from '../../../viewmodel/MovieListViewModel'
import { MovieRecommendListViewModel } from '../../../viewmodel/MovieRecommendPageViewModel'
import { RecommendPage } from '../../../components/RecoomendPage'
import { NameCloudComponent } from '../../statistics/Charts'
import { LibraryListResponseVO } from '../../../model/LibraryData'
import { CommonConstants } from '../../../common/CommonConstants'
import { HMRouterMgr } from '@hadss/hmrouter'
import { PageConstant } from '../../../constant/PageConstant'
import { DialogUtils } from '../../../utils/DialogUtils'
import { WindowUtils } from '../../../utils/WindowUtils'
import { SheetDialogParam } from '../../../utils/dialog/Sheet'
import { ResourceService } from '../../../service/ResourceService'
import { MD5, ToastUtil } from '@pura/harmony-utils'
import { FileUtils } from '../../../utils/FileUtils'
import { ShareUtils } from '../../../utils/ShareUtils'
import { PreviewCard } from '../../../components/card/PreviewCard'
import { MovieTvFavoriteListViewModel } from '../../../viewmodel/MovieTvFavoriteListViewModel'
import { MovieDetailPageParam } from '../detail/MovieDetailPage'
import { UserFavoriteService } from '../../../service/UserFavoriteService'
import { PlayerParam } from '../../video/VideoPlayerPage'

@Builder
function MovieCardBuild(data: BaseEntityData) {


  if ((data as MovieListResponseVO).isCollections) {
    CollectionCard({ data: data as CollectionListResponseVO })
  } else {
    MovieCard({ data: data as MovieListResponseVO })
  }
}


@Builder
export function CollectionCardBuild(data: BaseEntityData) {
  CollectionCard({ data: data as CollectionListResponseVO })

}


@Component
export struct MovieFavoriteDataPage {
  @Prop listPageViewModel: MovieTvFavoriteListViewModel = new MovieTvFavoriteListViewModel()
  @Consume("currLibrary") library: LibraryListResponseVO;
  @StorageProp('currentBreakpoint') currentBreakpoint: string = 'sm';

  build() {
    Column() {
      //头部
      DrawerHeaderBar()
      ListPage({
        libraryId: this.library.id,
        entityCardBuilder: MoviePreviewFavoriteCardBuild,
        listPageViewModel: this.listPageViewModel,
        gridItemHeight: CommonConstants.getBoxConfigType(this.currentBreakpoint).preview.grid.height,
        gridColumnsTemplate: CommonConstants.getBoxConfigType(this.currentBreakpoint).preview.grid.columnsTemplate
      }).layoutWeight(1)
    }
  }
}

@Builder
export function MoviePreviewFavoriteCardBuild(data: BaseEntityData) {

  PreviewCard({
    data: (data as MoviePreviewItemVO), onClickHandle: (itemData) => {

      // itemData.showVideo = !itemData.showVideo
      (data as MoviePreviewItemVO).showVideo = !(data as MoviePreviewItemVO).showVideo

    },
    onLongPressHandle: (itemData) => {
      let param: SheetDialogParam = new SheetDialogParam([{
        name: "跳转主页",
        handler: (operate) => {
          let pageParam: MovieDetailPageParam = {
            id: (data as MoviePreviewItemVO).movieId,
          }
          HMRouterMgr.push({ pageUrl: PageConstant.MOVIE_DETAIL, param: pageParam })
          operate.close();
        }
      },
        {
          name: "跳转播放",
          handler: (operate) => {
            let param: PlayerParam = {
              movieFileId: (data as MoviePreviewItemVO).movieFileId,
              time: (data as MoviePreviewItemVO).startTime,
             posterUrl: ResourceService.getInstance()
              .getMoviePosterUrl({
                id: (data as MoviePreviewItemVO).movieId,
                width: 320,
                version:(data as MoviePreviewItemVO).id
              }),
            }
            HMRouterMgr.push({
              pageUrl: PageConstant.VideoPlayerPage,
              param
            })
            operate.close();
          }
        }, {
          name: "分享",
          handler: async (operate) => {
            operate.close();
            let downloadUrl = ResourceService.getInstance()
              .getPreviewGifUrl({
                id: itemData.id
              })
            // 下载
            let data = await ResourceService.getInstance()
              .getResource(downloadUrl)
            //保存临时位置
            let uri = await FileUtils.saveTempFile(WindowUtils.context, MD5.digestSync(downloadUrl) + ".gif", data)
            //分享
            ShareUtils.shareImage(WindowUtils.context, uri)

          }
        },
        {
          name: "下载",
          handler: async (operate) => {
            operate.close();
            let downloadUrl = ResourceService.getInstance()
              .getPreviewGifUrl({
                id: itemData.id
              })
            // 下载
            let data = await ResourceService.getInstance()
              .getResource(downloadUrl)
            if(await FileUtils.saveFileToDownloadDirectory(WindowUtils.getUiContext().getHostContext() as Context,data,undefined,MD5.digestSync(downloadUrl) + ".gif")){
              ToastUtil.showShort("下载成功")
            }else{
              ToastUtil.showShort("下载失败")
            }
          }
        },{
        name: (data as MoviePreviewItemVO).isFavorite === 1 ? "取消收藏" : "收藏",
        handler: async (operate) => {
          operate.close();
          if ((data as MoviePreviewItemVO).isFavorite === 1) {
            let temp = (data as MoviePreviewItemVO)
            await UserFavoriteService.getInstance().cancelMoviePreview(temp.id)
            temp.isFavorite = 0;
          } else {
            let temp = (data as MoviePreviewItemVO)
            await UserFavoriteService.getInstance().addMoviePreview(temp.id)
            temp.isFavorite = 1;
          }
        }
      }]);
      DialogUtils.openSheetDialog(WindowUtils.getUiContext(), param)


    }
  })


}


@Builder
function ActorCardBuild(data: BaseEntityData) {
  ActorCard({ data: data as ActorListResponseVO })

}


@Component
export struct MovieListDataPage {
  @Prop listPageViewModel: MovieListViewModel = new MovieListViewModel()
  @StorageProp('currentBreakpoint') currentBreakpoint: string = 'sm';
  @Consume("currLibrary") library: LibraryListResponseVO;

  build() {
    Column() {
      //头部
      DrawerHeaderBar()

      ListPage({
        libraryId: this.library.id,
        canMultiSelect: true,
        entityCardBuilder: MovieCardBuild,
        listPageViewModel: this.listPageViewModel,
        gridItemHeight: CommonConstants.getBoxConfigType(this.currentBreakpoint).movie.grid.height,
        gridColumnsTemplate: CommonConstants.getBoxConfigType(this.currentBreakpoint).movie.grid.columnsTemplate,

      }).layoutWeight(1)
    }
  }
}


@Component
export struct MovieActorDataPage {
  @Prop listPageViewModel: ActorListViewModel = new ActorListViewModel()
  @Consume("currLibrary") library: LibraryListResponseVO;

  build() {
    Column() {
      //头部
      DrawerHeaderBar()

      ListPage({
        libraryId: this.library.id,
        entityCardBuilder: ActorCardBuild,
        listPageViewModel: this.listPageViewModel
      }).layoutWeight(1)
    }
  }
}

@Component
export struct MovieCollectionDataPage {
  @Prop listPageViewModel: CollectionListViewModel = new CollectionListViewModel()
  @Consume("currLibrary") library: LibraryListResponseVO;

  build() {
    Column() {
      //头部
      DrawerHeaderBar()

      ListPage({
        libraryId: this.library.id,
        entityCardBuilder: CollectionCardBuild,
        listPageViewModel: this.listPageViewModel
      }).layoutWeight(1)
    }
  }
}


@Component
export struct MovieStatisticsDataPage {
  @Consume("currLibrary") currLibrary: LibraryListResponseVO;
  @StorageProp('currentBreakpoint') currentBreakpoint: string = 'sm';
  @StorageProp("windowWidth") windowWidth: number = 0;

  getNameCloudWidth() {
    if (this.currentBreakpoint !== 'xs' && this.currentBreakpoint !== 'sm') {
      return this.windowWidth / 2 - 10
    } else {
      return this.windowWidth - 10
    }
  }

  build() {
    Column() {
      //头部
      DrawerHeaderBar()
      Grid() {
        GridItem() {
          Column() {
            Text("演员")
              .fontColor("#fff")
              .width("100%")
              .textAlign(TextAlign.Start)
            NameCloudComponent({
              chartWidth: this.getNameCloudWidth(),
              chartHeight: this.getNameCloudWidth(),
              currLibrary: this.currLibrary,
              type: "actor"
            })

          }
        }
        .padding(10)

        GridItem() {
          Column() {
            Text("标签")
              .fontColor("#fff")
              .width("100%")
              .textAlign(TextAlign.Start)
            NameCloudComponent({
              chartWidth: this.getNameCloudWidth(),
              chartHeight: this.getNameCloudWidth(),
              currLibrary: this.currLibrary,
              type: "tag"
            })
          }
        }
        .padding(10)

        GridItem() {
          Column() {
            Text("类型")
              .fontColor("#fff")
              .width("100%")
              .textAlign(TextAlign.Start)
            NameCloudComponent({
              chartWidth: this.getNameCloudWidth(),
              chartHeight: this.getNameCloudWidth(),
              currLibrary: this.currLibrary,
              type: "genre"
            })
          }
        }
        .padding(10)
      }
      .columnsTemplate(this.currentBreakpoint != 'sm' && this.currentBreakpoint != 'xs' ? '1fr 1fr' : '1fr')
      .columnsGap(10)
      .rowsGap(10)
      .scrollBar(BarState.Off)
      .layoutWeight(1)
      .width("100%")
      .backgroundColor($r("app.color.background_color3"))

    }
  }
}


@Component
export struct MovieRecommendDataPage {
  @Prop listPageViewModel: MovieRecommendListViewModel = new MovieRecommendListViewModel()

  build() {
    Column() {
      //头部
      DrawerHeaderBar()
      RecommendPage({
        recommendListViewModel: this.listPageViewModel,
        entityCardBuilder: MovieCardBuild
      });
    }
  }
}

@Builder
export function EmptyDataPage(name: string) {
  Column() {
    //头部
    DrawerHeaderBar()

    Blank()
  }
}

