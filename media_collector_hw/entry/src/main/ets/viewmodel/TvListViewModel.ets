import { TvListResponseVO } from '../model/TvData';
import { TvService } from '../service/TvService';
import { BaseDatasource } from '../utils/BaseDatasource';
import { ListPageViewModel } from './base/ListPageViewModel';

import _ from '@wolfx/lodash';
import { BaseEntityData } from '../model/BaseData';

/**
 *ExitAppLifecycle 添加了动画。所以需要添加Observed
 */
@Observed
export class TvListViewModel extends ListPageViewModel {
  entityType: string = "tv";
  libraryType: number = 3;
  datasource: BaseDatasource<TvListResponseVO> = new BaseDatasource<TvListResponseVO>();

  /**
   * 包装。用于双向绑定
   */
  wrapData(data: Object): BaseEntityData {
    return _.assign(new TvListResponseVO(), data)
  };
  /**
   * 初始化数据
   * @returns
   */
  async initDataHandle(): Promise<void> {
    let list: Array<TvListResponseVO> = (await TvService.getInstance().list({
      libraryId: this.libraryId,
      page: this.page,
      pageSize: 99999999,
      orderType: this.selectSortOption.itemId,
      asc: this.selectSortOption.asc,
      queryProperty1: this.selectedProperty1.property,
      queryProperty2List: this.selectedProperty2,
      keyword: this.keyword
    },{httpCancel:this.httpCancel})).data


    this.datasource.setData(list.map(v => {
      return _.assign(new TvListResponseVO(), v);
    }))
    this.total = this.datasource.totalCount()
    // LogUtil.info("dataList is"+JSON.stringify(this.dataList))
  }

}

