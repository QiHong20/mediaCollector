import _ from '@wolfx/lodash';
import { ActorListResponseVO } from '../model/ActorData';
import { BaseEntityData } from '../model/BaseData';
import { ActorService } from '../service/ActorService';
import { BaseDatasource } from '../utils/BaseDatasource';
import { ListPageViewModel } from './base/ListPageViewModel';

/**
 *ExitAppLifecycle 添加了动画。所以需要添加Observed
 */
@Observed
export class ActorListViewModel extends ListPageViewModel {
  libraryType: number = 1;
  datasource: BaseDatasource<ActorListResponseVO> = new BaseDatasource<ActorListResponseVO>();
  entityType: string = "actor";

  /**
   * 包装。用于双向绑定
   */
  wrapData(data: Object): BaseEntityData {
    return _.assign(new ActorListResponseVO(), data)
  };
  /**
   * 初始化数据
   * @returns
   */
  async initDataHandle(): Promise<void> {

    this.datasource.setData((await ActorService.getInstance().list({
      libraryId: this.libraryId,
      page: this.page,
      pageSize: 99999999,
      orderType: this.selectSortOption.itemId,
      asc: this.selectSortOption.asc,
      keyword: this.keyword,
    },{httpCancel:this.httpCancel})).data.map(v => {
      return _.assign(new ActorListResponseVO(), v);
    }))
    this.total = this.datasource.totalCount()
    // LogUtil.info("dataList is"+JSON.stringify(this.dataList))
  }
}

