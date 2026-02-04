import _ from '@wolfx/lodash';
import { BaseEntityData } from '../model/BaseData';
import { CollectionListResponseVO } from '../model/CollectionData';
import { CollectionService } from '../service/CollectionService';
import { BaseDatasource } from '../utils/BaseDatasource';
import { ListPageViewModel } from './base/ListPageViewModel';

/**
 *ExitAppLifecycle 添加了动画。所以需要添加Observed
 */
@Observed
export class CollectionListViewModel extends ListPageViewModel {
  libraryType: number = 1;
  datasource: BaseDatasource<CollectionListResponseVO> = new BaseDatasource<CollectionListResponseVO>();
  entityType: string = "collection";

  /**
   * 包装。用于双向绑定
   */
  wrapData(data: Object): BaseEntityData {
    return _.assign(new CollectionListResponseVO(), data)
  };
  /**
   * 初始化数据
   * @returns
   */
  async initDataHandle(): Promise<void> {

    this.datasource.setData((await CollectionService.getInstance().list({
      libraryId: this.libraryId,
      page: this.page,
      pageSize: 99999999,
      orderType: this.selectSortOption.itemId,
      asc: this.selectSortOption.asc,
      queryProperty1: this.selectedProperty1.property,
      keyword: this.keyword
    }, { httpCancel: this.httpCancel })).data.map(v => {
      return _.assign(new CollectionListResponseVO(), v);
    }))
    this.total = this.datasource.totalCount()
    // LogUtil.info("dataList is"+JSON.stringify(this.dataList))
  }
}

