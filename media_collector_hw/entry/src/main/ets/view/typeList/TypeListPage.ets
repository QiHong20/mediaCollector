import { HMRouter, HMRouterMgr } from '@hadss/hmrouter';
import { BaseDetailPage } from '../../components/BaseDetailPage';
import { CollectionCard } from '../../components/card/CollectionCard';
import { MovieCard } from '../../components/card/MovieCard';
import { ListPage } from '../../components/ListPage';
import { PageConstant } from '../../constant/PageConstant';
import { BaseEntityData } from '../../model/BaseData';
import { CollectionListResponseVO } from '../../model/CollectionData';
import { MovieListResponseVO } from '../../model/MovieData';
import { TypeListViewModel } from '../../viewmodel/TypeListViewModel';
import { CommonConstants } from '../../common/CommonConstants';
import { CartoonCard } from '../../components/card/CartoonCard';
import { CartoonListResponseVO } from '../../model/CartoonData';
import { TvListResponseVO } from '../../model/TvData';
import { TvCard } from '../../components/card/TvCard';
import { logInfo } from '../../utils/LogUtils';
import { LogConstants } from '../../common/LogConstants';

export interface TypeDetailPageParam {
  propertyName: string;
  propertyValue: number | string;
  property: string;
  libraryId: number;
  title: string,

  /**
   * 1 电影
   * 2 漫画
   * 22 漫画页
   * 3 电视剧
   */
  libraryType: number;
}

@Component
@HMRouter({ pageUrl: PageConstant.Type_Detail })
export struct TypeListPage {
  @State listPageViewModel: TypeListViewModel = new TypeListViewModel()
  @StorageProp('currentBreakpoint') currentBreakpoint: string = 'sm';

  aboutToAppear(): void {
    let param: TypeDetailPageParam = HMRouterMgr.getCurrentParam() as TypeDetailPageParam
    logInfo(LogConstants.component, `TypeDetailPageParam is ${JSON.stringify(param)}`)

    this.listPageViewModel.libraryId = param.libraryId
    this.listPageViewModel.title = param.title
    this.listPageViewModel.libraryType = param.libraryType
    this.listPageViewModel.initSelectedProperty2Value = { property: param.property, value: param.propertyValue }

    this.listPageViewModel.initEntityType()
  }

  @Builder
  CardBuild(data: BaseEntityData) {
    if (this.listPageViewModel.libraryType === 1) {
      if ((data as MovieListResponseVO).isCollections) {
        CollectionCard({ data: data as CollectionListResponseVO })
      } else {
        MovieCard({ data: data as MovieListResponseVO })
      }
    } else if (this.listPageViewModel.libraryType === 2) {
      if ((data as CartoonListResponseVO).isCollections) {
        CollectionCard({ data: data as CollectionListResponseVO })
      } else {
        CartoonCard({ data: data as CartoonListResponseVO })
      }
    } else if (this.listPageViewModel.libraryType === 3) {
      TvCard({ data: data as TvListResponseVO })
    }
  }

  @Builder
  contentBuilder() {
    Column() {
      ListPage({
        libraryId: this.listPageViewModel.libraryId,
        entityCardBuilder: this.CardBuild,
        listPageViewModel: this.listPageViewModel,
        gridItemHeight: CommonConstants.getBoxConfigType(this.currentBreakpoint).movie.grid.height,
        gridColumnsTemplate: CommonConstants.getBoxConfigType(this.currentBreakpoint).movie.grid.columnsTemplate,
      })
    }
  }

  build() {
    BaseDetailPage({
      // title: this.movieDetailViewModel.movieInfoData.title,
      // backgroundImageUrl: ResourceService.getInstance()
      //   .getMovieBackgroundUrl({
      //     id: this.movieDetailViewModel.movieId,
      //     version: this.movieDetailViewModel.movieInfoData.backgroundVersion
      //   }),
      title: this.listPageViewModel.title,
      paddingHeader: true,
      detailBuilder: () => {
        this.contentBuilder();
      },
    })
      .width("100%")
      .height("100%")

  }
}