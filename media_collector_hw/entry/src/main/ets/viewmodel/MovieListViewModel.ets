import _ from '@wolfx/lodash';
import { BaseEntityData } from '../model/BaseData';
import { MovieListResponseVO } from '../model/MovieData';
import { MovieService } from '../service/MovieService';
import { BaseDatasource } from '../utils/BaseDatasource';
import { ListPageViewModel } from './base/ListPageViewModel';

/**
 *ExitAppLifecycle 添加了动画。所以需要添加Observed
 */
@Observed
export class MovieListViewModel extends ListPageViewModel {
  libraryType: number = 1;
  datasource: BaseDatasource<MovieListResponseVO> = new BaseDatasource<MovieListResponseVO>();
  entityType: string = "movie";

  /**
   * 包装。用于双向绑定
   */
  wrapData(data: Object): BaseEntityData {
    return _.assign(new MovieListResponseVO(), data)
  };
  /**
   * 初始化数据
   * @returns
   */
  async initDataHandle(): Promise<void> {

    this.datasource.setData((await MovieService.getInstance().list({
      libraryId: this.libraryId,
      page: 1,
      pageSize: 99999999,
      orderType: this.selectSortOption.itemId,
      asc: this.selectSortOption.asc,
      queryProperty1: this.selectedProperty1.property,
      queryProperty2List: this.selectedProperty2,
      queryMode:this.selectedQueryMode.property,
      keyword: this.keyword
    },{httpCancel:this.httpCancel})).data.map(v => {
      return _.assign(new MovieListResponseVO(), v);
    }))
    this.total = this.datasource.totalCount()
    // LogUtil.info("dataList is"+JSON.stringify(this.dataList))
  }
}

