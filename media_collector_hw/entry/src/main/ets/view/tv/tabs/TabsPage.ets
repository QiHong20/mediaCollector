import { TvCard } from '../../../components/card/TvCard'
import { DrawerHeaderBar } from '../../../components/DrawerHeaderBar'
import { ListPage } from '../../../components/ListPage'
import { BaseEntityData } from '../../../model/BaseData'
import { TvListResponseVO } from '../../../model/TvData'
import { TvListViewModel } from '../../../viewmodel/TvListViewModel'
import { CollectionListViewModel } from '../../../viewmodel/CollectionListViewModel'
import { ActorListViewModel } from '../../../viewmodel/ActorListViewModel'
import { ActorListResponseVO } from '../../../model/ActorData'
import { ActorCard } from '../../../components/card/ActorCard'
import { TvRecommendListViewModel } from '../../../viewmodel/TvRecommendPageViewModel'
import { RecommendPage } from '../../../components/RecoomendPage'
import { CollectionCardBuild, MoviePreviewFavoriteCardBuild } from '../../movie/tabs/TabsPage'
import { CommonConstants } from '../../../common/CommonConstants'
import { LibraryListResponseVO } from '../../../model/LibraryData'
import { NameCloudComponent } from '../../statistics/Charts'
import { MovieTvFavoriteListViewModel } from '../../../viewmodel/MovieTvFavoriteListViewModel'

@Builder
function TvCardBuild(data: BaseEntityData) {

  // if ((data as TvListResponseVO).isCollections) {
  //   CollectionCard({ data: data as CollectionListResponseVO })
  //     .onClick(() => {
  //       HMRouterMgr.push({ pageUrl: PageConstant.CARTOON_DETAIL, param: data.id })
  //     })
  // } else {
    TvCard({ data: data as TvListResponseVO })
  // }
}



@Component
export struct TvRecommendDataPage {
  @Prop listPageViewModel: TvRecommendListViewModel = new TvRecommendListViewModel()

  build() {
    Column() {
      //头部
      DrawerHeaderBar()
      RecommendPage({
        recommendListViewModel: this.listPageViewModel,
        entityCardBuilder: TvCardBuild
      });
    }
  }
}
@Builder
function ActorCardBuild(data: BaseEntityData) {
  ActorCard({ data: data as ActorListResponseVO })
}

@Component
export struct TvCollectionDataPage {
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
export struct TvFavoriteDataPage {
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

@Component
export struct TvActorDataPage {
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
export struct TvStatisticsDataPage {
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
@Preview
export struct TvListDataPage {
  @State listPageViewModel: TvListViewModel = new TvListViewModel()
  @StorageProp('currentBreakpoint') currentBreakpoint: string = 'sm';
  @Consume("currLibrary") library: LibraryListResponseVO;
  build() {
    Column() {
      //头部
      DrawerHeaderBar()
      ListPage({
        libraryId: this.library.id,
        entityCardBuilder: TvCardBuild,
        canMultiSelect: true,
        listPageViewModel: this.listPageViewModel,
        gridItemHeight: CommonConstants.getBoxConfigType(this.currentBreakpoint).tv.grid.height,
        gridColumnsTemplate: CommonConstants.getBoxConfigType(this.currentBreakpoint).tv.grid.columnsTemplate,

      }).layoutWeight(1)
    }
    .height("100%")
  }
}