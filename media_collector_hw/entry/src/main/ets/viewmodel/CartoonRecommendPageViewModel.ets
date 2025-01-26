import _ from '@wolfx/lodash';
import { CartoonListResponseVO } from '../model/CartoonData';
import { CartoonService } from '../service/CartoonService';
import { BaseDatasource } from '../utils/BaseDatasource';
import { RecommendPageViewModel } from './base/RecommendPageViewModel';

@Observed
export class CartoonRecommendListViewModel extends RecommendPageViewModel {
  entityName: string = '漫画';
  libraryType: number = 1;
  continueDatasource: BaseDatasource<CartoonListResponseVO> = new BaseDatasource();
  lastAddDatasource: BaseDatasource<CartoonListResponseVO> = new BaseDatasource();
  lastViewDatasource: BaseDatasource<CartoonListResponseVO> = new BaseDatasource();
  unViewDatasource: BaseDatasource<CartoonListResponseVO> = new BaseDatasource();

  async initData(): Promise<void> {
    let res = await CartoonService.getInstance().recommend(this.library!.id,{httpCancel:this.httpCancel})
    this.continueDatasource.setData(res.continueCartoonList.map(v => {
      return _.assign(new CartoonListResponseVO(), v);
    }))
    this.lastAddDatasource.setData(res.lastAddCartoonList.map(v => {
      return _.assign(new CartoonListResponseVO(), v);
    }))
    this.lastViewDatasource.setData(res.lastViewCartoonList.map(v => {
      return _.assign(new CartoonListResponseVO(), v);
    }))
    this.unViewDatasource.setData(res.unViewedCartoonList.map(v => {
      return _.assign(new CartoonListResponseVO(), v);
    }))
  }
}