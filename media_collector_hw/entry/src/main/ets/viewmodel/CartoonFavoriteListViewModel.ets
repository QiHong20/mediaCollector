import _ from '@wolfx/lodash';
import { CartoonPageShowVO } from '../model/CartoonData';
import { UserFavoriteService } from '../service/UserFavoriteService';
import { BaseDatasource } from '../utils/BaseDatasource';
import { ListPageViewModel } from './base/ListPageViewModel';

/**
 *ExitAppLifecycle 添加了动画。所以需要添加Observed
 */
@Observed
export class CartoonFavoriteListViewModel extends ListPageViewModel {
  libraryType: number = 2;
  datasource: BaseDatasource<CartoonPageShowVO> = new BaseDatasource<CartoonPageShowVO>();
  entityType: string = "favoriteCartoonPage";

  /**
   * 初始化数据
   * @returns
   */
  async initDataHandle(): Promise<void> {

    this.datasource.setData((await UserFavoriteService.getInstance().list({
      libraryId: this.libraryId!,
      type: 3
      // orderType: this.selectSortOption.itemId,
      // asc: this.selectSortOption.asc,
      // queryProperty1: this.selectedProperty1.property,
      // keyword: this.keyword
    }, { httpCancel: this.httpCancel })).data.map(v => {
      let data: CartoonPageShowVO = _.assign(new CartoonPageShowVO(), v);
      return data;
    }))
    this.total = this.datasource.totalCount()
    // LogUtil.info("dataList is"+JSON.stringify(this.dataList))
  }
}

