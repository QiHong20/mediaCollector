import { BaseEntityData } from '../model/BaseData';
import { BaseDatasource } from '../utils/BaseDatasource';
import { ListPageViewModel } from './base/ListPageViewModel';
import { CartoonListViewModel } from './CartoonListViewModel';
import { MovieListViewModel } from './MovieListViewModel';
import { TvListViewModel } from './TvListViewModel';

/**
 *ExitAppLifecycle 添加了动画。所以需要添加Observed
 */
@Observed
export class TypeListViewModel extends ListPageViewModel {
  libraryType: number = 1;
  datasource: BaseDatasource<BaseEntityData> = new BaseDatasource<BaseEntityData>();
  entityType: string = "movie";
  title: string = "";
  cartoonListViewModel: CartoonListViewModel = new CartoonListViewModel();
  movieListViewModel: MovieListViewModel = new MovieListViewModel();
  tvListViewModel: TvListViewModel = new TvListViewModel();

  /**
   * 初始化数据
   * @returns
   */
  async initDataHandle(): Promise<void> {
    let listViewModel: ListPageViewModel | null = null;
    if (this.libraryType === 1) {
      listViewModel = this.movieListViewModel
    } else if (this.libraryType === 2) {
      listViewModel = this.cartoonListViewModel

    } else if (this.libraryType === 3) {
      listViewModel = this.tvListViewModel
    }
    if (listViewModel) {
      listViewModel.selectSortOption = this.selectSortOption
      listViewModel.selectedProperty1 = this.selectedProperty1
      listViewModel.selectedProperty2 = this.selectedProperty2

      await listViewModel.initDataHandle()
      this.datasource.setData(listViewModel.datasource.data)
      this.total = listViewModel.datasource.totalCount()
    }

  }


  initEntityType() {
    if (this.libraryType === 1) {
      this.entityType = "movie";
      this.movieListViewModel.libraryId = this.libraryId

    } else if (this.libraryType === 2) {

      this.entityType = "cartoon";
      this.cartoonListViewModel.libraryId = this.libraryId
    } else if (this.libraryType === 3) {
      this.entityType = "tv";
      this.tvListViewModel.libraryId = this.libraryId

    }

  }
}

