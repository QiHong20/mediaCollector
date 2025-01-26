import _ from '@wolfx/lodash';
import { MovieListResponseVO } from '../model/MovieData';
import { MovieService } from '../service/MovieService';
import { BaseDatasource } from '../utils/BaseDatasource';
import { RecommendPageViewModel } from './base/RecommendPageViewModel';

@Observed
export class MovieRecommendListViewModel extends RecommendPageViewModel {
  entityName: string = '电影';
  libraryType: number = 1;
  continueDatasource: BaseDatasource<MovieListResponseVO> = new BaseDatasource();
  lastAddDatasource: BaseDatasource<MovieListResponseVO> = new BaseDatasource();
  lastViewDatasource: BaseDatasource<MovieListResponseVO> = new BaseDatasource();
  unViewDatasource: BaseDatasource<MovieListResponseVO> = new BaseDatasource();

  async initData(): Promise<void> {
    try {
      let res = await MovieService.getInstance().recommend(this.library!.id,{httpCancel:this.httpCancel})
      this.continueDatasource.setData(res.continueMovieList.map(v => {
        return _.assign(new MovieListResponseVO(), v);
      }))
      this.lastAddDatasource.setData(res.lastAddMovieList.map(v => {
        return _.assign(new MovieListResponseVO(), v);
      }))
      this.lastViewDatasource.setData(res.lastViewMovieList.map(v => {
        return _.assign(new MovieListResponseVO(), v);
      }))
      this.unViewDatasource.setData(res.unViewedMovieList.map(v => {
        return _.assign(new MovieListResponseVO(), v);
      }))
    } finally {

    }

  }
}