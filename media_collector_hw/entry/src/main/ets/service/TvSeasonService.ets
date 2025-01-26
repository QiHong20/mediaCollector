import { HttpRequestConfig, post } from '../utils/HttpUtil';
import ResponseResult from '../model/ResponseResult';
import {
  TvInfoRequestVO,
  TvInfoResponseVO,
  TvListRequestVO,
  TvListResponseVO,
  TvRecommendResponseVO,
  TvSeasonInfoRequestVO,
  TvSeasonInfoResponseVO
} from '../model/TvData';
import { PageData } from '../model/PageData';
import { MovieFileLastPlayInfoResponseVO } from '../model/MovieData';


export class TvSeasonService {
  private static instance: TvSeasonService;

  public static getInstance(): TvSeasonService {
    if (!TvSeasonService.instance) {
      TvSeasonService.instance = new TvSeasonService();
    }
    return TvSeasonService.instance;
  }


  info(tvSeasonId: number, tvInfoRequestVO: TvSeasonInfoRequestVO,
    httpRequestConfig: HttpRequestConfig): Promise<TvSeasonInfoResponseVO> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/tv/season/info/${tvSeasonId}`;
      post(url, tvInfoRequestVO, httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });
  }


  lastPlayInfo(tvSeasonId: number, httpRequestConfig: HttpRequestConfig): Promise<MovieFileLastPlayInfoResponseVO> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/tv/lastPlayInfo/tvSeason/${tvSeasonId}`;
      post(url,Object(), httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });
  }
}

