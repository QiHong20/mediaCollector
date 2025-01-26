import _ from '@wolfx/lodash';
import { MoviePreviewItemVO } from '../model/MovieData';
import { FavoriteListResponseVO, UserFavoriteService } from '../service/UserFavoriteService';
import { BaseDatasource } from '../utils/BaseDatasource';
import { ListPageViewModel } from './base/ListPageViewModel';

/**
 *ExitAppLifecycle 添加了动画。所以需要添加Observed
 */
@Observed
export class MovieTvFavoriteListViewModel extends ListPageViewModel {
  libraryType: number = 1;
  datasource: BaseDatasource<MoviePreviewItemVO> = new BaseDatasource<MoviePreviewItemVO>();
  entityType: string = "favoritePreview";

  /**
   * 初始化数据
   * @returns
   */
  async initDataHandle(): Promise<void> {

    this.datasource.setData((await UserFavoriteService.getInstance().list({
      libraryId: this.libraryId!,
      type: 4
      // orderType: this.selectSortOption.itemId,
      // asc: this.selectSortOption.asc,
      // queryProperty1: this.selectedProperty1.property,
      // keyword: this.keyword
    }, { httpCancel: this.httpCancel })).data.map((v: FavoriteListResponseVO) => {
      let data: MoviePreviewItemVO = _.assign(new MoviePreviewItemVO(), v);
      return data;
    }))
    this.total = this.datasource.totalCount()
    // LogUtil.info("dataList is"+JSON.stringify(this.dataList))
  }
}

