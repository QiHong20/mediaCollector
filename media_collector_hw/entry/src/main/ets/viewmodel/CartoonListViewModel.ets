import _ from '@wolfx/lodash';
import { BaseEntityData } from '../model/BaseData';
import { CartoonListResponseVO } from '../model/CartoonData';
import { CartoonService } from '../service/CartoonService';
import { BaseDatasource } from '../utils/BaseDatasource';
import { ListPageViewModel } from './base/ListPageViewModel';

/**
 *ExitAppLifecycle 添加了动画。所以需要添加Observed
 */
@Observed
export class CartoonListViewModel extends ListPageViewModel {
  entityType: string = "cartoon";
  libraryType: number = 2;
  datasource: BaseDatasource<CartoonListResponseVO> = new BaseDatasource<CartoonListResponseVO>();

  /**
   * 包装。用于双向绑定
   */
  wrapData(data: Object): BaseEntityData {
    return _.assign(new CartoonListResponseVO(), data)
  };
  /**
   * 初始化数据
   * @returns
   */
  async initDataHandle(): Promise<void> {

    this.datasource.setData((await CartoonService.getInstance().list({
      libraryId: this.libraryId,
      page: this.page,
      pageSize: 99999999,
      orderType: this.selectSortOption.itemId,
      asc: this.selectSortOption.asc,
      queryProperty1: this.selectedProperty1.property,
      queryProperty2List: this.selectedProperty2,
      keyword: this.keyword
    },{httpCancel:this.httpCancel})).data.map(v => {
      return _.assign(new CartoonListResponseVO(), v);
    }))
    this.total = this.datasource.totalCount()
    // LogUtil.info("dataList is"+JSON.stringify(this.dataList))
  }

  getEntityType(): string {
    return "cartoon"
  }
}

