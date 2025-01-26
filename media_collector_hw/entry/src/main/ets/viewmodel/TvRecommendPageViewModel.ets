import _ from '@wolfx/lodash';
import { TvListResponseVO } from '../model/TvData';
import { TvService } from '../service/TvService';
import { BaseDatasource } from '../utils/BaseDatasource';
import { HttpCancel } from '../utils/HttpUtil';
import { RecommendPageViewModel } from './base/RecommendPageViewModel';

@Observed
export class TvRecommendListViewModel extends RecommendPageViewModel {
  entityName: string = '电视剧';
  libraryType: number = 1;
  continueDatasource: BaseDatasource<TvListResponseVO> = new BaseDatasource();
  lastAddDatasource: BaseDatasource<TvListResponseVO> = new BaseDatasource();
  lastViewDatasource: BaseDatasource<TvListResponseVO> = new BaseDatasource();
  unViewDatasource: BaseDatasource<TvListResponseVO> = new BaseDatasource();


  async initData(): Promise<void> {
    let res = await TvService.getInstance().recommend(this.library!.id,{httpCancel:this.httpCancel})
    this.continueDatasource.setData(res.continueTvList.map(v => {
      return _.assign(new TvListResponseVO(), v);
    }))
    this.lastAddDatasource.setData(res.lastAddTvList.map(v => {
      return _.assign(new TvListResponseVO(), v);
    }))
    this.lastViewDatasource.setData(res.lastViewTvList.map(v => {
      return _.assign(new TvListResponseVO(), v);
    }))
    this.unViewDatasource.setData(res.unViewedTvList.map(v => {
      return _.assign(new TvListResponseVO(), v);
    }))
  }
}