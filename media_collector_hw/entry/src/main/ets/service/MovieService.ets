import { get, HttpRequestConfig, post } from '../utils/HttpUtil';
import ResponseResult from '../model/ResponseResult';
import {
  MovieFileLastPlayInfoResponseVO,
  MovieInfoRequestVO,
  MovieInfoResponseVO,
  MovieListRequestVO,
  MovieListResponseVO,
  MovieMixInfoRequestVO,
  MovieMixInfoResponseVO,
  MovieRecommendResponseVO,
  MovieUpdateRequestVO
} from '../model/MovieData';
import { PageData } from '../model/PageData';
import {
  MatchBindRequestVO,
  MatchListRequestVO,
  MatchListResponseVO,
  ScraperListResponseVO
} from '../model/MatchPageData';


export class MovieService {
  private static instance: MovieService;

  public static getInstance(): MovieService {
    if (!MovieService.instance) {
      MovieService.instance = new MovieService();
    }
    return MovieService.instance;
  }


  info(movieId: number, movieInfoRequestVO: MovieInfoRequestVO,
    httpRequestConfig: HttpRequestConfig): Promise<MovieInfoResponseVO> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/movie/info/${movieId}`;
      post(url, movieInfoRequestVO, httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });
  }

  mixInfo(movieInfoRequestVO: MovieMixInfoRequestVO,
    httpRequestConfig: HttpRequestConfig): Promise<MovieMixInfoResponseVO> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/movie/mixInfo`;
      post(url, movieInfoRequestVO, httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });
  }

  update(movieUpdateRequestVO: MovieUpdateRequestVO,
    httpRequestConfig: HttpRequestConfig): Promise<void> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/movie/update`;
      post(url, movieUpdateRequestVO, httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });
  }


  lastPlayInfo(movieId: number, httpRequestConfig: HttpRequestConfig): Promise<MovieFileLastPlayInfoResponseVO> {
    return new Promise((resolve: Function, reject: Function) => {
      let url = `/movie/lastPlayInfo/${movieId}`;
      post(url, Object(), httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });
  }

  list(param: MovieListRequestVO, httpRequestConfig: HttpRequestConfig): Promise<PageData<MovieListResponseVO>> {

    return new Promise((resolve: Function, reject: Function) => {
      let url = `/movie/list`;
      post(url, param, httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });

  }

  recommend(libraryId: number, httpRequestConfig: HttpRequestConfig): Promise<MovieRecommendResponseVO> {

    return new Promise((resolve: Function, reject: Function) => {
      let url = `/movie/recommend/${libraryId}`;
      post(url, Object(), httpRequestConfig)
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
      let url = `/movie/match/search`;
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
      let url = `/movie/match/scraperList`;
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
      let url = `/movie/match/bind`;
      post(url, param, httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });

  }

  subtitleContent(subtitleId: number, httpRequestConfig: HttpRequestConfig): Promise<string> {

    return new Promise((resolve: Function, reject: Function) => {
      let url = `/movie/stream/boxed/subtitle/${subtitleId}/vtt`;
      post(url, Object(), httpRequestConfig)
        .then((data: ResponseResult) => {
          resolve(data.data);
        })
        .catch((error: Object) => {
          reject(error);
        });
    });

  }
}

