import { get, HttpRequestConfig, post } from '../utils/HttpUtil';
import ResponseResult from '../model/ResponseResult';
import {
  TvInfoRequestVO,
  TvInfoResponseVO,
  TvLastPlayInfoResponseVO,
  TvListRequestVO,
  TvListResponseVO,
  TvMixInfoRequestVO,
  TvMixInfoResponseVO,
  TvRecommendResponseVO,
  TvUpdateRequestVO
} from '../model/TvData';
import { PageData } from '../model/PageData';
import {
  MatchBindRequestVO,
  MatchListRequestVO,
  MatchListResponseVO,
  ScraperListResponseVO
} from '../model/MatchPageData';


export class TvService {
  private static instance: TvService;

  public static getInstance(): TvService {
    if (!TvService.instance) {
      TvService.instance = new TvService();
    }
    return TvService.instance;
  }


  info(tvId: number, tvInfoRequestVO: TvInfoRequestVO,
    httpRequestConfig: HttpRequestConfig): Promise<TvInfoResponseVO> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/tv/info/${tvId}`;
      post(url, tvInfoRequestVO, httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });
  }

  mixInfo( tvInfoRequestVO: TvMixInfoRequestVO,
    httpRequestConfig: HttpRequestConfig): Promise<TvMixInfoResponseVO> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/tv/mixInfo`;
      post(url, tvInfoRequestVO, httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });
  }

  update(tvUpdateRequestVO: TvUpdateRequestVO,
    httpRequestConfig: HttpRequestConfig): Promise<void> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/tv/update`;
      post(url, tvUpdateRequestVO, httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });
  }


  lastPlayInfo(tvId: number, httpRequestConfig: HttpRequestConfig): Promise<TvLastPlayInfoResponseVO> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/tv/lastPlayInfo/tv/${tvId}`;
      post(url, Object(),httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });
  }

  list(param: TvListRequestVO, httpRequestConfig: HttpRequestConfig): Promise<PageData<TvListResponseVO>> {

    return new Promise((resolve: Function, reject: Function) => {
      let url = `/tv/list`;
      post(url, param,httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });

  }

  recommend(libraryId: number, httpRequestConfig: HttpRequestConfig): Promise<TvRecommendResponseVO> {

    return new Promise((resolve: Function, reject: Function) => {
      let url = `/tv/recommend/${libraryId}`;
      post(url,Object(),httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });

  }

  matchList(param: MatchListRequestVO, httpRequestConfig: HttpRequestConfig): Promise<PageData<MatchListResponseVO>> {

    return new Promise((resolve: Function, reject: Function) => {
      let url = `/tv/match/search`;
      post(url, param, httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });

  }


  matchScraperList(httpRequestConfig: HttpRequestConfig): Promise<Array<ScraperListResponseVO>> {

    return new Promise((resolve: Function, reject: Function) => {
      let url = `/tv/match/scraperList`;
      get(url, httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });

  }

  matchBind(param: MatchBindRequestVO, httpRequestConfig: HttpRequestConfig): Promise<void> {

    return new Promise((resolve: Function, reject: Function) => {
      let url = `/tv/match/bind`;
      post(url, param, httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });

  }
}

